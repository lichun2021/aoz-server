package com.camelgames.doomsdayserver.idcard.rpc;

import com.camelgames.doomsdayserver.idcard.Time;
import com.camelgames.doomsdayserver.idcard.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.idcard.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.idcard.service.LoggerService;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.internalrpc.BaseRequestMessage;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.Context;
import com.camelgames.storage.Entry;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import org.apache.commons.lang.StringUtils;
import org.apache.mina.core.session.IoSession;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RequestContext implements Context {
    HttpServletRequest httpRequest;
    HttpServletResponse httpResponse;
    BaseRequestMessage request;
    RequestMessage currentRequest;
    ScheduleEvent currentEvent;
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
    List<ScheduleEvent> events;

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
    
    public RequestMessage getCurrentRequest() {
        return currentRequest;
    }

    public void setCurrentRequest(RequestMessage request) {
        this.currentRequest = request;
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
        if (events != null) {
            events.clear();
        }
        events = null;
        localContext.set(null);
    }

    @Override
    public void end() {

        try {
            dbTool.commitTransaction();
            submitAllEvents();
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
            // akamai真是ip采用True-Client-IP
            ip = httpRequest.getHeader("True-Client-IP");
            
            if (StringUtils.isEmpty(ip)) {
                ip = httpRequest.getHeader("x-forwarded-for");
            }
            if (StringUtils.isEmpty(ip)) {
                ip = httpRequest.getHeader("X-Real-IP");
            }
            if (ip == null) {
                ip = httpRequest.getRemoteAddr();
            }
        }

        return ip;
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

    public static void addScheduleEvent(ScheduleEvent event) {
        RequestContext context = localContext.get();
        if (context.events == null) {
            context.events = new ArrayList<ScheduleEvent>();
        }
        context.events.add(event);
    }

    private void submitAllEvents() {
        if (events != null) {
            for (ScheduleEvent event : events) {
                ScheduleEventManager.instance.submitOnCommit(event);
            }
        }
    }

    public void setCurrentEvent(ScheduleEvent event) {
        this.currentEvent = event;
    }

    public void sendAllMessages() {
    }

    public void syncViewData() {
    }


}
