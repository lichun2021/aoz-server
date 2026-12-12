package com.camelgames.doomsdayserver.sso.rpc;

import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang.StringUtils;
import org.apache.mina.core.session.IoSession;

import com.camelgames.doomsdayserver.sso.Time;
import com.camelgames.doomsdayserver.sso.service.LoggerService;
import com.camelgames.messages.internalrpc.BaseRequestMessage;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.Context;
import com.camelgames.storage.Entry;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;

public class RequestContext implements Context {
    HttpServletRequest httpRequest;
    HttpServletResponse httpResponse;
    BaseRequestMessage request;
    RPCMethod rpcMethod;
    static ThreadLocal<RequestContext> localContext = new ThreadLocal<RequestContext>();
    RequestLogger logger;
    long startTime;
    long endTime;
    JdbcDBTool dbTool;
    IoSession ioSession;
    Map<String, Entry> cache = new HashMap<String, Entry>();
    Map logData = new HashMap();
    String ip = null;
    String tokenId;
    boolean testRequest;

    static public RequestContext newInstance() {
        RequestContext requestContext = new RequestContext();
        return requestContext;
    }

    public BaseRequestMessage getRequest() {
        return request;
    }

    public void setRequest(BaseRequestMessage request) {
        this.request = request;
    }

    private RequestContext() {
        dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
        startTime = Time.nowLong();

        logger = new RequestLogger(this);
    }

    public RPCMethod getRpcMethod() {
        return rpcMethod;
    }

    public void setRpcMethod(RPCMethod rpcMethod) {
        this.rpcMethod = rpcMethod;
    }

    public long getTime() {
        return endTime - startTime;
    }

    public void begin() {
        localContext.set(this);
        try {
            dbTool.beginTransaction();
        } catch (Exception e) {
            LoggerService.error("begin transaction failed", e);
        }
        startTime = Time.nowLong();
    }

    public void clear() {
        cache.clear();
        cache = null;
        localContext.set(null);
    }

    @Override
    public void end() {

        try {
            dbTool.commitTransaction();
        } catch (Exception e) {
            try {
                dbTool.rollbackTransaction();
            } catch (Exception e1) {
                LoggerService.error("rollback failed after commit failed", e);
            }
            LoggerService.error("commit failed", e);
            throw RPCExceptions.error(RPCErrorType.ErrorInvokeError);
        }

        endTime = Time.nowLong();
    }

    @Override
    public void fail() {
        try {
            dbTool.rollbackTransaction();
        } catch (Exception e) {
            LoggerService.error("rollback db failed", e);
        }
        endTime = Time.nowLong();

    }

    public static RequestLogger getRequestLogFormat() {
        RequestContext context = localContext.get();
        if (context == null) {
            return new RequestLogger(context);
        } else {
            return context.logger;
        }
    }

    @Override
    public Map<String, Entry> getCache() {
        return cache;
    }

    public JdbcDBTool getDbTool() {
        return dbTool;
    }

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
    }

    public String getName() {
        return this.getRpcMethod().getAction().toString();
    }

    public IoSession getIoSession() {
        return ioSession;
    }

    public void setIoSession(IoSession ioSession) {
        this.ioSession = ioSession;
    }

    public Map getLogData() {
        return logData;
    }

    public RequestLogger getLogger() {
        return logger;
    }

    public String getIp() {
        if (ip == null && httpRequest != null) {
            ip = httpRequest.getHeader("X-FORWARDED-IP"); //尝试获取腾讯国内代理的原始IP
            if (!StringUtils.isEmpty(ip)) {
                LoggerService.debug("find Tencent GAAP ip: {}", ip);
            }
            if (StringUtils.isEmpty(ip)) {//尝试获取通过google cloud的负载均衡线路的原始IP
                ip = getIpByGoogleCloud(httpRequest);
            }

            if (StringUtils.isEmpty(ip)) {//获取nginx转发的IP
                ip = httpRequest.getHeader("X-Real-IP");
            }

            if (StringUtils.isEmpty(ip)) {//获取直接访问服务器的IP
                ip = httpRequest.getRemoteAddr();
            }
        }
        return ip;
    }

    /**
     * 尝试获取通过google cloud加速以后的原始IP地址
     * 
     * @param request
     */
    private String getIpByGoogleCloud(HttpServletRequest request) {
        try {
            String googleCountryCode = httpRequest.getHeader("X-Client-Gcp-Country");
            if (StringUtils.isEmpty(googleCountryCode)) {
                return null;
            }
            String forwardedIps = httpRequest.getHeader("X-Forwarded-For");
            if (StringUtils.isEmpty(forwardedIps)) {
                LoggerService.error("getIpByGoogleCloud error, X-Client-Gcp-Country={} , X-Forwarded-For is empty!", googleCountryCode);
                return null;
            }
            String realIp = forwardedIps.split(",")[0].trim();
            LoggerService.debug("find ip by google cloud! X-Client-Gcp-Country={}, X-Forwarded-For={}, realIp={}", googleCountryCode, forwardedIps, realIp);
            return realIp;
        } catch (Exception e) {
            LoggerService.error("unknown error!", e);
            return null;
        }

    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public String getTokenId() {
        return tokenId;
    }

    public void setTokenId(String tokenId) {
        this.tokenId = tokenId;
    }

    public boolean isTestRequest() {
        return testRequest;
    }

    public void setTestRequest(boolean testRequest) {
        this.testRequest = testRequest;
    }

    public HttpServletRequest getHttpRequest() {
        return httpRequest;
    }

    public void setHttpRequest(HttpServletRequest httpRequest) {
        this.httpRequest = httpRequest;
    }

    public HttpServletResponse getHttpResponse() {
        return httpResponse;
    }

    public void setHttpResponse(HttpServletResponse httpResponse) {
        this.httpResponse = httpResponse;
    }

}
