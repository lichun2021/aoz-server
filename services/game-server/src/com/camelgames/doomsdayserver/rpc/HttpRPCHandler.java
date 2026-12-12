package com.camelgames.doomsdayserver.rpc;

import com.camelgames.Constants;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.ValveManager;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.ServerUtility;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import java.util.Map.Entry;

public class HttpRPCHandler extends HttpServlet {
    private static final long serialVersionUID = 7679016721325942466L;

    public void doPost(HttpServletRequest pRequest, HttpServletResponse pResponse) throws IOException, ServletException {
        doGet(pRequest, pResponse);
    }

    public void doGet(HttpServletRequest pRequest, HttpServletResponse pResponse) throws IOException, ServletException {
        if (StringUtils.equals(pRequest.getServletPath(), "/favicon.ico")) {
            return;
        }
        try {
            RequestContext context = generateRequest(pRequest, pResponse);
            ResponseMessage result = RequestProcessor.getInstance().processRequest(context);
            output(pRequest, pResponse, context, result);
        } catch (Exception e) {
            LoggerService.debug("http parse unknown error uri=" + pRequest.getServletPath(), e);
            if (ValveManager.instance.getHttpScript() == 0) {
                LoggerService.error("unknown error ", e);
            } else if (ValveManager.instance.getHttpScript() == 1) {
                LoggerService.error("unknown error {} {}", e.getClass().getSimpleName(), e.getMessage());
                LoggerService.debug("unknown error ", e);
            } else if (ValveManager.instance.getHttpScript() == 2) {
                LoggerService.debug("unknown error ", e);
            }
            throw new RuntimeException(e);
        } finally {
            try {
                pResponse.getOutputStream().flush();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void output(HttpServletRequest httpRequest, HttpServletResponse httpResponse, RequestContext context, ResponseMessage responseMessage) throws IOException {
        if (StringUtils.equals(httpRequest.getParameter("fm"), "bin")) {
            MyMessagePack.getInstance().write(httpResponse.getOutputStream(), responseMessage);
        } else {
            httpResponse.setContentType("text/html;charset=UTF-8");
            httpResponse.getOutputStream().write(responseMessage.toString().getBytes("utf-8"));
        }
    }

    private RequestContext generateRequest(HttpServletRequest pRequest, HttpServletResponse pResponse) throws Exception {
        String servletPath = pRequest.getServletPath();
        byte[] data = null;
        String contentType = pRequest.getHeader("Content-Type");
        if (contentType == null || contentType.indexOf("application/x-www-form-urlencoded") == -1) {
            data = ServerUtility.convertStreamToByteArray(pRequest.getInputStream());
        }
        if (StringUtils.equals(servletPath, Constants.http_request_uri_prefix) || (StringUtils.equals(servletPath, Constants.http_test_uri_prefix) && ConstantConfig.is_allow_test_api)) {
            Map<String, Object> parameterMap = this.convertParameterMap(pRequest.getParameterMap());
            if (data != null && data.length > 0) {
                Map jo = JsonUtils.fromStringToMap(new String(data, "utf-8"));
                if (jo != null) {
                    parameterMap.putAll(jo);
                }
            }
            String methodName = getAction(pRequest.getServletPath(), pRequest.getRequestURI(), parameterMap);
            return RequestProcessor.getInstance().generateRequest(methodName, parameterMap, pRequest);
        } else {
            return RequestProcessor.getInstance().generateRequest(data);
        }
    }

    private Map<String, Object> convertParameterMap(Map<String, String[]> parameterMap) {
        Map<String, Object> convertMap = Maps.newHashMap();
        for (Entry<String, String[]> entry : parameterMap.entrySet()) {
            if (entry.getValue() == null || entry.getValue().length == 0) {
                convertMap.put(entry.getKey(), null);
            } else {
                String value = entry.getValue()[0];
                if (StringUtils.isEmpty(value)) {
                    value = null;
                }
                convertMap.put(entry.getKey(), value);
            }
        }
        return convertMap;
    }

    private String getAction(String servletPath, String uri, Map<String, Object> params) {
        int startIndex = uri.indexOf(servletPath);
        if (startIndex == -1) {
            return null;
        }
        String methodName = uri.substring(startIndex + servletPath.length() + 1);
        if (params.get("a") != null) {
            methodName = methodName + "/" + params.get("a");
        }
        return methodName;
    }
}
