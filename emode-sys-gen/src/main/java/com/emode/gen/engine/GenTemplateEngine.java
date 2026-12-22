package com.emode.gen.engine;

import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateExceptionHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.StringWriter;
import java.util.Map;

/**
 * 代码生成模板引擎
 */
@Component
public class GenTemplateEngine {

    private final Configuration configuration;

    public GenTemplateEngine() {
        configuration = new Configuration(Configuration.VERSION_2_3_31);
        configuration.setClassLoaderForTemplateLoading(GenTemplateEngine.class.getClassLoader(), "templates/gen");
        configuration.setDefaultEncoding("UTF-8");
        configuration.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
        configuration.setLogTemplateExceptions(false);
        configuration.setWrapUncheckedExceptions(true);
    }

    /**
     * 渲染模板
     */
    public String render(String templateName, Map<String, Object> model) {
        try {
            Template template = configuration.getTemplate(templateName);
            StringWriter writer = new StringWriter();
            template.process(model, writer);
            return writer.toString();
        } catch (IOException e) {
            throw new IllegalStateException("加载代码生成模板失败：" + templateName, e);
        } catch (Exception e) {
            throw new IllegalStateException("渲染代码生成模板失败：" + templateName, e);
        }
    }
}
