package com.camelgames.tools;

import java.io.File;
import java.io.IOException;
import java.io.StringWriter;
import java.util.HashMap;
import java.util.Map;

import freemarker.template.Configuration;
import freemarker.template.DefaultObjectWrapper;
import freemarker.template.Template;

public class TextTemplateWrapper {
    String templateDiretoryPath;

    Configuration templateConfig;

    public void init() {
        templateConfig = new Configuration();
        try {
            File path = ApplicationBeanFactory.getResource(templateDiretoryPath).getFile();
            templateConfig.setDirectoryForTemplateLoading(path);
        } catch (Exception e) {
            try {
                templateConfig.setDirectoryForTemplateLoading(new File(templateDiretoryPath));
            } catch (IOException e1) {
                throw new RuntimeException(e1);
            }
        }
        templateConfig.setObjectWrapper(new DefaultObjectWrapper());
    }

    public String transform(String templateName, Map<String, ? extends Object> dataMap) {
        Template temp = null;
        try {
            temp = templateConfig.getTemplate(templateName, "utf8");
            StringWriter output = new StringWriter();
            temp.process(dataMap == null ? new HashMap<String, Object>() : dataMap, output);
            String outputString = output.getBuffer().toString();
            return outputString;
        } catch (Exception e) {
            return null;
        }
    }

    public String getTemplateDiretoryPath() {
        return templateDiretoryPath;
    }

    public void setTemplateDiretoryPath(String templateDiretoryPath) {
        this.templateDiretoryPath = templateDiretoryPath;
    }

}
