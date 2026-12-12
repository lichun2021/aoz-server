package com.camelgames.activityserver.api;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang.StringUtils;

import com.camelgames.api.RPCMethod;
import com.camelgames.api.RPCToken;
import com.camelgames.activityserver.GameError;
import com.camelgames.activityserver.configs.ErrorConstants;
import com.camelgames.activityserver.service.LoggerService;
import com.camelgames.activityserver.storage.MysqlTransactionObject;
import com.camelgames.storage.Context;
import com.camelgames.storage.Entry;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;

public class JSONRequestContext extends BasicContext implements Context {
    public RPCToken token;

    public Map<String, Entry> cache = new HashMap<String, Entry>();

    JdbcDBTool dbTool;

    HttpServletRequest httpRequest;

    Map requestParameters;

    long startTime;

    long endTime;

    RPCMethod rpcMethod;

    String methodName;

    Map logData = new LinkedHashMap();
    MysqlTransactionObject transactionObject = new MysqlTransactionObject();
    
    static public JSONRequestContext newInstance() {
        JSONRequestContext requestContext = new JSONRequestContext();
        setCurrent(requestContext);
        return requestContext;
    }

    public HttpServletRequest getHttpRequest() {
        return httpRequest;
    }

    public void setHttpRequest(HttpServletRequest httpRequest) {
        this.httpRequest = httpRequest;
    }

    public Map getRequestParameters() {
        return requestParameters;
    }

    public void setRequestParameters(Map requestParameters) {
        this.requestParameters = requestParameters;
    }

    public long getTime() {
        return endTime - startTime;
    }

    private JSONRequestContext() {
        dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
        startTime = System.currentTimeMillis();
        transactionObject = new MysqlTransactionObject();
    }

    public void clear() {
        cache.clear();
        cache = null;
        logData.clear();
        logData = null;
        if (requestParameters != null) {
            requestParameters.clear();
        }
        requestParameters = null;
    }

    @Override
    public void begin() {
        try {
            this.transactionObject.beginTransaction((JdbcDBTool) ApplicationBeanFactory.getBean("dbTool"));
        } catch (Exception e) {
            LoggerService.logError("begin transaction failed", e);
        }
        startTime = System.currentTimeMillis();
    }

    @Override
    public void end() {
        try {
            this.transactionObject.commitTransaction();
        } catch (Exception e) {
            try {
                this.transactionObject.rollTransaction();
            } catch (Exception e1) {
                LoggerService.logError("rollback failed after commit failed", e1);
            }
            LoggerService.logError("commit db failed", e);
            throw new GameError(ErrorConstants.error_need_login);
        }
        endTime = System.currentTimeMillis();
    }

    @Override
    public void fail() {
        try {
            this.transactionObject.rollTransaction();
        } catch (Exception e) {
            LoggerService.logError("rollback db failed", e);
        }
        endTime = System.currentTimeMillis();
    }

    public RPCMethod getRpcMethod() {
        return rpcMethod;
    }

    public void setRpcMethod(RPCMethod rpcMethod) {
        this.rpcMethod = rpcMethod;
        this.setMethodName(rpcMethod.getName());
    }

    public JdbcDBTool getDbTool() {
        return dbTool;
    }

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
    }

    public Map getLogData() {
        logData.put("ts", System.currentTimeMillis());
        // 非 api调用
        logData.put("mt", getMethodName());
        String ip = getIp();
        logData.put("ip", ip == null ? null : ip.hashCode());
        logData.put("in", getRequestParameters());
        return logData;
    }

    static public boolean hasContext() {
        return getCurrent() != null;
    }

    public String getIp() {
        String ip = this.requestParameters == null ? (httpRequest != null ? httpRequest.getParameter("Source-IP") : "127.0.0.1") : (String) this.requestParameters.get("Source-IP");
        if (ip == null) {
            ip = httpRequest.getHeader("X-Real-IP");
        }
        if (ip == null) {
            ip = httpRequest.getRemoteAddr();
        }
        return ip;
    }

    @Override
    public Map<String, Entry> getCache() {
        return cache;
    }

    public String findValueInHttpQueryString(String key) {
        String queryString = httpRequest.getQueryString();
        if (StringUtils.isEmpty(queryString)) {
            return null;
        }
        String[] tokens = queryString.split("&");
        for (String token : tokens) {
            if (token.startsWith(key + "=")) {
                String value = token.substring(key.length() + 1);
                return value;
            }
        }
        return null;
    }

    public String getMethodName() {
        return methodName;
    }

    public void setMethodName(String methodName) {
        this.methodName = methodName;
    }

    @Override
    public String getName() {
        return getMethodName();
    }

    @Override
    public Map getHttpParams() {
        return requestParameters;
    }

}
