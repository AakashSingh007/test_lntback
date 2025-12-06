package com.homefirstindia.lnt.service

import org.springframework.stereotype.Component
import freemarker.template.Configuration
import freemarker.template.TemplateExceptionHandler
import java.io.StringWriter

@Component
class TemplateRenderer {
    private val cfg = Configuration(Configuration.VERSION_2_3_31).apply {
        setClassForTemplateLoading(this@TemplateRenderer::class.java, "/templates")
        defaultEncoding = "UTF-8"
        templateExceptionHandler = TemplateExceptionHandler.RETHROW_HANDLER
    }

    fun render(templateName: String, data: Map<String, Any>): String {
        val template = cfg.getTemplate(templateName)
        val out = StringWriter()
        template.process(data, out)
        return out.toString()
    }
}
