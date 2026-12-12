package com.camelgames.slg.gmtools;

import javax.servlet.http.HttpServletRequest;

import com.camelgames.api.DefaultRequestContext;

public class RequestContext extends DefaultRequestContext {
    HttpServletRequest httpRequest;

    protected RequestContext() {

    }

    static public RequestContext newInstance() {
        RequestContext requestContext = new RequestContext();
        requestContextLocal.set(requestContext);

        return requestContext;
    }

    public HttpServletRequest getHttpRequest() {
        return httpRequest;
    }

    public void setHttpRequest(HttpServletRequest httpRequest) {
        this.httpRequest = httpRequest;
    }

    @Override
    public void begin() {
        WorkingGroupDbManager.instance.clearJdbcTemplateLocal();

    }

    @Override
    public void end() {
        WorkingGroupDbManager.instance.commitLocalConnections();

    }

    @Override
    public void fail() {
        WorkingGroupDbManager.instance.rollbackLocalConnections();

    }

    public String getIp() {
        if (httpRequest == null) { 
            return null;
        }
        String ip = httpRequest.getParameter("Source-IP");
        if (ip == null) {
            ip = httpRequest.getHeader("X-Real-IP");
        }
        if (ip == null) {
            ip = httpRequest.getRemoteAddr();
        }
        return ip;
    }

}
