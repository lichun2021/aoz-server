package com.camelgames.slg.gmtools.impl.opmonitor;

import java.util.HashMap;
import java.util.Map;

import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.LoggerService;
import com.camelgames.tools.TextTemplateWrapper;

public class PageBuilder {
    String template;
    Map<String, Object> dataMap = new HashMap<String, Object>();

    private PageBuilder(String template) {
        this.template = template;
    }

    public static PageBuilder newInstance(String template) {
        return new PageBuilder(template);
    }

    public PageBuilder set(String key, Object data) {
        dataMap.put(key, data);
        return this;
    }

    public String build() {
        TextTemplateWrapper textWrapper = (TextTemplateWrapper) ApplicationBeanFactory.getBean("templateWrapper");
        try{
            return textWrapper.transform("om/" + template, dataMap);
        }catch(Exception e){
            LoggerService.error(" page building error om/"+template, e);
            return null;
        }
    }
}
