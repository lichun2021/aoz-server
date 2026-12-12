package com.camelgames.alliancebattleserver.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.apache.commons.lang.StringUtils;

import com.camelgames.Assertion;
import com.camelgames.alliancebattleserver.GameStorageManager;
import com.camelgames.alliancebattleserver.bean.AllianceWarBattleLog;
import com.camelgames.alliancebattleserver.bean.AllianceWarReplay;
import com.camelgames.alliancebattleserver.bean.GlobalBattleFieldWar;
import com.camelgames.alliancebattleserver.bean.TroopInfo;
import com.camelgames.alliancebattleserver.configs.AllianceWarConfManager;
import com.camelgames.alliancebattleserver.configs.AllianceWarConstantConfig;
import com.camelgames.alliancebattleserver.schedule.AllianceWarBeginFightEvent;
import com.camelgames.alliancebattleserver.schedule.AllianceWarFinishEvent;
import com.camelgames.alliancebattleserver.schedule.AllianceWarStartEvent;
import com.camelgames.alliancebattleserver.schedule.AllianceWarTimeoutEvent;
import com.camelgames.alliancebattleserver.schedule.ScheduleEvent;
import com.camelgames.alliancebattleserver.schedule.ScheduleEventManager;
import com.camelgames.alliancebattleserver.service.replay.AllianceWarReplayService;
import com.camelgames.alliancebattleserver.world.AllianceWarMapNode;
import com.camelgames.alliancebattleserver.world.AllianceWarMapNodeManager;
import com.camelgames.alliancebattleserver.world.WorldAlliBattleReplayManager;
import com.camelgames.alliancebattleserver.world.WorldAlliBattleReplayRecordList;
import com.camelgames.alliancebattleserver.world.WorldAllianceWar;
import com.camelgames.alliancebattleserver.world.WorldAllianceWarManager;
import com.camelgames.alliancebattleserver.world.WorldMessage;
import com.camelgames.alliancebattleserver.world.WorldMessageManager;
import com.camelgames.alliancebattleserver.world.WorldWarUser;
import com.camelgames.alliancebattleserver.world.WorldWatchingBattleManager;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.AlliBattleSyncType;
import com.camelgames.doomsdayserver.GameEnums.AllianceWarWinType;
import com.camelgames.doomsdayserver.GameEnums.CrossWarStatus;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMapNode.BattleFieldNodeType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.AllianceWarMapConf;
import com.camelgames.doomsdayserver.configs.AllianceWarNodeConf;
import com.camelgames.doomsdayserver.configs.AllianceWarScoreConfManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.doomsdayserver.cross.bean.AlliBattleFighter;
import com.camelgames.doomsdayserver.cross.bean.AlliBattleMatchFlag;
import com.camelgames.doomsdayserver.cross.bean.CrossAlliance;
import com.camelgames.doomsdayserver.cross.bean.CrossAllianceExt;
import com.camelgames.doomsdayserver.cross.bean.CrossUser;
import com.camelgames.doomsdayserver.cross.bean.CrossUserArmy;
import com.camelgames.doomsdayserver.cross.bean.CrossUserWar;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCFinishAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCSyncAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleNode;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleNodeContainer;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdataData;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdataUserData;
import com.camelgames.doomsdayserver.raid.AlliBattleScoreManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.Entry;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;

public class AllianceWarService {
    public static AllianceWarService instance;
    GameStorageManager storageManager;
    JdbcDBTool dbTool;
    JdbcDBTool readDbTool;

    public JdbcDBTool getReadDbTool() {
        return readDbTool;
    }

    public void setReadDbTool(JdbcDBTool readDbTool) {
        this.readDbTool = readDbTool;
    }

