package com.camelgames.doomsdayserver.idcard.service;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.camelgames.rpc.RPCError;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.doomsdayserver.idcard.rpc.RequestContext;
import com.camelgames.doomsdayserver.idcard.rpc.RequestLogger;
import com.camelgames.tools.JsonUtils;

public class LoggerService {
    private Logger debugLog = LoggerFactory.getLogger("com.camelgames.debug");
    private Logger errorLog = LoggerFactory.getLogger("com.camelgames.error");
    private Logger rpcErrorLog = LoggerFactory.getLogger("com.camelgames.rpcError");
    private Logger ipErrorLog = LoggerFactory.getLogger("com.camelgames.ipError");
    private Logger rpcLog = LoggerFactory.getLogger("com.camelgames.rpc");

    static LoggerService instance = new LoggerService();

    public LoggerService() {
        instance = this;
    }

    public static void error(String info, Throwable e) {
        instance.errorLog.error(info, e);
    }

    public static void ipError(String ip) {
        RequestLogger logFormat = RequestContext.getRequestLogFormat();
        Map data = logFormat.getSummaryData();
        instance.ipErrorLog.error("ip create user error " + ip + ", " + JsonUtils.toString(data));
    }

    public static void error(String string, Object... params) {
        RequestLogger logFormat = RequestContext.getRequestLogFormat();
        Map data = logFormat.getSummaryData();
        data.put("log_error_message", string);
        instance.errorLog.error(JsonUtils.toString(data), params);
    }

    public static void error(RPCError error) {
        RequestLogger logFormat = RequestContext.getRequestLogFormat();
        Map data = logFormat.getSummaryData();
        String input = JsonUtils.toString(data);
        if (error.getCode() == RPCErrorType.ErrorInvokeError.id()) {
            instance.errorLog.error("input (" + input + "), code (" + error.getCode() + ")", error);
        } else {
            instance.rpcErrorLog.error("input (" + input + "), code (" + error.getCode() + ")");
        }
        // instance.debugLog.error(error.getDetails(), error);// 上线时必须注释掉
    }

    public static void logRequest(RequestContext request) {
        RequestLogger logFormat = RequestContext.getRequestLogFormat();
        Map data = logFormat.getSummaryData();
        String log = JsonUtils.toString(data);
        instance.rpcLog.info(log);
        instance.debugLog.info(log);
    }

    public static void debug(String string) {
        instance.debugLog.info(string);
    }

    public static void debug(String string, Object... params) {
        instance.debugLog.info(string, params);
    }

    public static void trace(String string, Object... params) {
        instance.debugLog.trace(string, params);
    }
}