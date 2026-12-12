package com.camelgames.doomsdayserver.antibot.service;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.camelgames.doomsdayserver.antibot.rpc.RequestContext;
import com.camelgames.rpc.RPCError;
import com.camelgames.tools.JsonUtils;

public class LoggerService {
    private Logger debugLog = LoggerFactory.getLogger("com.camelgames.debug");
    private Logger errorLog = LoggerFactory.getLogger("com.camelgames.error");
    private Logger rpcErrorLog = LoggerFactory.getLogger("com.camelgames.rpcError");
    private Logger rpcLog = LoggerFactory.getLogger("com.camelgames.rpc");

    static LoggerService instance = new LoggerService();

    public LoggerService() {
        instance = this;
    }

    public static void error(String string, Object... params) {
        Map data = new HashMap();
        data.put("log_error_message", string);
        instance.errorLog.error(JsonUtils.toString(data), params);
    }

    public static void logError(String info, Exception e) {
        instance.errorLog.error(info, e);
    }

    public static void logError(String string, Object... params) {
        RequestLogger logFormat = RequestContext.getRequestLogFormat();
        Map data = logFormat.getSummaryData();
        data.put("log_error_message", string);
        instance.errorLog.error(JsonUtils.toString(data), params);
    }

    public static void logError(RPCError error) {
        RequestLogger logFormat = RequestContext.getRequestLogFormat();
        Map data = logFormat.getSummaryData();
        String input = JsonUtils.toString(data);
        instance.rpcErrorLog.info("input (" + input + "), code (" + error.getCode() + ")");
        instance.rpcErrorLog.error("error need login, input (" + input + "), code (" + error.getCode() + ")", error);
    }

    public static void logRequest(RequestContext request) {
        RequestLogger logFormat = RequestContext.getRequestLogFormat();
        Map data = logFormat.getSummaryData();
        instance.rpcLog.info(JsonUtils.toString(data));
    }

    public static void error(String info, Exception e) {
        instance.errorLog.error(info, e);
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