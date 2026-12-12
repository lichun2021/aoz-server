package com.camelgames.tools;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.core.io.Resource;

public class ApplicationBeanFactory implements ApplicationContextAware {
    static ApplicationContext context;

    @Override
    public void setApplicationContext(ApplicationContext arg0) throws BeansException {
        context = arg0;

    }

    static public Object getBean(String name) {
        try {
            return context.getBean(name);
        } catch (Exception e) {
            return null;
        }
    }

    static public Resource getResource(String path) {
        return context.getResource(path);
    }
}
