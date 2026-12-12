package com.camelgames.doomsdayserver.sso.rpc;

import java.io.IOException;
import java.util.Map;
import java.util.Map.Entry;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang.StringUtils;

import com.camelgames.Constants;
import com.camelgames.doomsdayserver.sso.service.LoggerService;
import com.camelgames.messages.internalrpc.BaseResponseMessage;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.ServerUtility;
import com.google.common.collect.Maps;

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
            if (context == null) {
                if (!isEmpty(pRequest)) {
                    String uri = pRequest.getRequestURL().toString();
                    String param = JsonUtils.toString(pRequest.getParameterMap());
                    LoggerService.error("can not find valid request data!" + " uri=" + uri + " param=" + param);
                }
                return;
            }
            BaseResponseMessage result = RequestProcessor.getInstance().processRequest(context);
            output(pRequest, pResponse, context, result);
        } catch (Exception e) {
            String uri = pRequest.getRequestURL().toString();
            String param = JsonUtils.toString(pRequest.getParameterMap());
            LoggerService.error("unknown error " + " uri=" + uri + " param=" + param, e);
            throw new RuntimeException(e);
        }
        try {
            pResponse.getOutputStream().flush();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 判断是否针对单点根目录的一个空测试请求，类似请求很多系统检的检测工具会用到，不需要作为error日志额外输出
     * @param pRequest
     * @return
     */
    private boolean isEmpty(HttpServletRequest pRequest) {
        if (!StringUtils.equals(pRequest.getServletPath(),"/")) {
            return false;
        }
        return pRequest.getParameterMap() != null && pRequest.getParameterMap().size() == 0;
    }

    private void output(HttpServletRequest httpRequest, HttpServletResponse httpResponse, RequestContext context, BaseResponseMessage responseMessage) throws IOException {
        if (StringUtils.equals(httpRequest.getParameter("fm"), "bin")) {
            RequestProcessor.getInstance().getMsgpack().write(httpResponse.getOutputStream(), responseMessage);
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
        if (StringUtils.equals(servletPath, Constants.http_request_uri_prefix) || (StringUtils.equals(servletPath, Constants.http_test_uri_prefix))) {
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
            if (data == null || data.length == 0) {
                return null;
            } else {
                return RequestProcessor.getInstance().generateRequest(data);
            }
        }
    }

    private Map<String, Object> convertParameterMap(Map<String, String[]> parameterMap) {
        Map<String, Object> convertMap = Maps.newHashMap();
        for (Entry<String, String[]> entry : parameterMap.entrySet()) {
            if (entry.getValue() == null || entry.getValue().length == 0) {
                convertMap.put(entry.getKey(), null);
            } else {
                convertMap.put(entry.getKey(), entry.getValue()[0]);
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
