package com.camelgames.doomsdayserver.servlet;

import java.io.IOException;
import java.util.Map;
import java.util.Map.Entry;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.camelgames.tools.TextTemplateWrapper;
import com.google.common.collect.Maps;

public class FacebookRefServlet extends HttpServlet {
    private static final long serialVersionUID = -3281743524285293481L;
    TextTemplateWrapper templateWrapper;

    public void doPost(HttpServletRequest pRequest, HttpServletResponse pResponse) throws IOException, ServletException {
        doGet(pRequest, pResponse);
    }

    private Map<String, String> convertParameterMap(Map<String, String[]> parameterMap) {
        Map<String, String> convertMap = Maps.newHashMap();
        for (Entry<String, String[]> entry : parameterMap.entrySet()) {
            if (entry.getValue() == null || entry.getValue().length == 0) {
                convertMap.put(entry.getKey(), null);
            } else {
                convertMap.put(entry.getKey(), entry.getValue()[0]);
            }
        }
        return convertMap;
    }

    public void doGet(HttpServletRequest pRequest, HttpServletResponse pResponse) throws IOException, ServletException {
        if (templateWrapper == null) {
            templateWrapper = new TextTemplateWrapper();
            templateWrapper.setTemplateDiretoryPath("conf/html");
            templateWrapper.init();
        }

        String content = templateWrapper.transform("facebook_ref.htm", convertParameterMap(pRequest.getParameterMap()));
        pResponse.setContentType("text/html; charset=utf-8");
        pResponse.getOutputStream().write(content.getBytes("utf8"));
        pResponse.getOutputStream().flush();
    }
}
