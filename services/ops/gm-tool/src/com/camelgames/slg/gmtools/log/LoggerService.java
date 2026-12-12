package com.camelgames.slg.gmtools.log;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;

import com.camelgames.api.RPCMethod;
import com.camelgames.api.RPCToken;
import com.camelgames.slg.gmtools.RequestContext;
import com.camelgames.slg.gmtools.StorageService;
import com.camelgames.slg.gmtools.bean.configs.authorize.User;
import com.camelgames.slg.gmtools.service.AuthorizeService;

public class LoggerService {
    private Logger errorLog = LoggerFactory.getLogger("com.camelgames.InternalLog");
    private Logger debugLog = LoggerFactory.getLogger("com.camelgames.Debug");
    private Logger rpcErrorLog = LoggerFactory.getLogger("com.camelgames.RPCError");
    private Logger requestLog = LoggerFactory.getLogger("com.camelgames.Request");
    private Logger loginLog=LoggerFactory.getLogger("com.camelgames.slg.gmtools.impl.LoginHandler");
    static private Logger performance = LoggerFactory.getLogger("com.camelgames.framework.performance");
    private Logger updateLog=LoggerFactory.getLogger("com.camelgames.slg.gmtools.impl.handler");
    JdbcTemplate jdbcTemplate;
    static LoggerService instance;

    public LoggerService() {
        instance = this;
    }

    public static void debug(String string, Object... params) {
        instance.debugLog.debug(string, params);
    }

    public static void debug(String string) {
        instance.debugLog.debug(string, new Object[] {});
    }
    public static void info(String string) {
        instance.debugLog.info(string, new Object[] {});
    }
    public static void info(String string, Object... params) {
        instance.debugLog.info(string, params);
    }
    public static void logError(String string, Object[] params) {
        instance.errorLog.error(string, params);
    }

    public static void logError(String string, Exception e) {
        instance.errorLog.error(string, e);
    }
    public static void error(String string,Object... params) {
        instance.errorLog.error(string,params);
    }
    
    public static void logRequest(String string, Object... params) {
        instance.requestLog.debug(string, params);
    }
    
    public static void loginLog(String string){
        instance.loginLog.debug(string);
    }
    
    public static void updateLog(String msg){
        instance.updateLog.info(msg);
    }

  /*  public static void logRequest(RequestContext request) {
        try {
            RPCMethod method = request.getRpcMethod();
            RPCToken token = request.getToken();
            User user = null;
            if (token != null) {
                user = AuthorizeService.instance.getTokenUser(token);
            }
            String userName = user != null ? user.getName() : "";
            long time = System.currentTimeMillis();
            int tokenId = token == null ? null : token.getId().hashCode();

            String ip = RequestContext.getCurrent().getIp();

            String methodName = method == null ? "" : method.getName();

            Map params = new HashMap(request.getRequestParameters());

            String inputStr = params == null || params.size() == 0 ? null : params.toString();
            StorageService.instance.addRequestLog(userName, time, ip, String.valueOf(tokenId), methodName, inputStr);
        } catch (Exception e) {
            logError("log request error.", e);
        }
    }*/
    

}
