package com.camelgames.crossmineserver.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.camelgames.crossmineserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.log.BattleLogger;
import com.camelgames.doomsdayserver.log.BattleStatLogger;
import com.camelgames.doomsdayserver.log.EventLogger;
import com.camelgames.doomsdayserver.log.LogItem;
import com.camelgames.doomsdayserver.log.RewardLogger;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.rpc.RPCError;
import com.camelgames.rpc.RPCErrorType;

public class CrossMineLoggerService {
    private Logger debugLog = LoggerFactory.getLogger("com.camelgames.debug");
    private Logger errorLog = LoggerFactory.getLogger("com.camelgames.error");
    private Logger rpcErrorLog = LoggerFactory.getLogger("com.camelgames.rpcError");
    private Logger rpcLog = LoggerFactory.getLogger("com.camelgames.rpc");
    EventLogger eventLogger;
    EventLogger requestLogger;
    RewardLogger rewardLogger;
    BattleLogger battleLogger;
    BattleStatLogger battleStatLogger;

    static CrossMineLoggerService instance = new CrossMineLoggerService();

    public CrossMineLoggerService() {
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

    public RewardLogger getRewardLogger() {
        return rewardLogger;
    }

    public void setRewardLogger(RewardLogger rewardLogger) {
        this.rewardLogger = rewardLogger;
    }

    public BattleLogger getBattleLogger() {
        return battleLogger;
    }

    public void setBattleLogger(BattleLogger battleLogger) {
        this.battleLogger = battleLogger;
    }

    public BattleStatLogger getBattleStatLogger() {
        return battleStatLogger;
    }

    public void setBattleStatLogger(BattleStatLogger battleStatLogger) {
        this.battleStatLogger = battleStatLogger;
    }

    public static void error(String string, Object... params) {
        instance.errorLog.error(string, params);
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
        // TODO
        LogItem logItem = RequestContext.getCurrentLogItem();
        instance.rpcLog.info(logItem.toString());
    }

    public static void logEvent() {
        // TODO
        LogItem logItem = RequestContext.getCurrentLogItem();
    }

    public static void error(String info, Exception e) {
        instance.errorLog.error(info, e);
        instance.debugLog.error(info, e);
    }

    public static void debug(String info, Exception e) {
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

    public static void debug(String string, Object... params) {
        instance.debugLog.debug(string, params);
    }

    public static void trace(String string, Object... params) {
        instance.debugLog.trace(string, params);
    }

    public static boolean isTraceEnabled() {
        return instance.debugLog.isTraceEnabled();
    }

    public static boolean isDebugEnabled() {
        return instance.debugLog.isDebugEnabled();
    }

    public static void logBattleStat(long battleReportId, int fightTime, BattleData battleData) {
        if (instance.battleStatLogger != null) {
            instance.battleStatLogger.log(battleReportId, fightTime, battleData);
        }
    }

}