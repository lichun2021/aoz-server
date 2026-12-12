package com.camelgames.doomsdayserver.raid;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.AlliBattleSyncType;
import com.camelgames.doomsdayserver.GameEnums.AllianceRaidStatus;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.battlefield.DefaultBattleLogic;
import com.camelgames.doomsdayserver.battlefield.bean.BattleUnit;
import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMapNode;
import com.camelgames.doomsdayserver.battlefield.world.BattlefieldNodeBattle;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.alliraid.AlliPveNpcTroopExtra;
import com.camelgames.doomsdayserver.bean.alliraid.AlliPveTroopInfo;
import com.camelgames.doomsdayserver.bean.alliraid.AllianceRaid;
import com.camelgames.doomsdayserver.bean.alliraid.AllianceRaidArmy;
import com.camelgames.doomsdayserver.bean.alliraid.AllianceRaidFlagUser;
import com.camelgames.doomsdayserver.bean.alliraid.BattleFieldReplay;
import com.camelgames.doomsdayserver.bean.alliraid.BattleFieldReplayScene;
import com.camelgames.doomsdayserver.configs.AllianceRaidConfManager;
import com.camelgames.doomsdayserver.configs.AllianceRaidTroopConf;
import com.camelgames.doomsdayserver.configs.AllianceWarMapConf;
import com.camelgames.doomsdayserver.configs.AllianceWarMapNodeConfManager;
import com.camelgames.doomsdayserver.configs.AllianceWarNodeConf;
import com.camelgames.doomsdayserver.configs.BattleFieldNodeConfManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCSyncAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCUpdateAlliBattle.Response;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleNode;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleNodeContainer;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdataUserData;
import com.camelgames.doomsdayserver.raid.battlelogic.AlliPveBattleLogic;
import com.camelgames.doomsdayserver.raid.battlelogic.AlliPveBattleService;
import com.camelgames.doomsdayserver.raid.battlelogic.AlliPveMarchingService;
import com.camelgames.doomsdayserver.raid.manager.AllianceRaidMailManager;
import com.camelgames.doomsdayserver.raid.manager.AllianceRaidRankManager;
import com.camelgames.doomsdayserver.raid.schedule.AlliPveNormalBuffRefreshEvent;
import com.camelgames.doomsdayserver.raid.schedule.AlliPveNpcMoveEvent;
import com.camelgames.doomsdayserver.raid.schedule.AlliPveWarBeginFightEvent;
import com.camelgames.doomsdayserver.raid.schedule.AlliPveWarStartEvent;
import com.camelgames.doomsdayserver.raid.schedule.AlliPveWarTimeoutEvent;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AlliPveTroopService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.world.WorldAlliPveWatcherManager;
import com.camelgames.doomsdayserver.world.WorldAllianceRaid;
import com.camelgames.doomsdayserver.world.WorldAllianceRaidManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class AlliancePveWarService {
    public static AlliancePveWarService instance;
    protected DefaultBattleLogic battleLogic;
    protected GameStorageManager storageManager;

    public AlliancePveWarService() {
        instance = this;
    }

    public DefaultBattleLogic getBattleLogic() {
        return battleLogic;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void setBattleLogic(DefaultBattleLogic battleLogic) {
        this.battleLogic = battleLogic;
    }

    public List<BattleFieldMapNode> getWarNodes(long warId) {
        WorldAllianceRaid war = WorldAllianceRaidManager.getInstance().getReadRaid(warId);
        List<BattleFieldMapNode> nodeList = new ArrayList<BattleFieldMapNode>();
        if (war != null) {
            List<Long> nodeIds = war.getAllNodeIds();
            for (Long nodeId : nodeIds) {
                nodeList.add(battleLogic.getReadNode(nodeId));
            }
        }
        return nodeList;
    }

    public void startWar(long declareId) {
        AllianceRaid declare = AllianceRaidService.instance.getRaidById(declareId);
        if (declare == null) {
            LoggerService.debug("start war error raidId:{} is null", declareId);
            return;
        }

        if (!canStartWar(declare)) {
            LoggerService.error("error war:{} time invalid startTime:{},finisTime:{},state:{}", declareId, declare.getStartTime(), declare.getFinishTime(), declare.getStatus());
            return;
        }

        // 当前联盟不能有另外一场联盟副本开启
        WorldAllianceRaid raid = WorldAllianceRaidManager.getInstance().getAllianceCurrentWar(declare.getAllianceId());
        if (raid != null) {
            LoggerService.debug("error another allianceRaid:{},allianceId:{}", raid.getId(), declare.getAllianceId());
            return;
        }

        boolean firstStart = false;
        if (declare.getStatus() == AllianceRaidStatus.waiting) {
            AlliancePveReplayService.instance.getOrCreateWarReplay(declareId);
            declare.setStatus(AllianceRaidStatus.fight);
            updateRaid(declare);
            firstStart = true;
        }

        long now = Time.nowLong();
        WorldAllianceRaid alliWar = loadWar(declare, firstStart, false);
        // 创建watcher对象
        WorldAlliPveWatcherManager.getInstance().createWatcher(alliWar.getId());

        long finishTime = declare.getFinishTime();
        if (finishTime <= Time.nowLong()) {
            LoggerService.debug("war is finish startWar warId:{},startTime:{}, curTime:{}", declare.getId(), declare.getStartTime(), Time.nowLong());
            (new AlliPveWarTimeoutEvent(declare.getId(), finishTime)).exec();
        } else {
            ScheduleEventManager.instance.submit(new AlliPveWarTimeoutEvent(declare.getId(), finishTime));
        }

        long startTime = declare.getStartTime();
        long timeDiff = startTime - now;
        if (timeDiff > 0) {
            ScheduleEventManager.instance.submit(new AlliPveWarBeginFightEvent(timeDiff, declare.getId()));
        } else {
            Map<Integer, BattleFieldReplayScene> sceneMap = AlliancePveReplayService.instance.getAllReplayLevelsMap(declareId);
            if (!sceneMap.containsKey((int) declareId)) {
                AlliancePveReplayService.instance.tryToUpdate(declare.getId(), declare.getMapOffset(), declare.getCurrentMapindex());
            }
        }
        // 启动一个buff 刷新事件
        ScheduleEventManager.instance.submit(new AlliPveNormalBuffRefreshEvent(declare.getId(), GlobalConf.instance.getAlliRaidBuffRefreshTime()));

        LoggerService.debug("start war:{} use time:{}ms", alliWar.getId(), (Time.nowLong() - now));

    }

    // 重新加载一个地图
    protected WorldAllianceRaid loadWar(AllianceRaid declare, boolean initNpc, boolean isEnterNewScene) {
        LoggerService.debug("loadWar mapIndex:{} ",declare.getCurrentMapindex());
        Map<Integer, AllianceWarNodeConf> nodeConfList = BattleFieldNodeConfManager.instance.getAllConfs(declare.getCurrentMapindex());
        List<Long> nodeList = new ArrayList<Long>();
        for (AllianceWarNodeConf nodeConf : nodeConfList.values()) {
            BattleFieldMapNode n = battleLogic.addNodeToBattle(declare.getId(), nodeConf, declare.getCurrentMapindex());
            nodeList.add(n.getId());
        }
        WorldAllianceRaid alliWar = initAllianceRaid(declare);
        alliWar.setAllNodeIds(nodeList);
        WorldAllianceRaidManager.getInstance().createWar(alliWar);

        if (initNpc) {
            Map<Long, AlliPveTroopInfo> allWarTroop = AlliPveTroopService.instance.getCurrentWarTroopMapWrite(alliWar.getId());
            for (AlliPveTroopInfo pveTroop : allWarTroop.values()) {
                if (pveTroop.isNpc()) {
                    AlliPveTroopService.instance.removeNpcTroop(pveTroop);
                }
            }

            // 创建npc军队
            for (AllianceWarNodeConf nodeConf : nodeConfList.values()) {
                List<Integer> troopConfList = nodeConf.getNpcTroopIds();
                for (Integer troopConfId : troopConfList) {
                    AllianceRaidTroopConf troopConf = BattleFieldNodeConfManager.instance.getRaidTroopById(troopConfId);
                    if (troopConf == null) {
                        LoggerService.debug("troopconf is null confId:{},nodeId:{}", troopConfId, nodeConf.getId());
                        continue;
                    }
                    long initNpcNextMoveTime = alliWar.getStartTime() + troopConf.startActionTime * Time.Second;
                    if (isEnterNewScene) {
                        if (troopConf.startActionTime < 5) {
                            //enternode的时候会重新设置下次运动时间,在开启新地图的时候,一次enter
                            initNpcNextMoveTime = Time.nowLong() + 5 * Time.Second;
                        } else {
                            initNpcNextMoveTime = Time.nowLong() + troopConf.startActionTime * Time.Second;
                        }

                    }
                    if (troopConf.getTroopCount() <= 1) {
                        AlliPveTroopService.instance.createNpcTroop(alliWar, troopConfId, nodeConf, initNpcNextMoveTime);
                    } else {
                        for (int i = 0; i < troopConf.getTroopCount(); i++) {
                            long nextMoveTime = troopConf.getMoveInterval() * i * Time.Second + initNpcNextMoveTime;
                            AlliPveTroopInfo tr = AlliPveTroopService.instance.createNpcTroop(alliWar, troopConfId, nodeConf, nextMoveTime);
                            LoggerService.trace("create npc troop confId:{},nodeId:{},nextMoveTime:{},index:{},allianceId:{},warId:{},troopId:{}", troopConf.getId(), nodeConf.getId(), nextMoveTime,
                                    i, alliWar.getAllianceId(), alliWar.getId(), tr.getId());
                        }
                    }
                }
            }
        }

        long loadTroopStartTime = Time.nowLong();
        LoggerService.debug("start load warTroops warId:{}", alliWar.getId());
        loadTroops(alliWar);
        LoggerService.debug("load troops warId:{} use time:{}ms", alliWar.getId(), (Time.nowLong() - loadTroopStartTime));

        // 启动npc军队行军计时器
        List<AlliPveNpcTroopExtra> extraList = AlliPveTroopService.instance.getNpcExtraList(alliWar.getId());
        for (AlliPveNpcTroopExtra extra : extraList) {
            AllianceRaidTroopConf trConf = AllianceRaidConfManager.instance.getNpcTroopConf(extra.getConfId());
            // 只有一种npc可以移动
            if (trConf.isMoved()) {
                long delay = extra.getNextMoveTime() - Time.nowLong();
                if (delay <= 0) {
                    (new AlliPveNpcMoveEvent(extra.getNextMoveTime(), extra.getId())).exec();
                } else {
                    LoggerService.debug("create npc move event troop:{},time:{}", extra.getId(), extra.getNextMoveTime());
                    ScheduleEventManager.instance.submit(new AlliPveNpcMoveEvent(extra.getNextMoveTime(), extra.getId()));
                }
            }
        }
        return alliWar;
    }

    private void loadTroops(WorldAllianceRaid raid) {
        String sql = "select * from " + AlliPveTroopInfo.EntryTableName + " where is_valid = 1 and war_id = ?";
        List<AlliPveTroopInfo> troops = GameStorageManager.getInstance().getDbTool().queryList(sql, AlliPveTroopInfo.class, new Object[] { raid.getId() });

        Collections.sort(troops, new Comparator<AlliPveTroopInfo>() {
            @Override
            public int compare(AlliPveTroopInfo o1, AlliPveTroopInfo o2) {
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
        for (AlliPveTroopInfo troop : troops) {
            switch (troop.getStatus()) {
            case marching:
                // 执行行军操作
                AlliPveMarchingService.instance.goOnMarching(troop);
                break;
            case stay:
                AlliPveMarchingService.instance.arriveNode(troop);
                break;
            case battle:
                AlliPveMarchingService.instance.arriveNode(troop);
                break;
            default:
                break;
            }
        }

    }

    private WorldAllianceRaid initAllianceRaid(AllianceRaid alliRaid) {
        WorldAllianceRaid worldRaid = new WorldAllianceRaid(alliRaid.getId(), alliRaid.getMapOffset());
        worldRaid.setAllianceId(alliRaid.getAllianceId());
        worldRaid.setWarId(alliRaid.getId());
        worldRaid.setStartTime(alliRaid.getStartTime());
        worldRaid.setEndTime(alliRaid.getFinishTime());
        worldRaid.setState(alliRaid.getStatus());
        worldRaid.setId(alliRaid.getId());
        worldRaid.setMapIndex(alliRaid.getCurrentMapindex());
        worldRaid.setConfId(alliRaid.getGroupId());
        return worldRaid;
    }

    private void updateRaid(AllianceRaid declare) {
        storageManager.update(declare);

    }

    // 提前30分钟开启
    private boolean canStartWar(AllianceRaid raid) {
        long now = Time.nowLong();
        if (raid.getStatus() == AllianceRaidStatus.waiting) {
            // 处于waiting状态但是 已经过期的war 不合法,不会参与结算
            return beforeGameStartValidTime(raid.getStartTime()) && raid.getFinishTime() > now;
        } else if (raid.getStatus() == AllianceRaidStatus.fight) {
            return true;
        }
        return false;
    }

    private boolean beforeGameStartValidTime(long startTime) {
        long preTime = GlobalConf.instance.getAlliRaidOpenTime() * Time.Minute + Time.Minute;
        long now = Time.nowLong();
        return startTime <= now + preTime;
    }

    // 怪物攻击了大本营
    public void losePveWar(AllianceRaid raid) {
        WorldAllianceRaid worldRaid = WorldAllianceRaidManager.getInstance().getWriteRaid(raid.getId());
        if (worldRaid == null || worldRaid.isFinish()) {
            LoggerService.debug("pvewar {} is complete", raid.getId());
            return;
        }

        LoggerService.debug("lose pveWar npc attack header raid:{},alliance:{}", raid.getId(), raid.getAllianceId());
        raid.setWin(false);
        AllianceRaidService.instance.update(raid);
        completeRaid(raid);
    }

    public void warTimeout(long warId) {
        WorldAllianceRaid worldRaid = WorldAllianceRaidManager.getInstance().getWriteRaid(warId);
        if (worldRaid == null || worldRaid.isFinish()) {
            LoggerService.debug("pvewar {} is complete", warId);
            return;
        }
        AllianceRaid raid = AllianceRaidService.instance.getRaidById(warId);

        LoggerService.debug("timeout pveWar npc attack header raid:{},alliance:{}", raid.getId(), raid.getAllianceId());
        raid.setWin(false);
        AllianceRaidService.instance.update(raid);
        completeRaid(raid);

    }

    // 战胜了当前关卡
    public void winPveWar(AllianceRaid raid) {
        LoggerService.debug("winPveWar warId:{},mapOffset:{}", raid.getId(), raid.getMapOffset());
        int confId = raid.getGroupId();
        List<Integer> groupMapList = AllianceRaidConfManager.instance.getGroupConfs(confId);
        Collections.sort(groupMapList);

        int mapOffset = raid.getMapOffset();
        if (mapOffset == groupMapList.size() - 1 || mapOffset < 0) {
            raid.setWin(true);
            raid.addPassedMapId(raid.getMapOffset());
            updateRaid(raid);
            completeRaid(raid);
        } else {
            int newOffset = mapOffset + 1;
            enterNewRaid(raid, groupMapList.get(newOffset), newOffset);
        }
    }

    private void enterNewRaid(AllianceRaid raid, int mapIndex, int newOffset) {
        raid.setCurrentMapOffset(newOffset);
        AllianceRaidService.instance.update(raid);

        WorldAllianceRaid worldRaid = WorldAllianceRaidManager.getInstance().getWriteRaid(raid.getId());

        worldRaid.delete();

        List<Long> nodeList = worldRaid.getAllNodeIds();
        battleLogic.lockNodes(nodeList.toArray(new Long[0]));
        // 清理战场数据
        for (Long nodeId : nodeList) {
            BattleFieldMapNode node = battleLogic.getWriteNode(nodeId);
            // List<Long> marchingTroops =
            // Lists.newArrayList(node.getMarchingTroops().keySet());
            // for (Long marchId : marchingTroops) {
            // BattleFieldMarch march = battleLogic.getWriteTroop(marchId);
            // if (march != null) {
            // march.delete();
            // }
            // }

            if (node.isInBattle()) {
                BattlefieldNodeBattle battle = AlliPveBattleLogic.instance.getBattleWrite(node.getBattleId());
                battle.delete();
            }

            node.delete();
        }

        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(raid.getAllianceId());
        int headQuarter = AllianceWarMapNodeConfManager.instance.getAttackHeadQuarterIndex(mapIndex);
        long toNodeId = BattleFieldMapNode.toId(raid.getId(), headQuarter, mapIndex);
        for (AllianceMember mem : members) {
            AlliPveTroopInfo troop = AlliPveTroopService.instance.getAlliPveTroopByUser(mem.getUserId());
            if (troop != null && troop.isValid()) {
                troop.setToNodeId(toNodeId);
                troop.setFromNodeId(toNodeId);
                troop.setTroopStatus(TroopStatus.stay);
                troop.setEndMarchTime(0);
                AlliPveTroopService.instance.deleteTroop(troop);

                AlliPveTroopInfo newTroop = (AlliPveTroopInfo) troop.clone();
                newTroop.setEntryObjectId(0);
                AlliPveTroopService.instance.createNewTroop(newTroop);

            }
        }
        loadWar(raid, true, true);
        ViewAlliBattleNodeContainer container = new ViewAlliBattleNodeContainer();
        container.nodeList = AlliancePveReplayService.instance.createAllianceWarReplayNodeList(raid.getId());
        AllianceWarMapConf mapConf = BattleFieldNodeConfManager.instance.getMapConfByIndex(mapIndex);

        AlliancePveReplayService.instance.tryToUpdate(raid.getId(), raid.getMapOffset(), raid.getCurrentMapindex());

        // 向客户端推送syncAlliBattle
        // 创建syncAlliBattle 返回给客户端
        List<Long> allPlayers = WorldAlliPveWatcherManager.getInstance().getWatchersInWar(raid.getId());
        LoggerService.debug("winPvewar sync change map respone to user:{}", JsonUtils.toString(allPlayers));
        // 首先发送enterAlliBattle
        WorldAllianceRaid war = WorldAllianceRaidManager.getInstance().getReadRaid(raid.getId());
        for (Long uid : allPlayers) {
            UserInfo user = AccountService.instance.getUserInfo(uid);
            RPCSyncAlliBattle.Response syncAlliResponse = createSyncAlliBattleResponse(user, war);
            syncAlliResponse.nextConf = mapConf;
            syncAlliResponse.revert = false;
            WorldMessageManager.instance.send(uid, syncAlliResponse);

            RequestContext.getAlliBattleUpdateUserData(uid).teamScore = raid.getTeamScore();
        }

    }

    public RPCSyncAlliBattle.Response createSyncAlliBattleResponse(UserInfo user, WorldAllianceRaid war) {
        RPCSyncAlliBattle.Response response = new RPCSyncAlliBattle.Response();
        response.myAllianceId = user.getAllianceId();

        AllianceRaid allianceRaid = AllianceRaidService.instance.getRaidById(war.getId());
        AllianceRaidArmy userArmy = AllianceRaidArmyService.instance.getRaidArmy(user.getId());
        if (userArmy != null && userArmy.getWarId() == war.getId()) {
            // 用户加入了盟战
            response.joinUserId = user.getId();
        }

        long userBattleId = AlliPveBattleService.instance.getCurrentBattleId(user.getId());
        if (userBattleId > 0) {
            response.battleId = userBattleId;
        }

        long warId = war.getId();
        response.nodes = new ArrayList<ViewAlliBattleNode>();
        List<BattleFieldMapNode> allNodes = AlliancePveWarService.instance.getWarNodes(warId);
        Map<Long, AlliPveTroopInfo> allTroops = AlliPveTroopService.instance.getCurrentWarTroopMapRead(warId);
        List<BattleUnit> allMarchingTroops = AlliPveTroopService.instance.getMarchTroopsReadByWarId(warId);
        for (BattleFieldMapNode node : allNodes) {
            Map<Long, Long> defencers = node.getDefendTroops();
            ViewAlliBattleNode viewNode = BattleFieldViewService.instance.createNodeSimpleView(node);
            response.nodes.add(viewNode);
            for (Long userId : defencers.keySet()) {
                AlliPveTroopInfo defTroop = allTroops.get(userId);
                if (defTroop != null) {
                    if (viewNode.troops == null) {
                        viewNode.troops = new ArrayList<ViewAlliBattleTroop>();
                    }
                    viewNode.troops.add(BattleFieldViewService.instance.createViewTroop(defTroop));
                }
            }
        }

        response.marches = BattleFieldViewService.instance.createMarchViewList(allMarchingTroops);
        response.userData = new ViewAlliBattleUpdataUserData();
        if (userArmy != null) {
            response.userData = ViewService.instance.createBattleUpdateUserData(userArmy);
        }
        response.warType = AlliBattleSyncType.raid.id();
        response.currentStage = allianceRaid.getMapOffset() + 1;
        response.totalStage = AllianceRaidConfManager.instance.getGroupConfs(allianceRaid.getGroupId()).size();

        if (response.joinUserId != null && response.joinUserId > 0) {
            AlliPveTroopInfo troop = AlliPveTroopService.instance.getAlliPveTroopByUser(user.getId());
            response.userData.usertroops = BattleFieldViewService.instance.createUserTroopView(troop);

            AllianceRaidFlagUser flag = AllianceRaidFlagService.instance.findUserFlag(warId, user.getId());

            response.userData.personalScore = AllianceRaidMailManager.calcKillScore(flag);
            response.userData.teamScore = allianceRaid.getTeamScore();
            response.userData.killScore = AllianceRaidFlagService.instance.calcKillSoliderScore(warId, user.getId());
        }
        WorldAlliPveWatcherManager.getInstance().enterAllianceRaid(warId, user.getId());
        long now = Time.nowLong();
        if (war.getStartTime() > now) {
            response.userData.battleLeftTime = (int) ((now - war.getStartTime()) / 1000);
        } else {
            int leftTime = (int) ((war.getEndTime() - now) / 1000);
            response.userData.battleLeftTime = leftTime > 0 ? leftTime : 0;
        }
        response.warId = warId;
        response.success = true;
        return response;
    }

    private void completeRaid(AllianceRaid raid) {
        LoggerService.debug("completeRaid raidId : {} allianceId : {}",raid.getId(),raid.getAllianceId());
        raid.setStatus(AllianceRaidStatus.finish);
        raid.setEndTime(Time.nowLong());
        AllianceRaidService.instance.update(raid);

        AllianceRaidRankManager.instance.record(raid);

        WorldAllianceRaid worldRaid = WorldAllianceRaidManager.getInstance().getWriteRaid(raid.getId());
        if (worldRaid == null) {
            return;
        }
        worldRaid.setState(AllianceRaidStatus.finish);
        worldRaid.delete();

        List<Long> allPlayers = WorldAlliPveWatcherManager.getInstance().getWatchersInWar(worldRaid.getId());

        // 删除watcher
        WorldAlliPveWatcherManager.getInstance().removeWatcher(raid.getId());

        AlliPveBattleLogic.instance.lockNodes(worldRaid.getAllNodeIds().toArray(new Long[0]));
        // 内存数据清空
        for (Long nodeId : worldRaid.getAllNodeIds()) {
            BattleFieldMapNode node = battleLogic.getWriteNode(nodeId);
            node.delete();
        }
        
        clearAllNodeBattle(raid.getId());

        // 删除所有npc_troop,重置用户troop
        Map<Long, AlliPveTroopInfo> warTroop = AlliPveTroopService.instance.getCurrentWarTroopMapWrite(raid.getId());
        List<Long> attackers = new ArrayList<Long>();
        for (AlliPveTroopInfo troop : warTroop.values()) {
            if (troop.getUserId() == UserInfo.NPC_USER) {
                AlliPveTroopService.instance.removeNpcTroop(troop);
            } else {
                AlliPveTroopService.instance.deleteTroop(troop);
                attackers.add(troop.getUserId());
            }
        }

        ScheduleEventManager.instance.cancelFuture(AlliPveNormalBuffRefreshEvent.getEventId(raid.getId()));

        AllianceRaidArmyService.instance.resetRaid(raid.getId());

        BattleFieldReplay replay = AlliancePveReplayService.instance.getOrCreateWarReplay(raid.getId());
        replay.setFinishTime(Time.nowLong());
        replay.setAttackUsers(attackers);
        replay.setDefenceUsers(Lists.newArrayList(UserInfo.NPC_USER));
        replay.setTotalStage(AllianceRaidConfManager.instance.getGroupConfs(raid.getGroupId()).size());
        AlliancePveReplayService.instance.updateReplay(replay);

        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(raid.getAllianceId());
        alliance.passRaid(raid.getGroupId(), raid.isWin());
        AllianceService.instance.update(alliance);

        AllianceRaidMailManager.sendAllianceRaidRewardMail(raid.getId());

        Response gameOverResponse = BattleFieldViewService.instance.createGameOverUpdateData(raid.isWin() ? raid.getAllianceId() : UserInfo.NPC_USER, raid.getUseTime(), raid.getGroupId());
        AlliancePveReplayService.instance.createMessage(gameOverResponse.updateData, raid.getId());

        WorldMessageManager.instance.send(allPlayers, gameOverResponse);
    }

    public void tryToLoadStartWarEvent() {
        String sql = "select * from " + AllianceRaid.EntryTableName + " where status = ? ";
        List<AllianceRaid> declareList = storageManager.getMysqlStorageProvider().getDbTool().queryList(sql, AllianceRaid.class, new Object[] { GameEnums.AllianceRaidStatus.waiting.id() });
        for (AllianceRaid declare : declareList) {
            long startTime = declare.getStartTime();
            long diff = startTime - Time.nowLong();
            // 提前2*GlobalConf.instance.getJoinAlliBattleTime() 分启动定时器
            if (diff > Time.Minute * (GlobalConf.instance.getAlliRaidOpenTime() * 2)) {
                continue;
            }

            if (ScheduleEventManager.instance.hasFuture(AlliPveWarStartEvent.getEventId(declare.getId()))) {
                continue;
            } else {
                LoggerService.debug("start warStart Event warId:{}", declare.getId());
                submitStartWarEvent(declare);
            }
        }
    }

    private void submitStartWarEvent(AllianceRaid declare) {
        long aheadOfTime = (GlobalConf.instance.getAlliRaidOpenTime() + 1) * Time.Minute;
        long now = Time.nowLong();
        long declareTime = declare.getStartTime() - aheadOfTime;
        long delay = declareTime - now;
        delay = delay < 0 ? 0 : delay;
        ScheduleEventManager.instance.submit(new AlliPveWarStartEvent(declare.getId(), delay));

    }

    public long getHeadQuarterNode(long userId, long warId) {
        if (userId == UserInfo.NPC_USER) {
            WorldAllianceRaid allianceRaid = WorldAllianceRaidManager.getInstance().getReadRaid(warId);
            int headQuarterIndex = AllianceWarMapNodeConfManager.instance.getDefencerHeadQuarterInde(allianceRaid.getMapIndex());
            return BattleFieldMapNode.toId(allianceRaid.getId(), headQuarterIndex, allianceRaid.getMapIndex());
        } else {
            WorldAllianceRaid allianceRaid = WorldAllianceRaidManager.getInstance().getReadRaid(warId);
            int headQuarterIndex = AllianceWarMapNodeConfManager.instance.getAttackHeadQuarterIndex(allianceRaid.getMapIndex());
            return BattleFieldMapNode.toId(allianceRaid.getId(), headQuarterIndex, allianceRaid.getMapIndex());
        }
    }
    
    private void clearAllNodeBattle(long warId) {
        List<Long> battleList = AlliPveBattleLogic.instance.getNodeBattleManager().getBattleByWarId(warId);
        for (Long battleId : battleList) {
            BattlefieldNodeBattle battle = AlliPveBattleLogic.instance.getBattleWrite(battleId);
            if (battle != null) {
                LoggerService.debug("clear all alliPveBattle id:{},warId:{}", battleId, warId);
                battle.delete();
            }
        }
    }

}
