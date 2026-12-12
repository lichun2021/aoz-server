package com.camelgames.crosskingdomwarserver.service;

import java.util.Map;
import java.util.Map.Entry;

import org.apache.mina.core.session.IoSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.camelgames.crosskingdomwarserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.log.EventLogger;
import com.camelgames.doomsdayserver.log.LogItem;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCUpdateAlliBattle;
import com.camelgames.messages.MessageBase;
import com.camelgames.rpc.RPCError;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.JsonUtils;

public class LoggerService {

    static LoggerService instance = new LoggerService();

    private Logger debugLog = LoggerFactory.getLogger("com.camelgames.debug");
    private Logger errorLog = LoggerFactory.getLogger("com.camelgames.error");
    private Logger rpcErrorLog = LoggerFactory.getLogger("com.camelgames.rpcError");
    private Logger paymentErrorLog = LoggerFactory.getLogger("com.camelgames.payError");
    private Logger rpcLog = LoggerFactory.getLogger("com.camelgames.rpc");
    private Logger outputLog = LoggerFactory.getLogger("com.camelgames.out");
    private Logger tcpErrorLog = LoggerFactory.getLogger("com.camelgames.tcpError");
    EventLogger eventLogger;
    EventLogger requestLogger;

    public LoggerService() {
        instance = this;
    }

    public EventLogger getEventLogger() {
        return eventLogger;
    }

    public void setEventLogger(EventLogger eventLogger) {
        this.eventLogger = eventLogger;
    }

    public EventLogger getRequestLogger() {
        return requestLogger;
    }

    public void setRequestLogger(EventLogger requestLogger) {
        this.requestLogger = requestLogger;
    }

    public static void error(String string, Object... params) {
        instance.errorLog.error(string, params);
        instance.debugLog.error(string, params);
    }

    public static void payError(String string, Object... params) {
        instance.paymentErrorLog.error(string, params);
        instance.debugLog.error(string, params);
    }

    public static void error(RPCError error) {
        LogItem logItem = RequestContext.getCurrentLogItem();
        logItem.rewards = null;
        if (error.getCode() == RPCErrorType.ErrorInvokeError.id()) {
            instance.errorLog.error(logItem.toString() + ", error (" + error.toString() + ")", error);
            instance.debugLog.error(logItem.toString() + ", error (" + error.toString() + ")", error);
        } else {
            instance.rpcErrorLog.error(logItem.toString() + ", error (" + error.toString() + ")", error);
        }
    }

    public static void logRequest() {
        LogItem logItem = RequestContext.getCurrentLogItem();
        instance.rpcLog.info(logItem.toString());
        if (instance.requestLogger != null) {
            instance.requestLogger.log(logItem);
        }
    }

    public static void logEvent() {
        LogItem logItem = RequestContext.getCurrentLogItem();
        if (instance.eventLogger != null) {
            instance.eventLogger.log(logItem);
        }
    }

    public static void error(String info, Exception e) {
        instance.errorLog.error(info, e);
        instance.debugLog.error(info, e);
    }

    public static void info(String string) {
        instance.debugLog.info(string);
    }

    public static void info(String string, Object... params) {
        instance.debugLog.info(string, params);
    }

    public static void debug(String string) {
        instance.debugLog.debug(string);
    }

    public static void tcperror(String info, Exception e) {
        instance.tcpErrorLog.error(info, e);
    }

    public static void tcpdump(IoSession session, byte[] data) {
        instance.tcpErrorLog.trace("session {} data {}", session, JsonUtils.toString(data));
    }

    public static void debug(String string, Object... params) {
        instance.debugLog.debug(string, params);
    }

    public static void trace(String string, Object... params) {
        instance.debugLog.trace(string, params);
    }

    public static void logOutput(IoSession session, MessageBase message) {
        Long userId = (Long) session.getAttribute("user_id");
        String log = String.format("session %s, uid=%s, %s %s", session.getId(), String.valueOf(userId), message.getClass().getSimpleName(), message.toString());
        if (message instanceof RPCUpdateAlliBattle.Response) {
            instance.outputLog.info(log);
        } else {
            instance.outputLog.debug(log);
        }
    }

    public static void logSoldiers(String logName, long userId, Map<Integer, Integer> soldiers, String... params) {
        for (Entry<Integer, Integer> entry : soldiers.entrySet()) {
            RewardLog log = new RewardLog(entry.getKey(), entry.getValue(), params);
            log.setLogName(logName);
            RequestContext.addRewardLog(userId, log);
        }
    }

    public static void logSoldiers(long userId, Map<Integer, Integer> soldiers, String params) {
        String logName = RequestContext.getCurrentContextName();
        logSoldiers(logName, userId, soldiers, params);

    }
}
