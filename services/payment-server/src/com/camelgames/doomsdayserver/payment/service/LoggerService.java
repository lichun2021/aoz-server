package com.camelgames.doomsdayserver.payment.service;

import com.camelgames.doomsdayserver.payment.rpc.RequestContext;
import com.camelgames.doomsdayserver.payment.rpc.RequestLogger;
import com.camelgames.rpc.RPCError;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.JsonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

public class LoggerService {
    private Logger debugLog = LoggerFactory.getLogger("com.camelgames.debug");
    private Logger errorLog = LoggerFactory.getLogger("com.camelgames.error");
    private Logger rpcErrorLog = LoggerFactory.getLogger("com.camelgames.rpcError");
    private Logger rpcLog = LoggerFactory.getLogger("com.camelgames.rpc");
    private Logger googleVoidedPurchase = LoggerFactory.getLogger("com.camelgames.googleVoidedPurchase");

    static LoggerService instance = new LoggerService();

    public LoggerService() {
        instance = this;
    }

    public static void error(String info, Exception e) {
        instance.errorLog.error(info, e);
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
    }

    public static void logRequest(RequestContext request) {
        RequestLogger logFormat = RequestContext.getRequestLogFormat();
        Map data = logFormat.getSummaryData();
        instance.rpcLog.info(JsonUtils.toString(data));
    }

    public static void logGoogleVoidedPurchase(String string) {
        instance.googleVoidedPurchase.info(string);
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