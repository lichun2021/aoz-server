package com.camelgames.doomsdayserver.service;

import com.amazonaws.auth.profile.ProfileCredentialsProvider;
import com.amazonaws.services.kinesisfirehose.AmazonKinesisFirehose;
import com.amazonaws.services.kinesisfirehose.AmazonKinesisFirehoseClientBuilder;
import com.camelgames.doomsdayserver.bean.UserData;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.log.BattleLogger;
import com.camelgames.doomsdayserver.log.BattleStatLogger;
import com.camelgames.doomsdayserver.log.BattleStatPveLogger;
import com.camelgames.doomsdayserver.log.CrossMessageTimeLogger;
import com.camelgames.doomsdayserver.log.EntryObjectStatLogger;
import com.camelgames.doomsdayserver.log.EventLogger;
import com.camelgames.doomsdayserver.log.IODebugLogger;
import com.camelgames.doomsdayserver.log.KinesisExceptionLogger;
import com.camelgames.doomsdayserver.log.LogItem;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.log.RewardLogger;
import com.camelgames.doomsdayserver.log.ScheduleEventTimeLogger;
import com.camelgames.doomsdayserver.log.SnapshotLogger;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSync;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.battle.BattleResult;
import com.camelgames.messages.MessageBase;
import com.camelgames.rpc.RPCError;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import org.apache.commons.lang.StringUtils;
import org.apache.mina.core.session.IoSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class LoggerService {
    private Logger debugLog = LoggerFactory.getLogger("com.camelgames.debug");
    private Logger errorLog = LoggerFactory.getLogger("com.camelgames.error");
    private Logger rpcErrorLog = LoggerFactory.getLogger("com.camelgames.rpcError");
    private Logger paymentErrorLog = LoggerFactory.getLogger("com.camelgames.payError");
    private Logger rpcLog = LoggerFactory.getLogger("com.camelgames.rpc");
    private Logger outputLog = LoggerFactory.getLogger("com.camelgames.out");
    private Logger tcpErrorLog = LoggerFactory.getLogger("com.camelgames.tcpError");
    private Logger crossTcpErrorLog = LoggerFactory.getLogger("com.camelgames.crossTcpError");
    private Logger cheatLog = LoggerFactory.getLogger("com.camelgames.cheat");
    EventLogger eventLogger;
    EventLogger requestLogger;
    RewardLogger rewardLogger;
    BattleLogger battleLogger;
    BattleStatLogger battleStatLogger;
    BattleStatPveLogger battleStatPveLogger;
    SnapshotLogger snapshotLogger;
    IODebugLogger ioDebugLogger;
    CrossMessageTimeLogger crossMessageTimeLogger;
    EntryObjectStatLogger entryObjectStatLogger;
    ScheduleEventTimeLogger scheduleEventTimeLogger;
    KinesisExceptionLogger kinesisExceptionLogger;
    static LoggerService instance = new LoggerService();

    public LoggerService() {
        instance = this;
    }

    public void init() {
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

    public SnapshotLogger getSnapshotLogger() {
        return snapshotLogger;
    }

    public void setSnapshotLogger(SnapshotLogger snapshotLogger) {
        this.snapshotLogger = snapshotLogger;
    }

    public IODebugLogger getIoDebugLogger() {
        return ioDebugLogger;
    }

    public void setIoDebugLogger(IODebugLogger ioDebugLogger) {
        this.ioDebugLogger = ioDebugLogger;
    }

    public CrossMessageTimeLogger getCrossMessageTimeLogger() {
        return crossMessageTimeLogger;
    }

    public void setCrossMessageTimeLogger(CrossMessageTimeLogger crossMessageTimeLogger) {
        this.crossMessageTimeLogger = crossMessageTimeLogger;
    }

    public EntryObjectStatLogger getEntryObjectStatLogger() {
        return entryObjectStatLogger;
    }

    public void setEntryObjectStatLogger(EntryObjectStatLogger entryObjectStatLogger) {
        this.entryObjectStatLogger = entryObjectStatLogger;
    }

    public ScheduleEventTimeLogger getScheduleEventTimeLogger() {
        return scheduleEventTimeLogger;
    }

    public void setScheduleEventTimeLogger(ScheduleEventTimeLogger scheduleEventTimeLogger) {
        this.scheduleEventTimeLogger = scheduleEventTimeLogger;
    }

    public BattleStatPveLogger getBattleStatPveLogger() {
        return battleStatPveLogger;
    }

    public void setBattleStatPveLogger(BattleStatPveLogger battleStatPveLogger) {
        this.battleStatPveLogger = battleStatPveLogger;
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
            if (error.getCode() == RPCErrorType.ErrorBanUser.id()) {
                instance.rpcErrorLog.error(logItem.toString() + ", error (" + error.toString() + ")");
            } else {
                instance.rpcErrorLog.error(logItem.toString() + ", error (" + error.toString() + ")", error);
            }
        }
        if (instance.kinesisExceptionLogger != null) {
            instance.kinesisExceptionLogger.log(logItem, error);
        }
    }

    public static void logRequest() {
        LogItem logItem = RequestContext.getCurrentLogItem();
        instance.rpcLog.info(logItem.toString());
        if (instance.requestLogger != null && RequestContext.isCurrentContextLog()) {
            instance.requestLogger.log(logItem);
        } else if (instance.rewardLogger != null && (logItem.rewards != null && !logItem.rewards.isEmpty())) {
            instance.rewardLogger.log(logItem);
        }
    }

    public static void logEvent() {
        LogItem logItem = RequestContext.getCurrentLogItem();
        if (instance.eventLogger != null && RequestContext.isCurrentContextLog()) {
            instance.eventLogger.log(logItem);
        } else if (instance.rewardLogger != null && (logItem.rewards != null && !logItem.rewards.isEmpty())) {
            instance.rewardLogger.log(logItem);
        }
    }

    public static void error(String info, Throwable e) {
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

    public static void logCheat(String string, Object... params) {
        instance.cheatLog.debug(string, params);
    }

    public static void tcperror(String info, Exception e) {
        instance.tcpErrorLog.error(info, e);
    }

    public static void crossTcpError(String info, Exception e) {
        instance.crossTcpErrorLog.error(info, e);
    }

    public static void logCrossTcpError(String string, Object... params) {
        instance.crossTcpErrorLog.info(string, params);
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

    public static void logIOInfo(long userId, MessageBase msg) {
        if (ConstantConfig.is_allow_test_api && instance.ioDebugLogger != null) {
            instance.ioDebugLogger.log(userId, msg);
        }
    }

    public static void logIOInfo(long userId, MessageBase msg, long msgTime) {
        if (ConstantConfig.is_allow_test_api && instance.ioDebugLogger != null) {
            instance.ioDebugLogger.log(userId, msg, msgTime);
        }
    }

    public static void logOutput(IoSession session, MessageBase message) {
        Long userId = (Long) session.getAttribute("user_id");
        logIOInfo(userId != null ? userId.longValue() : 0, message);
        if (message instanceof RPCSync.Response) {
            if (instance.outputLog.isInfoEnabled()) {
                String log = String.format("session %s, uid=%s, %s %s", session.getId(), String.valueOf(userId), message.getClass().getSimpleName(), message.toString());
                instance.outputLog.info(log);
            }
        } else {
            if (instance.outputLog.isDebugEnabled()) {
                String log = String.format("session %s, uid=%s, %s %s", session.getId(), String.valueOf(userId), message.getClass().getSimpleName(), message.toString());
                instance.outputLog.debug(log);
            }
        }
    }

    public static void logSoldiers(long userId, Map<Integer, Integer> soldiers, String... params) {
        logSoldiers(null, userId, soldiers, params);
    }

    public static void logSoldiers(String logName, long userId, Map<Integer, Integer> soldiers, String... params) {
        for (Entry<Integer, Integer> entry : soldiers.entrySet()) {
            RewardLog log = new RewardLog(entry.getKey(), entry.getValue(), params);
            log.setLogName(logName);
            RequestContext.addRewardLog(userId, log);
        }
    }

    public static void logBattle(BattleResult result) {
        try {
            if (instance.battleLogger != null) {
                instance.battleLogger.log(result);
            }
        } catch (Exception e) {
            error("add battle log error ", e);
        }
    }

    public static void logUserSnapshot(long userId) {
        try {
            if (instance.snapshotLogger == null) {
                return;
            }
            // instance.snapshotLogger.log(userId);
        } catch (Exception e) {
            error("add user snapshot error, user=" + userId, e);
        }
    }

    public static UserData getUserSnapshot(long userId, Date date) {
        if (instance.snapshotLogger == null) {
            return null;
        }
        return instance.snapshotLogger.getUserSnapshot(userId, date);
    }

    public static List<LogItem> getUserSnapshots(long userId, Date date) {
        return instance.snapshotLogger.getUserSnapshots(userId, date);
    }

    public static boolean isTraceEnabled() {
        return instance.debugLog.isTraceEnabled();
    }

    public static boolean isDebugEnabled() {
        return instance.debugLog.isDebugEnabled();
    }

    public static void onBootstrap() {
        if (!StringUtils.isEmpty(ConstantConfig.kinesisCredentail) && !StringUtils.isEmpty(ConstantConfig.kinesisStreamName)
                && !StringUtils.isEmpty(ConstantConfig.kinesisStreamRegion)) {
            try {
                ProfileCredentialsProvider credentialsProvider = new ProfileCredentialsProvider(ConstantConfig.kinesisCredentail, "default");
                AmazonKinesisFirehose client = AmazonKinesisFirehoseClientBuilder.standard().withCredentials(credentialsProvider)
                        .withRegion(ConstantConfig.kinesisStreamRegion)
                        .build();
                instance.kinesisExceptionLogger = new KinesisExceptionLogger(client, instance.errorLog, ConstantConfig.kinesisStreamName);
                instance.debugLog.debug("success init kinesis exception logger system!");
            } catch (Throwable e) {
                instance.errorLog.error("init kinesis logger error!", e);
            }
        }
    }

    public static void logCrossMessageTime(long userId, int action, int size, long timeNow, int totalDelay, int localDelay, String logData) {
        if (instance.crossMessageTimeLogger != null) {
            instance.crossMessageTimeLogger.log(userId, action, size, Time.nowLong(), totalDelay, localDelay, logData);
        }

    }

    public static void logEntryObjectStat(String contextName, long finishTime, long t, int totalCount, int userCount) {
        if (instance.entryObjectStatLogger != null) {
            instance.entryObjectStatLogger.log(contextName, finishTime, t, totalCount, userCount);
        }
    }

    public static void logScheduleEventTime(String className, String eventId, long expectStartTime, long realStartTime, long execStartTime, long execFinishTime,
            long commitFinishTime, boolean success, int execCount, long lockTime, long battleTime) {
        if (instance.scheduleEventTimeLogger != null) {
            instance.scheduleEventTimeLogger.log(className, eventId, expectStartTime, realStartTime, execStartTime, execFinishTime, commitFinishTime, success,
                    execCount, lockTime, battleTime);
        }
    }

    public static void logBattleStat(long battleReportId, int fightTime, BattleData battleData) {
        if (instance.battleStatLogger != null) {
            instance.battleStatLogger.log(battleReportId, fightTime, battleData);
        }
    }

    public static void logBattleStatPve(long battleReportId, int fightTime, BattleData battleData, int npcLevel) {
        if (instance.battleStatPveLogger != null) {
            instance.battleStatPveLogger.log(battleReportId, fightTime, battleData, npcLevel);
        }
    }


}