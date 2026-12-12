package com.camelgames.activityserver.tool;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.ScriptException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang.StringUtils;
import org.eclipse.jetty.http.HttpMethods;

import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.TextTemplateWrapper;

public class HelpServlet extends HttpServlet {
    private static final long serialVersionUID = -6952234411916145598L;

  
    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
     /*   String spath = request.getParameter("path");
        List<PathNode> path = extractObjectPath(spath);
        PrintWriter out = response.getWriter();
        Object obj = selectObject(path);
        if (obj != null && request.getMethod().equals(HttpMethods.POST)) {
            String newValue = request.getParameter("value");
            String field = request.getParameter("field");
            if (!StringUtils.isEmpty(newValue) && field != null) {
                updateField(obj, newValue, field);
            }
        }
        String code = request.getParameter("code");
        String output = executeJavaScript(code, obj);

        String typeName = "";
        if (obj != null && obj.getClass() != null)
            typeName = obj.getClass().getCanonicalName();
        TextTemplateWrapper templateWrapper = (TextTemplateWrapper) ApplicationBeanFactory.getBean("templateWrapper");

        List<ObjectField> props = inspect(obj);

        Map<String, Object> data = new HashMap<String, Object>();
        data.put("path", path);
        data.put("spath", spath);
        data.put("props", props);
        data.put("obj", obj + "");
        data.put("typeName", typeName);
        data.put("code", code);
        data.put("jsoutput", output);

        String content = templateWrapper.transform("inspector.htm", data);

        response.setContentType("text/html; charset=utf-8");
        out.print(content);
        out.flush();*/
    }


}