package com.homefirstindia.lnt.service

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder
import org.springframework.stereotype.Service
import java.io.ByteArrayOutputStream

@Service
class PdfService(
    private val templateRenderer: TemplateRenderer
) {
    fun generatePdf(templateName: String, data: Map<String, Any>): ByteArray {
        val html = templateRenderer.render(templateName, data)
        val output = ByteArrayOutputStream()

        PdfRendererBuilder()
            .useFastMode()
            .withHtmlContent(html, "classpath:/templates/")
            .toStream(output)
            .run()

        return output.toByteArray()
    }
}