package app.nova.assistant.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Xml
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import kotlinx.coroutines.tasks.await
import org.xmlpull.v1.XmlPullParser
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipInputStream

data class NovaAttachment(val uri: Uri? = null, val bitmap: Bitmap? = null, val displayName: String)

object AttachmentReader {
    private const val MAX_TEXT_CHARS = 48_000
    private const val MAX_PDF_PAGES = 20

    suspend fun inspect(context: Context, item: NovaAttachment): String {
        return if (item.bitmap != null) inspectImage(item.bitmap, item.displayName)
        else {
            val uri = requireNotNull(item.uri)
            val mime = context.contentResolver.getType(uri).orEmpty().lowercase()
            val name = item.displayName.lowercase()
            when {
                mime.startsWith("image/") || name.matches(Regex(".*\\.(png|jpe?g|webp|bmp|heic)$")) -> {
                    val bitmap = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                        ?: return "Could not open image \${item.displayName}."
                    inspectImage(bitmap, item.displayName)
                }
                mime == "application/pdf" || name.endsWith(".pdf") -> inspectPdf(context, uri, item.displayName)
                name.endsWith(".docx") || name.endsWith(".xlsx") || name.endsWith(".pptx") ||
                    mime.contains("officedocument") -> inspectOffice(context, uri, item.displayName)
                name.endsWith(".csv") || mime.contains("csv") -> {
                    val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
                    "CSV FILE: \${item.displayName}\n\${text.take(MAX_TEXT_CHARS)}"
                }
                else -> {
                    val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
                    "TEXT FILE: \${item.displayName}\n\${text.take(MAX_TEXT_CHARS)}"
                }
            }
        }
    }

    private suspend fun inspectImage(bitmap: Bitmap, name: String): String {
        val safe = scaled(bitmap, 1800)
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        val labeler = ImageLabeling.getClient(ImageLabelerOptions.DEFAULT_OPTIONS)
        return try {
            val image = InputImage.fromBitmap(safe, 0)
            val text = runCatching { recognizer.process(image).await().text }.getOrDefault("")
            val labels = runCatching {
                labeler.process(image).await().take(12).joinToString { "\${it.text} (\${(it.confidence * 100).toInt()}%)" }
            }.getOrDefault("")
            buildString {
                append("IMAGE: ").append(name).append('\n')
                if (labels.isNotBlank()) append("On-device visual labels: ").append(labels).append('\n')
                if (text.isNotBlank()) append("Text detected in image:\n").append(text.take(12_000)).append('\n')
                if (labels.isBlank() && text.isBlank()) append("No clear labels or readable text were detected. The image pixels are not sent to the current text-only language model.")
                append("\nNote: this is on-device OCR and image labelling, not full visual reasoning.")
            }
        } finally {
            recognizer.close()
            labeler.close()
            if (safe !== bitmap) safe.recycle()
        }
    }

    private suspend fun inspectPdf(context: Context, uri: Uri, name: String): String {
        val pfd = context.contentResolver.openFileDescriptor(uri, "r")
            ?: return "Could not open PDF $name."
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        return try {
            val renderer = PdfRenderer(pfd)
            try {
                val count = minOf(renderer.pageCount, MAX_PDF_PAGES)
                val out = StringBuilder("PDF: $name\nPages: \${renderer.pageCount}; processing first $count pages.\n")
                for (i in 0 until count) {
                    renderer.openPage(i).use { page ->
                        val scale = minOf(1.8f, 1800f / page.width.coerceAtLeast(1))
                        val bmp = Bitmap.createBitmap((page.width * scale).toInt().coerceAtLeast(1), (page.height * scale).toInt().coerceAtLeast(1), Bitmap.Config.ARGB_8888)
                        try {
                            page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            val result = recognizer.process(InputImage.fromBitmap(bmp, 0)).await().text
                            out.append("\n--- Page \${i + 1} ---\n").append(result).append('\n')
                        } finally { bmp.recycle() }
                    }
                    if (out.length > MAX_TEXT_CHARS) break
                }
                if (renderer.pageCount > count) out.append("\n[Remaining pages not processed due to the current 20-page limit.]")
                out.toString().take(MAX_TEXT_CHARS)
            } finally { renderer.close() }
        } finally {
            recognizer.close()
            pfd.close()
        }
    }

    private fun inspectOffice(context: Context, uri: Uri, name: String): String {
        val input = context.contentResolver.openInputStream(uri) ?: return "Could not open Office file $name."
        return input.use { stream ->
            val zip = ZipInputStream(stream)
            val parts = mutableListOf<String>()
            while (true) {
                val entry = zip.nextEntry ?: break
                val relevant = entry.name == "word/document.xml" ||
                    entry.name == "ppt/slides/slide1.xml" ||
                    entry.name == "xl/sharedStrings.xml" ||
                    (entry.name.startsWith("xl/worksheets/sheet") && entry.name.endsWith(".xml"))
                if (relevant) {
                    val bytes = ByteArrayOutputStream()
                    val buffer = ByteArray(8192)
                    while (true) {
                        val n = zip.read(buffer)
                        if (n <= 0) break
                        bytes.write(buffer, 0, n)
                        if (bytes.size() > 2_000_000) break
                    }
                    val parser = Xml.newPullParser()
                    parser.setInput(ByteArrayInputStream(bytes.toByteArray()), "UTF-8")
                    val text = StringBuilder()
                    var event = parser.eventType
                    while (event != XmlPullParser.END_DOCUMENT) {
                        if (event == XmlPullParser.TEXT) {
                            val value = parser.text?.trim().orEmpty()
                            if (value.isNotEmpty()) text.append(value).append(' ')
                        }
                        event = parser.next()
                    }
                    if (text.isNotBlank()) parts += "\${entry.name}:\n$text"
                    if (parts.sumOf { it.length } > MAX_TEXT_CHARS) break
                }
                zip.closeEntry()
            }
            if (parts.isEmpty()) "Could not extract readable text from $name. It may be encrypted or use an unsupported format."
            else "OFFICE DOCUMENT: $name\n\${parts.joinToString("\n\n").take(MAX_TEXT_CHARS)}"
        }
    }

    private fun scaled(bitmap: Bitmap, maxSide: Int): Bitmap {
        val longest = maxOf(bitmap.width, bitmap.height)
        if (longest <= maxSide) return bitmap
        val factor = maxSide.toFloat() / longest
        return Bitmap.createScaledBitmap(bitmap, (bitmap.width * factor).toInt(), (bitmap.height * factor).toInt(), true)
    }

    fun displayName(context: Context, uri: Uri): String {
        var name: String? = null
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) name = cursor.getString(0)
        }
        return name ?: uri.lastPathSegment ?: "Attachment"
    }
}