    public JdbcDBTool getDbTool() {
        return dbTool;
    }

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
    }

    public AllianceWarService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public long getAllianceCurrentWarId(long allianceId) {
        WorldAllianceWar currentWar = WorldAllianceWarManager.instance.getAllianceCurrentWar(allianceId);
        if (currentWar == null) {
            return 0;
        } else {
            return currentWar.getWarId();
        }
    }

    public List<AllianceWarMapNode> getWarNodes(long currentWarId) {
        WorldAllianceWar war = WorldAllianceWarManager.instance.getWarRead(currentWarId);
        List<Long> nodeIds = war.getAllNodeIds();
        List<AllianceWarMapNode> nodeList = new ArrayList<AllianceWarMapNode>();
        for (Long nodeId : nodeIds) {
            nodeList.add(AllianceWarMapNodeManager.instance.getReadNode(nodeId));
        }
        return nodeList;
    }

    public List<TroopInfo> getCurrentWarTroops(long warId) {
        return storageManager.query(TroopInfo.class, warId);
    }

    public Map<Long, TroopInfo> getTroopMap(long warId) {
        List<TroopInfo> list = getCurrentWarTroops(warId);
        Map<Long, TroopInfo> retMap = new HashMap<Long, TroopInfo>();
        for (TroopInfo troop : list) {
            retMap.put(troop.getUserId(), troop);
        }
        return retMap;
    }

    public List<TroopInfo> getMarchTroopsByWarId(long warId) {
        List<TroopInfo> allTroops = getCurrentWarTroops(warId);
        long nowLong = Time.nowLong();
        List<TroopInfo> retList = new ArrayList<TroopInfo>();
        for (TroopInfo tr : allTroops) {
            if (tr.getStatus() == TroopStatus.marching && tr.getEndMarchTime() > nowLong) {
                retList.add(tr);
            }
        }
        return retList;

    }

    public AlliBattle getDeclare(long declareId) {
        return storageManager.get(AlliBattle.class, declareId);
    }

    public void startWar(long declareId) {
        AlliBattle declare = getDeclare(declareId);

        if (declare == null) {
            LoggerService.error("error war declare:{} is null", declareId);
            return;
        } else {
            if (!canStartWar(declare)) {
                LoggerService.debug("error war:{} time invalid startTime:{},finisTime:{},state:{}", declareId, declare.getStartTime(), declare.getFinishTime(), declare.getStatus());
                return;
            }

            // 首先检查当前盟战涉及到的联盟是否还有一场战斗在内存
            WorldAllianceWar attackAnotherWar = WorldAllianceWarManager.instance.getAllianceCurrentWar(declare.getAttackAllianceId());
            if (attackAnotherWar != null) {
                LoggerService.error("attackAlliance has another war allianceId:{},warId:{}", declare.getAttackAllianceId(), attackAnotherWar.getId());
                return;
            }

            WorldAllianceWar defenceAnotherWar = WorldAllianceWarManager.instance.getAllianceCurrentWar(declare.getDefendAllianceId());
            if (defenceAnotherWar != null) {
                LoggerService.error("defAlliance has another war allianceId:{},warId:{}", declare.getDefendAllianceId(), defenceAnotherWar.getId());
                return;
            }

            long now = Time.nowLong();
            if (declare.getStatus() == CrossWarStatus.waiting) {
                AllianceWarReplayService.instance.getOrCreateWarReplay(declareId);
                declare.setStatus(CrossWarStatus.fight);
                updateDeclare(declare);
            }

            Map<Integer, AllianceWarNodeConf> nodeConfList = AllianceWarConfManager.instance.getAllConfs(declare.getMapIndex());
            List<Long> nodeList = new ArrayList<Long>();
            for (AllianceWarNodeConf nodeConf : nodeConfList.values()) {
                AllianceWarMapNode n = AllianceWarMapNodeManager.instance.addNodeToBattle(declare, nodeConf, declare.getMapIndex());
                nodeList.add(n.getId());
            }
            WorldAllianceWar alliWar = initAllianceWar(declare);
            alliWar.setAllNodeIds(nodeList);
            WorldAllianceWarManager.instance.createWar(alliWar);

            long loadTroopStartTime = Time.nowLong();
            LoggerService.debug("start load warTroops warId:{}", alliWar.getId());
            loadTroops(alliWar);
            LoggerService.debug("load troops warId:{} use time:{}ms,time:{}", alliWar.getId(), (Time.nowLong() - loadTroopStartTime), Time.nowLong());

            long finishTime = declare.getFinishTime();
            if (finishTime <= Time.nowLong()) {
                LoggerService.debug("war is finish startWar warId:{},startTime:{}, curTime:{}", declare.getId(), declare.getDeclareTime(), Time.nowLong());
                (new AllianceWarTimeoutEvent(declare.getId(), finishTime)).exec();
            } else {
                ScheduleEventManager.instance.submit(new AllianceWarTimeoutEvent(declare.getId(), finishTime));
            }

            long startTime = declare.getStartTime();
            long timeDiff = startTime - now;
            if (timeDiff > 0) {
                ScheduleEventManager.instance.submit(new AllianceWarBeginFightEvent(timeDiff, declare.getId()));
            } else {
                AllianceWarReplayService.instance.tryToInitReplay(declare);
            }
            LoggerService.debug("start war:{} use time:{}ms", alliWar.getId(), (Time.nowLong() - now));
        }
    }

    private void loadTroops(WorldAllianceWar war) {
        String sql = "select * from " + TroopInfo.EntryTableName + " where is_valid = 1 and war_id = ?";
        List<TroopInfo> troops = dbTool.queryList(sql, TroopInfo.class, new Object[] { war.getId() });

        Collections.sort(troops, new Comparator<TroopInfo>() {
            @Override
            public int compare(TroopInfo o1, TroopInfo o2) {
                if (o1.getTroopStatus() == TroopStatus.stay && o2.getTroopStatus() != TroopStatus.stay) {
                    return -1;
                } else if (o1.getTroopStatus() != TroopStatus.stay && o2.getTroopStatus() == TroopStatus.stay) {
                    return 1;
                }

                if ((o1.getEndMarchTime() - o2.getEndMarchTime()) == 0) {
                    return 0;
                } else {
                    return (o1.getEndMarchTime() - o2.getEndMarchTime()) > 0 ? 1 : -1;
                }
            }
        });
        for (TroopInfo troop : troops) {
            switch (troop.getStatus()) {
            case marching:
                // 执行行军操作
                AllianceTroopService.instance.goOnMarching(troop);
                break;
            case stay:
                AllianceTroopService.instance.arriveNode(troop);
                break;
            case battle:
                AllianceTroopService.instance.arriveNode(troop);
                break;
            default:
                break;
            }
        }
    }

    private boolean canStartWar(AlliBattle declare) {
        long now = Time.nowLong();
        if (declare.getStatus() == CrossWarStatus.waiting) {
            // 处于waiting状态但是 已经过期的war 不合法,不会参与结算
            return AllianceWarConfManager.instance.beforeGameStartValidTime(declare.getDeclareTime()) && declare.getFinishTime() > now;
        } else if (declare.getStatus() == CrossWarStatus.fight) {
            return true;
        }
        return false;
    }

    public WorldAllianceWar initAllianceWar(AlliBattle declare) {
        WorldAllianceWar worldAllianceWar = new WorldAllianceWar();
        worldAllianceWar.setAttackAllianceId(declare.getAttackAllianceId());
        worldAllianceWar.setDefenceAllianceId(declare.getDefendAllianceId());
        worldAllianceWar.setEndTime(declare.getFinishTime());
        worldAllianceWar.setId(declare.getId());
        worldAllianceWar.setStartTime(declare.getDeclareTime());
        worldAllianceWar.setState(declare.getStatus());
        worldAllianceWar.setWarId(declare.getId());
        worldAllianceWar.setMapIndex(declare.getMapIndex());
        return worldAllianceWar;
    }

    public void updateDeclare(AlliBattle declare) {
        storageManager.update(declare);

    }

    // 联盟战争结算
    public void winWarComplete(long warId, boolean isAttackWin, long attacker) {
        if (isAttackWin) {
            WorldAllianceWar war = WorldAllianceWarManager.instance.getWarWrite(warId);
            if (!isFightingWar(war)) {
                LoggerService.debug("warTimeout failed warId:{},state:{} is already finish", warId, war == null ? "null" : war.getState());
                return;
            }
            CrossUser user = BattleUserService.instance.getUser(attacker);
            long winAlliance = user.getAllianceId();
            Map<Long, Integer> towerMap = new HashMap<Long, Integer>();
            towerMap.put(war.getDefenceAllianceId(), 0);
            towerMap.put(war.getAttackAllianceId(), 0);

            long otherAlliance = war.getAttackAllianceId() == winAlliance ? war.getDefenceAllianceId() : war.getAttackAllianceId();

            LoggerService.debug("winWarComplete warId:{},winAlliance:{},otherAlliance:{}", war.getId(), winAlliance, otherAlliance);
            completeAllianceWar(war, winAlliance, AllianceWarWinType.completeWin, towerMap);

        }
    }

    // 方法用作特殊情况处理,会将线上的war删除
    public void removeWar(long warId) {
        // 时间到 结算
        WorldAllianceWar war = WorldAllianceWarManager.instance.getWarWrite(warId);
        if (war == null) {
            return;
        }
        List<Long> nodeList = war.getAllNodeIds();
        AllianceWarMapNodeManager.instance.lockNodes(nodeList.toArray(new Long[0]));
        for (Long nodeId : nodeList) {
            AllianceWarMapNode node = AllianceWarMapNodeManager.instance.getWriteNode(nodeId);
            node.delete();
        }

        war.delete();

        WorldWatchingBattleManager.instance.finishWatchingBattleState(war.getId(), CrossWarStatus.exception);
    }

    public void warTimeout(long warId) {
        // 时间到 结算
        WorldAllianceWar war = WorldAllianceWarManager.instance.getWarWrite(warId);
        if (!AllianceWarService.instance.isFightingWar(war)) {
            LoggerService.debug("warTimeout failed warId:{},state:{} is already finish", warId, war == null ? "null" : war.getState());
            return;
        }

        List<Long> nodeList = war.getAllNodeIds();
        AllianceWarMapNodeManager.instance.lockNodes(nodeList.toArray(new Long[0]));
        Map<Long, Integer> towerMap = new HashMap<Long, Integer>();
        towerMap.put(war.getDefenceAllianceId(), 0);
        towerMap.put(war.getAttackAllianceId(), 0);
        for (Long nodeId : nodeList) {
            AllianceWarMapNode node = AllianceWarMapNodeManager.instance.getWriteNode(nodeId);
            if (node.getBattleFieldNodeType() == BattleFieldNodeType.AlliWarHeadquarters) {
                continue;
            }
            long userId = node.getFirstDefencer();
            if (userId == UserInfo.NO_USER) {
                continue;
            }

            WorldWarUser user = CacheService.instance.getUser(userId);
            Long allianceId = user.getAllianceId();
            if (towerMap.containsKey(allianceId)) {
                towerMap.put(allianceId, towerMap.get(allianceId) + 1);
            } else {
                towerMap.put(allianceId, 1);
            }
        }
        long winAlliance = 0;
        AllianceWarWinType type = AllianceWarWinType.timeoutDraw;
        if (towerMap.get(war.getAttackAllianceId()) > towerMap.get(war.getDefenceAllianceId())) {
            type = AllianceWarWinType.timeoutWin;
            winAlliance = war.getAttackAllianceId();
        } else {
            if (towerMap.get(war.getAttackAllianceId()).compareTo(towerMap.get(war.getDefenceAllianceId())) != 0) {
                type = AllianceWarWinType.timeoutWin;
            } else {
                type = AllianceWarWinType.timeoutDraw;
            }
            winAlliance = war.getDefenceAllianceId();
        }
        LoggerService.debug("warTimeout warId:{},type:{},winAlliance:{} ,towerCount{}", war.getId(), type, winAlliance, JsonUtils.toString(towerMap));
        completeAllianceWar(war, winAlliance, type, towerMap);

    }

    public boolean isFightingWar(WorldAllianceWar war) {
        return war != null && war.getState() == CrossWarStatus.fight;
    }

    public void completeAllianceWar(WorldAllianceWar war, long winAlliance, AllianceWarWinType type, Map<Long, Integer> battlePoint) {
        List<Long> nodeList = war.getAllNodeIds();
        AllianceWarMapNodeManager.instance.lockNodes(nodeList.toArray(new Long[0]));

        AlliBattle allianceWar = AllianceWarService.instance.getDeclare(war.getId());

        allianceWar.setEndTime(Time.nowLong());
        allianceWar.setStatus(GameEnums.CrossWarStatus.finish);
        allianceWar.setType(type.id());
        allianceWar.setWinAlliance(winAlliance);
        long loseAlliance = allianceWar.getAttackAllianceId() == winAlliance ? allianceWar.getDefendAllianceId() : allianceWar.getAttackAllianceId();
        int winPoint = battlePoint.get(winAlliance);
        int losePoint = battlePoint.get(loseAlliance);

        long attackAllianceId = war.getAttackAllianceId();
        long defenceAllianceId = war.getDefenceAllianceId();
        CrossAllianceExt attackExt = getAllianceExtAndInit(attackAllianceId);
        CrossAllianceExt defenceExt = getAllianceExtAndInit(defenceAllianceId);

        initAllianceScore(attackAllianceId, attackExt);
        initAllianceScore(defenceAllianceId, defenceExt);

        allianceWar.setOldAttackScore(attackExt.getScore());
        allianceWar.setOldDefendScore(defenceExt.getScore());

        double d1 = 1.0d;
        // R’A =RA+600(SA-EA)
        double ea = d1 / (d1 + Math.pow(10, (defenceExt.getScore() - attackExt.getScore()) * d1 / GlobalConf.instance.getAlliBattleRewardRatio1()));
        double eb = d1 / (d1 + Math.pow(10, (attackExt.getScore() - defenceExt.getScore()) * d1 / GlobalConf.instance.getAlliBattleRewardRatio1()));

        int scoreA = calcScore(attackExt, ea, winAlliance, allianceWar.getType());
        int scoreB = calcScore(defenceExt, eb, winAlliance, allianceWar.getType());

        allianceWar.setNewAttackScore(attackExt.getScore());
        allianceWar.setNewDefendScore(defenceExt.getScore());
        updateDeclare(allianceWar);

        attackExt.increase(allianceWar.isAttackWin());
        defenceExt.increase(allianceWar.isDefendWin());
        this.updateAllianceExt(attackExt);
        this.updateAllianceExt(defenceExt);

        LoggerService.debug("calc alliance war score warId:{},attackEa:{},attackScore:{},defenceEa:{},defenceScore:{},oldAttScore:{},oldDefenceScore:{},attackAll:{},defenceAll:{},radio1:{},radio2:{}",
                war.getId(), ea, scoreA, eb, scoreB, allianceWar.getOldAttackScore(), allianceWar.getOldDefendScore(), attackAllianceId, defenceAllianceId, GlobalConf.instance
                        .getAlliBattleRewardRatio1(), GlobalConf.instance.getAlliBattleRewardRatio2());

        int winnerScore = winAlliance == attackAllianceId ? scoreA : scoreB;
        int loserScore = winAlliance == attackAllianceId ? scoreB : scoreA;

        ViewAlliBattleUpdataData updateData = ViewService.instance.createGameOverUpdateData(winAlliance, type.id(), winPoint, losePoint, winnerScore, loserScore);
        WorldMessageManager.instance.sendUpdateData(updateData, allianceWar.getId());
        AllianceWarReplayService.instance.createMessage(updateData, allianceWar.getId());

        // 清理战场数据
        for (Long nodeId : nodeList) {
            AllianceWarMapNode node = AllianceWarMapNodeManager.instance.getWriteNode(nodeId);
            node.delete();
        }
        war.delete();

        WorldWatchingBattleManager.instance.finishWatchingBattleState(war.getId(), CrossWarStatus.finish);

        final long warId = war.getId();
        ScheduleEventManager.instance.submit(new ScheduleEvent(GlobalConf.instance.getAlliBattleLiveDelay() * 3) {
            @Override
            public void exec() {
                LoggerService.debug("clear alliance war replay record list:" + warId);
                // 观战处理
                WorldAlliBattleReplayRecordList worldRecord = WorldAlliBattleReplayManager.instance.getRecordListWrite(warId);
                if (worldRecord != null) {
                    worldRecord.delete();
                }
            }

            @Override
            public String getId() {
                return "clear_war_record:" + UUID.randomUUID().toString();
            }
        });

        // 清理用户army和troop
        List<Long> crossUidList = new ArrayList<Long>();
        List<Long> attackUsers = BattleUserService.instance.getAllianceUsers(attackAllianceId);
        List<Long> defenceUsers = BattleUserService.instance.getAllianceUsers(defenceAllianceId);
        AllianceWarReplay replay = AllianceWarReplayService.instance.getOrCreateWarReplay(war.getId());
        replay.setAttackUsers(attackUsers);
        replay.setDefenceUsers(defenceUsers);
        replay.setConf(AllianceWarConfManager.instance.getMapConfByIndex(war.getMapIndex()));
        ViewAlliBattleNodeContainer nodeContainer = replay.getNodeContainer();
        if (nodeContainer == null) {
            ViewAlliBattleNodeContainer container = new ViewAlliBattleNodeContainer();
            // 异常情况 ,创建一个简化列表
            container.nodeList = AllianceWarReplayService.instance.createSimpleWarReplayNodeList(war.getId());
            replay.setNodeContainer(container);
        }
        AllianceWarReplayService.instance.updateReplay(replay);

        crossUidList.addAll(attackUsers);
        crossUidList.addAll(defenceUsers);

        for (Long userId : crossUidList) {
            CrossUserArmy uArmy = BattleUserService.instance.getUserArmy(userId);
            if (uArmy == null) {
                continue;
            }
            if (uArmy.getJoinedWarId() != war.getId()) {
                continue;
            }

            uArmy.reset();
            BattleUserService.instance.updateUserArmy(uArmy);

            TroopInfo troop = AllianceTroopService.instance.getTroopInfoByUserId(userId);
            if (troop != null) {
                AllianceTroopService.instance.deleteOldTroop(troop);
            }
        }

        // 发送finishAlliBattle命令
        long attackServer = allianceWar.getAttackServerId();
        long defendServer = allianceWar.getDefendServerId();
        RPCFinishAlliBattle.Response response = new RPCFinishAlliBattle.Response();
        response.warId = war.getId();
        response.success = true;

        WorldMessage attackMessage = new WorldMessage(response, war.getId());
        attackMessage.setServerId((int) attackServer);
        WorldMessageManager.instance.send(attackMessage);

        if (allianceWar.getAttackServerId() != allianceWar.getDefendServerId()) {
            response = new RPCFinishAlliBattle.Response();
            response.warId = war.getId();
            response.success = true;
            WorldMessage defendMessage = new WorldMessage(response, war.getId());
            defendMessage.setServerId((int) defendServer);
            WorldMessageManager.instance.send(defendMessage);
        }

        LoggerService.debug("finishAlliBattle attackServer:{},defendServer:{},msg:{}", attackServer, defendServer, response);
    }

    private int calcScore(CrossAllianceExt attackExt, double ea, long winAlliance, int type) {
        int sa = 0;
        int extScore = 0;
        if (attackExt.getId() == winAlliance) {
            sa = 1;
            if (type == AllianceWarWinType.completeWin.id()) {
                extScore = GlobalConf.instance.getAlliBattleRewardRatio2();
            }
        } else {
            if (type == AllianceWarWinType.completeWin.id()) {
                extScore = -GlobalConf.instance.getAlliBattleRewardRatio2();
            }
        }

        int addScore = (int) Math.round(600 * (sa - ea));
        addScore += extScore;
        attackExt.addScore(addScore);
        updateAllianceExt(attackExt);
        return addScore;
    }

    protected void initAllianceScore(long attackAllianceId, CrossAllianceExt attackExt) {
        if (attackExt.getScore() == 0 && attackExt.notFight()) {
            CrossAlliance attackAlliance = getCrossAlliance(attackAllianceId);
            int initScore = AllianceWarScoreConfManager.getInitScore(attackAlliance.getPower());
            attackExt.setScore(initScore);
            updateAllianceExt(attackExt);
        }
    }

    private void updateAllianceExt(CrossAllianceExt attackExt) {
        storageManager.update(attackExt);
    }

    public CrossAlliance getCrossAlliance(long allianceId) {
        return storageManager.get(CrossAlliance.class, allianceId);
    }

    private CrossAllianceExt getAllianceExtAndInit(long allianceId) {
        CrossAllianceExt ext = storageManager.get(CrossAllianceExt.class, allianceId);
        if (ext == null) {
            ext = new CrossAllianceExt();
            ext.setId(allianceId);
            createExt(ext);
        }
        return ext;
    }

    public CrossAllianceExt getAllianceExtOnly(long allianceId) {
        return storageManager.get(CrossAllianceExt.class, allianceId);
    }

    private void createExt(CrossAllianceExt ext) {
        storageManager.create(ext);

    }

    public CrossUserWar createCrossUserWar(long userId, long warId) {
        CrossUserWar ret = null;
        LoggerService.debug("getOrCreateCrossUserWar userId:{},warId:{}", userId, warId);
        ret = new CrossUserWar();
        ret.setUserId(userId);
        ret.setWarId(warId);
        storageManager.create(ret);
        return ret;
    }

    public void updateCrossUserWar(CrossUserWar userWar) {
        storageManager.update(userWar);
    }

    public void deleteCrossUserWar(CrossUserWar war) {
        storageManager.delete(war);
    }

    public long getUserHeaderQuarter(WorldAllianceWar war, long allianceId) {
        int mapIndex = war.getMapIndex();
        AllianceWarMapConf mapConf = AllianceWarConfManager.instance.getMapConfByIndex(mapIndex);
        int confIndex = -1;
        if (war.getAttackAllianceId() == allianceId) {
            confIndex = mapConf.getLeftHeader().getIndex();
        } else if (war.getDefenceAllianceId() == allianceId) {
            confIndex = mapConf.getRightHeader().getIndex();
        }
        if (confIndex < 0) {
            return -1;
        }

        return AllianceWarMapNode.toId(war.getId(), confIndex);
    }

    public void tryToLoadStartWarEvent() {
        // 找到前后2个小时的战斗,向前错开1个小时的原因是如果服务器在临界点重启,再次重启会出现declare_time 小于 当前时间的情况
        String sql = "select * from " + AlliBattle.EntryTableName + " where war_status = ? and battle_server_id = ? and declare_time > ? and declare_time < ?";
        List<AlliBattle> declareList = storageManager.getMysqlStorageProvider().getDbTool().queryList(sql, AlliBattle.class, new Object[] { GameEnums.CrossWarStatus.waiting.id(),
                AllianceWarConstantConfig.alli_battle_server_id, Time.nowLong() - Time.Hour, Time.nowLong() + Time.Hour });
        for (AlliBattle declare : declareList) {
            long startTime = declare.getDeclareTime();
            long diff = startTime - Time.nowLong();
            // 提前2*GlobalConf.instance.getJoinAlliBattleTime() 分启动定时器
            if (diff > Time.Minute * (GlobalConf.instance.getJoinAlliBattleTime() * 2)) {
                continue;
            }

            if (ScheduleEventManager.instance.hasFuture(AllianceWarStartEvent.getEventId(declare.getId()))) {
                continue;
            } else {
                LoggerService.debug("start warStart Event warId:{}", declare.getId());
                submitStartWarEvent(declare);
            }
        }
    }

    private void submitStartWarEvent(AlliBattle declare) {
        long aheadOfTime = (GlobalConf.instance.getJoinAlliBattleTime() + 1) * Time.Minute;
        long now = Time.nowLong();
        long declareTime = declare.getDeclareTime() - aheadOfTime;
        long delay = declareTime - now;
        delay = delay < 0 ? 0 : delay;
        ScheduleEventManager.instance.submit(new AllianceWarStartEvent(declare.getId(), delay));
    }

    public Map<Long, ViewUserSimple> getUserSimpleMapByAllianceId(long attackAlliance, long defenceAlliance) {
        String sql = "select id,name,alliance_id from " + CrossUser.EntryTableName + " where alliance_id = ? or  alliance_id = ?;";
        List<Map> rsList = storageManager.getMysqlStorageProvider().getDbTool().getList(sql, new Object[] { attackAlliance, defenceAlliance });
        Map<Long, ViewUserSimple> retMap = new HashMap<Long, ViewUserSimple>();
        for (Map m : rsList) {
            ViewUserSimple simple = new ViewUserSimple();
            long id = ((Number) m.get("id")).longValue();
            String name = (String) m.get("name");
            long allianceId = ((Number) m.get("alliance_id")).longValue();
            simple.id = id;
            simple.name = name;
            simple.allianceId = allianceId;
            retMap.put(id, simple);
        }

        return retMap;
    }

    public Map<Long, ViewUserSimple> createUserSimples(AllianceWarReplay replay) {
        List<Long> allUser = new ArrayList<Long>();
        allUser.addAll(replay.getAttackUsers());
        allUser.addAll(replay.getDefenceUsers());
        String uidSql = StringUtils.join(allUser, ",");
        if (StringUtils.isBlank(uidSql)) {
            return new HashMap<Long, ViewUserSimple>();
        } else {
            String sql = "select id,name,alliance_id from " + CrossUser.EntryTableName + " where id in (" + uidSql + ");";
            List<Map> rsList = readDbTool.getList(sql, new Object[0]);
            Map<Long, ViewUserSimple> retMap = new HashMap<Long, ViewUserSimple>();
            for (Map m : rsList) {
                ViewUserSimple simple = new ViewUserSimple();
                long id = ((Number) m.get("id")).longValue();
                String name = (String) m.get("name");
                long allianceId = ((Number) m.get("alliance_id")).longValue();
                simple.id = id;
                simple.name = name;
                simple.allianceId = allianceId;
                retMap.put(id, simple);
            }
            return retMap;
        }
    }

    public void setTruceTime(long allianceId, int time) {
        CrossAllianceExt ext = AllianceWarDeclareService.instance.findCrossAllianceExt(allianceId);
        Assertion.isFalse(Time.isSameWeek(ext.getChangeTruceTime(), Time.nowLong()), RPCErrorType.ErrorAllianceBattleChangeTruceTimeLimit, "alliance %d change armistice time twice a week",
                allianceId);
        ext.setStartTruce(time);
        ext.setChangeTruceTime(Time.nowLong());
        this.updateAllianceExt(ext);
    }

    public GlobalBattleFieldWar createBattleFieldWar(long leftAllianceId, long rightAllianceId, AlliBattleSyncType type, int serverId, long startTime, long finishTime) {
        GlobalBattleFieldWar war = new GlobalBattleFieldWar();
        war.setLeftAllianceId(leftAllianceId);
        war.setRightAllianceId(rightAllianceId);
        war.setWarType(type);
        war.setCreateServerId(serverId);
        war.setStartTime(startTime);
        war.setFinishTime(finishTime);
        storageManager.create(war);
        return war;
    }

    public int calcKillScore(long warId, long userId) {
        int score = 0;
        List<CrossUserWar> list = this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + CrossUserWar.EntryTableName + " where war_id=? and user_id=?",
                CrossUserWar.class, new Object[] { warId, userId });
        for (CrossUserWar userWar : list) {
            score += calcKillScore(userWar.getKilledLevelCount());
        }
        return score;
    }

    public int calcKillScore(Map<Integer, Integer> map) {
        return AlliBattleScoreManager.calcKillScore(map);
    }

    public List<CrossUserWar> getWarUserList(long warId) {
        return this.storageManager.query(CrossUserWar.class, warId);
    }

    public void forceRemoveAllianceWar(long warId) {
        // 其他异常,打印日志,将war从内存移除
        LoggerService.error("timeout error warId:{} force remove", warId);

        // 打印当前城堡占领情况
        AlliBattle alliWar = AllianceWarService.instance.getDeclare(warId);
        alliWar.setStatus(CrossWarStatus.exception);
        AllianceWarDeclareService.instance.updateCrossWarDeclare(alliWar);

        long attackAid = alliWar.getAttackAllianceId();
        List<Long> attackUsers = BattleUserService.instance.getAllianceUsers(attackAid);
        long defenceAid = alliWar.getDefendAllianceId();
        List<Long> defenceUsers = BattleUserService.instance.getAllianceUsers(defenceAid);
        List<Long> crossUidList = new ArrayList<Long>();
        crossUidList.addAll(attackUsers);
        crossUidList.addAll(defenceUsers);

        Map<Long, Set<Long>> towerMap = new HashMap<Long, Set<Long>>();
        towerMap.put(attackAid, new HashSet<Long>());
        towerMap.put(defenceAid, new HashSet<Long>());
        stAllianceTower(attackAid, attackUsers, towerMap);
        stAllianceTower(defenceAid, defenceUsers, towerMap);

        CrossAllianceExt attExt = AllianceWarService.instance.getAllianceExtOnly(attackAid);
        CrossAllianceExt defExt = AllianceWarService.instance.getAllianceExtOnly(defenceAid);
        int attScore = attExt == null ? 0 : attExt.getScore();
        int defScore = defExt == null ? 0 : defExt.getScore();

        LoggerService.debug("force remove alliancwar warId:{},towerCount:{},attScore:{},defScore:{}", warId, JsonUtils.toString(towerMap), attScore, defScore);
        AllianceWarService.instance.removeWar(warId);
    }

    protected void stAllianceTower(long attackAid, List<Long> attackUsers, Map<Long, Set<Long>> towerMap) {
        for (Long uid : attackUsers) {
            TroopInfo troop = AllianceTroopService.instance.getTroopInfoByUserId(uid);
            if (troop == null) {
                continue;
            }
            if (troop.getTroopStatus() == TroopStatus.stay) {
                towerMap.get(attackAid).add(troop.getCurrentHomeNode());
            }
        }
    }

    public void submitCompleteWarEvent(long warId, long winner, long nodeId) {
        LoggerService.debug("submitCompleteWarEvent warId:{},nodeId:{},winner:{}", warId, nodeId, winner);
        WorldAllianceWar worldWar = WorldAllianceWarManager.instance.getWarWrite(warId);
        if (worldWar != null) {
            WorldAllianceWarManager.instance.updateWaitingFinish(worldWar);
        }
        AllianceWarFinishEvent event = new AllianceWarFinishEvent(warId, winner, nodeId);
        if (!ScheduleEventManager.instance.hasFuture(event.getId())) {
            ScheduleEventManager.instance.submit(event);
        }

    }

    public RPCSyncAlliBattle.Response syncAlliBattleByUser(CrossUser user, WorldAllianceWar war) {
        RPCSyncAlliBattle.Response response = new RPCSyncAlliBattle.Response();

        response.myAllianceId = user.getAllianceId();
        response.revert = war.getAttackAllianceId() != user.getAllianceId();

        CrossUserArmy userArmy = BattleUserService.instance.getUserArmy(user.getId());
        if (userArmy != null && userArmy.getJoinedWarId() == war.getId()) {
            // 用户加入了盟战
            response.joinUserId = user.getId();
        }

        long userBattleId = AllianceWarBattleService.instance.getCurrentBattleId(user.getId());
        if (userBattleId > 0) {
            response.battleId = userBattleId;
        }

        long warId = war.getId();
        response.nodes = new ArrayList<ViewAlliBattleNode>();
        List<AllianceWarMapNode> allNodes = AllianceWarService.instance.getWarNodes(warId);
        Map<Long, TroopInfo> allTroops = AllianceWarService.instance.getTroopMap(warId);
        List<TroopInfo> allMarchingTroops = AllianceWarService.instance.getMarchTroopsByWarId(warId);
        for (AllianceWarMapNode node : allNodes) {
            Map<Long, Long> defencers = node.getDefendTroops();
            ViewAlliBattleNode viewNode = ViewService.instance.createNodeSimpleView(node);
            response.nodes.add(viewNode);
            for (Long userId : defencers.keySet()) {
                TroopInfo defTroop = allTroops.get(userId);
                if (defTroop != null) {
                    if (viewNode.troops == null) {
                        viewNode.troops = new ArrayList<ViewAlliBattleTroop>();
                    }
                    viewNode.troops.add(ViewService.instance.createViewTroop(defTroop));
                }
            }
        }

        response.marches = ViewService.instance.createMarchViewList(allMarchingTroops);
        response.userData = new ViewAlliBattleUpdataUserData();
        if (response.joinUserId != null && response.joinUserId > 0) {
            TroopInfo troop = AllianceTroopService.instance.getTroopInfoByUserId(user.getId());
            response.userData.usertroops = ViewService.instance.createUserTroopView(troop);
        }
        WorldAllianceWarManager.instance.addWarWatcher(warId, user.getId());
        long now = Time.nowLong();
        if (war.getStartTime() > now) {
            response.userData.battleLeftTime = (int) ((now - war.getStartTime()) / 1000);
        } else {
            int leftTime = (int) ((war.getEndTime() - now) / 1000);
            response.userData.battleLeftTime = leftTime > 0 ? leftTime : 0;
        }

        if (userArmy != null) {
            response.userData.army = userArmy.getGarrisonSoldier();
            response.userData.wounded = GameUtility.convertMapToIntList(userArmy.getWoundedSoldier());
            response.userData.treatment = GameUtility.convertMapToIntList(userArmy.getTreatmentSoldier());
            response.userData.treatmentTime = userArmy.getTimeLeft();
            response.userData.backHomeMojo = userArmy.backHomeMojo();
        }
        response.userData.killScore = AllianceWarService.instance.calcKillScore(warId, user.getId());

        response.warId = warId;
        response.warType = AlliBattleSyncType.battle.id();
        response.currentStage = 1;
        response.totalStage = 1;
        return response;
    }

    public List<CrossUserWar> getWarUserListFromReadDbTool(long warId) {
        String sql = "select * from " + CrossUserWar.EntryTableName + " where war_id = ?";
        return readDbTool.queryList(sql, CrossUserWar.class, new Object[] { warId });
    }

    public AlliBattleMatchFlag getMatchFlag(int serverId) {
        return this.storageManager.get(AlliBattleMatchFlag.class, serverId);
    }

    public boolean isLessThan120Day(int serverId) {
        AlliBattleMatchFlag f = AllianceWarService.instance.getMatchFlag(serverId);
        if (f == null) {
            return false;
        } else {
            return f.getMatchType() == 0;
        }
    }

    public List<Integer> getLessThan120DayServerList() {
        return this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select server_id from " + AlliBattleMatchFlag.EntryTableName + " where match_type=0",
                Integer.class);
    }

    public List<AlliBattleFighter> findFighters(long warId) {
        return storageManager.query(AlliBattleFighter.class, warId);
    }

    public void createFighter(AlliBattleFighter fighter) {
        this.storageManager.create(fighter);
    }

    public void addFighterToWar(long warId, long allianceId, long userId) {
        List<AlliBattleFighter> list = this.findFighters(warId);
        AlliBattleFighter fighter = null;
        for (AlliBattleFighter l : list) {
            if (l.getUserId() == userId) {
                fighter = l;
                break;
            }
        }
        if (fighter == null) {
            fighter = new AlliBattleFighter();
            fighter.setUserId(userId);
            fighter.setWarId(warId);
            fighter.setAllianceId(allianceId);
            this.createFighter(fighter);
        }
    }

    public void updateFighterCount(long allianceId) {
        int warCount = 4;
        List<Map> rows = this.readDbTool.getList("select war_id, count(1) as c from " + AlliBattleFighter.EntryTableName + " where alliance_id=" + allianceId + " group by war_id desc limit "
                + warCount, new Object[] {});
        int total = 0;
        if (rows.size() == warCount) {
            for (Map row : rows) {
                total += ((Number) row.get("c")).intValue();
            }
        }
        if (total > 0) {
            CrossAllianceExt ext = AllianceWarDeclareService.instance.findCrossAllianceExt(allianceId);
            ext.setFighterCount(total / warCount);
            AllianceWarDeclareService.instance.updateCrossAllianceExt(ext);
        }
    }

    public void logBattleLog(long userId, long warId, Map<Long, Map<Integer, Integer>> woundedSoliderMap, Map<Long, Map<Integer, Integer>> killSoliderMap) {
        if (userId == UserInfo.NPC_USER || userId == UserInfo.NO_USER)
            return;
        long wound = 0;
        long kill = 0;
        if (woundedSoliderMap.containsKey(userId)) {
            Map<Integer, Integer> m = woundedSoliderMap.get(userId);
            for (int v : m.values()) {
                wound += v;
            }
        }
        if (killSoliderMap.containsKey(userId)) {
            Map<Integer, Integer> m = killSoliderMap.get(userId);
            for (int v : m.values()) {
                kill += v;
            }
        }
        if (wound == 0 || kill == 0) {
            return;
        }
        AllianceWarBattleLog log = new AllianceWarBattleLog();
        log.setUserId(userId);
        log.setWarId(warId);
        log.setWound(wound);
        log.setKill(kill);
        
        int wound_1_3 = 0;
        int wound_4_6 = 0;
        int wound_7_9 = 0;
        int wound_10 = 0;
        
        int kill_1_3 = 0;
        int kill_4_6 = 0;
        int kill_7_9 = 0;
        int kill_10 = 0;
        
        CrossUser crossUser = BattleUserService.instance.getUser(userId);
        if (woundedSoliderMap.containsKey(userId)) {
            Map<Integer, Integer> m = woundedSoliderMap.get(userId);
            for (java.util.Map.Entry<Integer, Integer> entry : m.entrySet()) {
                int gid = entry.getKey();
                WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(gid);
                if(conf != null){
                    if(conf.getLevel() >= 0 && conf.getLevel() <3){
                        wound_1_3 += entry.getValue();
                    }
                    else if(conf.getLevel() >= 3 && conf.getLevel() <6){
                        wound_4_6 += entry.getValue();
                    }
                    else if(conf.getLevel() >= 6 && conf.getLevel() <9){
                        wound_7_9 += entry.getValue();
                    }
                    else if(conf.getLevel() >= 9){
                        wound_10 += entry.getValue();
                    }
                }
            }
        }
        if (killSoliderMap.containsKey(userId)) {
            Map<Integer, Integer> m = woundedSoliderMap.get(userId);
            for (java.util.Map.Entry<Integer, Integer> entry : m.entrySet()) {
                int gid = entry.getKey();
                WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(gid);
                if(conf != null){
                    if(conf.getLevel() >= 0 && conf.getLevel() <3){
                        kill_1_3 += entry.getValue();
                    }
                    else if(conf.getLevel() >= 3 && conf.getLevel() <6){
                        kill_4_6 += entry.getValue();
                    }
                    else if(conf.getLevel() >= 6 && conf.getLevel() <9){
                        kill_7_9 += entry.getValue();
                    }
                    else if(conf.getLevel() >= 9){
                        kill_10 += entry.getValue();
                    }
                }
            }
        }
        
        if(crossUser != null){
            log.setAllianceId(crossUser.getAllianceId());
        }
        
        log.setWound_1_3(wound_1_3);
        log.setWound_4_6(wound_4_6);
        log.setWound_7_9(wound_7_9);
        log.setWound_10(wound_10);
        
        log.setKill_1_3(kill_1_3);
        log.setKill_4_6(kill_4_6);
        log.setKill_7_9(kill_7_9);
        log.setKill_10(kill_10);
        
        this.storageManager.create(log);
    }

}
