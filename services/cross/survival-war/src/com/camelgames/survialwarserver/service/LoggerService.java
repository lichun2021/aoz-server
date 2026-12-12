package com.camelgames.survialwarserver.service;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.log.BattleLogger;
import com.camelgames.doomsdayserver.log.EventLogger;
import com.camelgames.doomsdayserver.log.GvgItem;
import com.camelgames.doomsdayserver.log.LogItem;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.log.RewardLogger;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWar;
import com.camelgames.rpc.RPCError;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.survialwarserver.log.SurvivalGvgLogger;
import com.camelgames.survialwarserver.log.SurvivalWarLogger;
import com.camelgames.survialwarserver.rpc.RequestContext;
import com.camelgames.survialwarserver.world.SurvivalMapNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collection;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

public class LoggerService {
    private Logger debugLog = LoggerFactory.getLogger("com.camelgames.debug");
    private Logger errorLog = LoggerFactory.getLogger("com.camelgames.error");
    private Logger rpcErrorLog = LoggerFactory.getLogger("com.camelgames.rpcError");
    private Logger rpcLog = LoggerFactory.getLogger("com.camelgames.rpc");
    EventLogger eventLogger;
    EventLogger requestLogger;
    RewardLogger rewardLogger;
    BattleLogger battleLogger;
    SurvivalGvgLogger gvgLogger;
    SurvivalWarLogger survivalWarLogger;
    static LoggerService instance = new LoggerService();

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

    public static void logNodeBattle(long warId, BattleData battleData, SurvivalMapNode mapNode, Map<Long, Map<Integer, Integer>> allTroops, Set<Long> attackers, Set<Long> defenders, Set<Long> atkAlliIds, Set<Long> dfdAlliIds, Collection<Long> allianceIds) {
        try {
            long nodeId = mapNode.getId();
            int nodeLv = mapNode.getLevel();
            int soldierPop = allTroops.entrySet().stream()
                    .filter(t -> t.getKey() > 0)
                    .mapToInt(v -> WarriorConfManager.getInstance().getWarriorPopulation(v.getValue()))
                    .sum();
            int attackerPop = allTroops.entrySet().stream()
                    .filter(t -> attackers.contains(t.getKey()))
                    .mapToInt(v -> WarriorConfManager.getInstance().getWarriorPopulation(v.getValue()))
                    .sum();
            int defenderPop = allTroops.entrySet().stream()
                    .filter(t -> defenders.contains(t.getKey()))
                    .mapToInt(v -> WarriorConfManager.getInstance().getWarriorPopulation(v.getValue()))
                    .sum();
            Long activityId = 0L;
            Integer roundId = 0;
            SurvivalWar war = SurvivalService.instance.findSurvivalWar(warId);
            if (war != null) {
                activityId = war.getActivityId();
                roundId = war.getRound();
            }
            String v1 = activityId + "_" + roundId + "_" + nodeId + "_" + nodeLv + "_" + soldierPop;
            // 参与战斗的userId 包括npc
            String v2 = GameUtility.convertListToString(allTroops.keySet());
            // 参与战斗的联盟Id
            if (dfdAlliIds.isEmpty()) {
                // 防守方如果是NPC则加一个占位符
                dfdAlliIds.add(-1L);
            }
            String v3 = "win_" + (battleData.attackerWin ? GameUtility.convertListToString(atkAlliIds) : GameUtility.convertListToString(dfdAlliIds)) +
                    "_lose_" + (battleData.attackerWin ? GameUtility.convertListToString(dfdAlliIds) : GameUtility.convertListToString(atkAlliIds));
            String v4 = "win_" + (battleData.attackerWin ? attackerPop : defenderPop) +
                    "_lose_" + (battleData.attackerWin ? defenderPop : attackerPop);
            logSurvivalWar("survivalBattle", warId, 0, 0, 0, 0, 0, 0, v1, v2, v3, v4);
        } catch (Exception e) {
            LoggerService.error("add survival war battle log error. war id {}", warId);
        }
    }

    public static boolean isTraceEnabled() {
        return instance.debugLog.isTraceEnabled();
    }

    public static boolean isDebugEnabled() {
        return instance.debugLog.isDebugEnabled();
    }

    public SurvivalGvgLogger getGvgLogger() {
        return gvgLogger;
    }

    public void setGvgLogger(SurvivalGvgLogger gvgLogger) {
        this.gvgLogger = gvgLogger;
    }

    public SurvivalWarLogger getSurvivalWarLogger() {
        return survivalWarLogger;
    }

    public void setSurvivalWarLogger(SurvivalWarLogger survivalWarLogger) {
        this.survivalWarLogger = survivalWarLogger;
    }

    public static void logGvg(GvgItem gvgItem) {
        try {
            if (instance.gvgLogger != null) {
                instance.gvgLogger.log(gvgItem);
            }
        } catch (Exception e) {
            
        }
    }

    public static void logSurvivalWar(String name, long warId, long userId, long allianceId, int gid, int level, int count, long nodeId, String v1, String v2, String v3, String v4) {
        try {
            if (instance.survivalWarLogger != null) {
                instance.survivalWarLogger.log(name, warId, userId, allianceId, gid, level, count, nodeId, v1, v2, v3, v4);
            }
        } catch (Exception e) {
            
        }
    }
}