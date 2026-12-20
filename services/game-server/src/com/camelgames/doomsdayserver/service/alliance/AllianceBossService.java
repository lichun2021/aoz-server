package com.camelgames.doomsdayserver.service.alliance;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.AllianceBossCloseType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.bean.AllianceBossGlobalState;
import com.camelgames.doomsdayserver.bean.AllianceBossNpcInfo;
import com.camelgames.doomsdayserver.bean.AllianceBossState;
import com.camelgames.doomsdayserver.bean.AllianceBuildingInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserAllianceBoss;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.AllianceBossConfManager;
import com.camelgames.doomsdayserver.configs.AllianceBossWaveConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.IntervalConfManager;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBossGlobalState;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUser;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWatcher;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.AllianceBossFinishFinalMailEvent;
import com.camelgames.doomsdayserver.schedule.AllianceBossWarFinishEvent;
import com.camelgames.doomsdayserver.schedule.AllianceBossWaveBossCreateEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.OfflineMsgService;
import com.camelgames.doomsdayserver.service.OpeningSettlementLedger;
import com.camelgames.doomsdayserver.service.TickerNoticeService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.rank.AllianceBossRankingManager;
import com.camelgames.doomsdayserver.world.AllianceMapNode;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.MarchingTroop;
import com.camelgames.doomsdayserver.world.MarchingTroopManager;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceBossNpcManager;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldMapManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class AllianceBossService {
    public static AllianceBossService instance;
    GameStorageManager storageManager;

    public AllianceBossService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createGlobalState(AllianceBossGlobalState globalState) {
        storageManager.create(globalState);
    }

    public void initFinalWaveWeekCount(AllianceBossGlobalState globalState) {
        if (globalState.getFinalWaveWeekCount() >= 0) { //本周是否是新老算法交替的周，如果是的话本周保持老的加成
            globalState.setIncreaseRate(globalState.getFinalWaveWeekCount() * GlobalConf.instance.getAllianceBossIncreasePercentage());
        } else {
            List<AllianceBossGlobalState> states = storageManager.getDbTool().queryList(
                    "select * from " + AllianceBossGlobalState.EntryTableName + " where id < ? order by id desc limit 1", AllianceBossGlobalState.class,
                    new Object[] { globalState.getId() });
            if (states.size() == 0) {
                globalState.setIncreaseRate(0);
            } else {
                AllianceBossGlobalState preState = states.get(0);
                globalState.setIncreaseRate(computeIncreaseRate(preState));
            }
        }
        this.updateGlobalState(globalState);
    }

    public int computeIncreaseRate(AllianceBossGlobalState preState) {
        int finalWaveAllianceCount = (Integer) storageManager.getDbTool().getJdbcTemplate().queryForObject(
                "select count(*) from " + AllianceBossState.EntryTableName + " where pass_all = 1 and global_state_id=" + preState.getId(), Integer.class);
        int oldIncreaseRate = 0; //上一期老的加成值
        if (preState.getIncreaseRate() >= 0) {
            oldIncreaseRate = preState.getIncreaseRate();
        } else if (preState.getFinalWaveWeekCount() > 0) {
            oldIncreaseRate = preState.getFinalWaveWeekCount() * GlobalConf.instance.getAllianceBossIncreasePercentage();
        }
        return oldIncreaseRate + GlobalConf.instance.computeAllianceBossIncreaseRate(finalWaveAllianceCount);
    }

    public void syncDeleteActivityExhibitions() {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, 0);
        }
    }

    public void syncUpdateOrCreateActivityExhibitions(boolean create) {
        ViewAllianceBossGlobalState globalState = AllianceBossWarManager.instance.getViewGlobalState();
        if (globalState == null) {
            return;
        }
        ActivityExhibitionItem item = null;
        if (globalState != null) {
            item = getActivityExhibitionItem(globalState);
        }

        if (item == null) {
            return;
        }

        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {

            try {
                ActivityExhibitionItem newItem = (ActivityExhibitionItem) item.clone();
                if (newItem.weight != null && newItem.weight > ActivityConfManager.ALLIANCE_BOSS_INACTIVE_WEIGHT) {
                    newItem.weight = this.getActiveWeekViewWeight(userId, globalState);
                }
                if (create) {
                    CommonResponse.addCreateView(userId, newItem);
                } else {
                    CommonResponse.addUpdateView(userId, newItem);
                }

            } catch (CloneNotSupportedException e) {
                LoggerService.error("clone not supported!", e);
            }
        }
    }

    public ActivityExhibitionItem getActivityExhibitionItem(long userId) {
        ViewAllianceBossGlobalState viewGlobalState = AllianceBossWarManager.instance.getDisplayGlobalState();
        ActivityExhibitionItem viewItem = getActivityExhibitionItem(viewGlobalState);
        if (viewItem != null && viewItem.weight != null && viewItem.weight > ActivityConfManager.ALLIANCE_BOSS_INACTIVE_WEIGHT) {
            viewItem.weight = this.getActiveWeekViewWeight(userId, viewGlobalState);
        }
        return viewItem;
    }

    /**
     * 获取活跃周的权重
     * @param userId
     * @param viewGlobalState
     * @param currentWeight
     * @return
     */
    private int getActiveWeekViewWeight(long userId, ViewAllianceBossGlobalState viewGlobalState) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        if (user != null && user.hasAlliance()) {
            AllianceBossState state = AllianceBossService.instance.getAllianceBossState(user.getAllianceId(), viewGlobalState.getId());
            if (state == null) {
                return ActivityConfManager.instance.getActivityWeight(ActivityType.allianceBoss.id());
            } else if (state.isValid()) {
                return ActivityConfManager.ALLIANCE_BOSS_INPROGRESS_WEIGHT;
            }
        }
        return ActivityConfManager.ALLIANCE_BOSS_INACTIVE_WEIGHT;
    }

    private ActivityExhibitionItem getActivityExhibitionItem(ViewAllianceBossGlobalState state) {
        ActivityExhibitionItem item = null;
        if (state != null) {
            item = new ActivityExhibitionItem();
            item.background = "";
            item.icon = "";
            item.desc = "";
            item.title = "";
            item.type = ActivityType.allianceBoss.id();
            if (!state.isFinish()) {
                item.startTime = (int) (state.getStartTime() / 1000);
                item.endTime = (int) (state.getEndTime() / 1000);
                item.weight = ActivityConfManager.instance.getActivityWeight(ActivityType.allianceBoss.id());
                return item;
            } else {
                item.startTime = (int) (state.getStartTime() / 1000) + 2 * 7 * Time.DailyTime;
                item.endTime = (int) (state.getEndTime() / 1000) + 2 * 7 * Time.DailyTime;
                item.weight = ActivityConfManager.ALLIANCE_BOSS_INACTIVE_WEIGHT;
            }
        }
        return item;
    }

    public void updateGlobalState(AllianceBossGlobalState globalState) {
        storageManager.update(globalState);

    }

    public List<AllianceBossNpcInfo> getAllianceBossNPC(long allianceId, long globalStateId) {
        List<AllianceBossNpcInfo> list = getAllianceNpcList(allianceId);
        List<AllianceBossNpcInfo> retList = new ArrayList<AllianceBossNpcInfo>();
        for (AllianceBossNpcInfo npc : list) {
            if (npc.getGlobalStateId() == globalStateId) {
                retList.add(npc);
            }
        }
        return retList;
    }

    public void updateAllianceBossNpc(AllianceBossNpcInfo npc) {
        storageManager.update(npc);

    }

    public void updateAllianceBossState(AllianceBossState state) {
        storageManager.update(state);

    }

    public UserAllianceBoss getUserAllianceBoss(long userId, long globalStateId) {
        List<UserAllianceBoss> userBossList = storageManager.query(UserAllianceBoss.class, userId);
        for (UserAllianceBoss boss : userBossList) {
            if (boss.getGlobalStateId() == globalStateId) {
                return boss;
            }
        }
        return null;
    }

    public void killBoss(long allianceId, long id) {
        AllianceBossNpcInfo npc = getAllianceBossNpcByNpcId(allianceId, id);
        if (npc == null) {
            return;
        }
        npc.markKilled();
        storageManager.update(npc);
    }

    private AllianceBossNpcInfo getAllianceBossNpcByNpcId(long allianceId, long id) {
        List<AllianceBossNpcInfo> list = getAllianceNpcList(allianceId);
        for (AllianceBossNpcInfo npc : list) {
            if (npc.getId() == id) {
                return npc;
            }
        }
        return null;
    }

    protected List<AllianceBossNpcInfo> getAllianceNpcList(long allianceId) {
        return storageManager.query(AllianceBossNpcInfo.class, allianceId);
    }

    public AllianceBossState getAllianceBossState(long allianceId, long globalStateId) {
        List<AllianceBossState> list = getAllAllianceBossState(allianceId);
        for (AllianceBossState st : list) {
            if (st.getGlobalStateId() == globalStateId) {
                return st;
            }
        }
        return null;
    }

    private List<AllianceBossState> getAllAllianceBossState(long allianceId) {
        return storageManager.query(AllianceBossState.class, allianceId);
    }

    public void sendOpenMsg(long allianceId) {
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
        for (AllianceMember member : members) {
            OfflineMsgService.instance.recordMessage(member.getUserId(), NoticeType.AllianceBossOpen, 0);
        }
    }

    public void createAllianceState(AllianceBossState state) {
        storageManager.create(state);

    }

    public boolean nodeAllianceBossCanFight(MapNode mapNode) {
        if (mapNode.getType() == GlobalType.mapAllianceFlag) {
            return allianceBossCanFight(((AllianceMapNode) mapNode).getAllianceId());
        } else {
            return false;
        }
    }

    public boolean nodeAllianceBossCanFight(MapNode mapNode, long userId) {
        if (mapNode.getType() == GlobalType.mapAllianceFlag) {
            AllianceMapNode allianceNode = (AllianceMapNode) mapNode;
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
            if (worldUser != null && allianceNode.getAllianceId() == worldUser.getAllianceId()) {
                return allianceBossCanFight(allianceNode.getAllianceId());
            }
        }
        return false;
    }

    public boolean nodeAllianceBossCanView(MapNode mapNode) {
        if (mapNode.getType() == GlobalType.mapAllianceFlag) {
            return allianceBossCanView(((AllianceMapNode) mapNode).getAllianceId());
        } else {
            return false;
        }
    }

    // 可以攻击联盟boss,此时联盟boss是有效的
    public boolean allianceBossCanFight(long allianceId) {
        long globalStateId = AllianceBossWarManager.instance.getCurrentStateId();
        if (globalStateId <= 0) {
            return false;
        }
        AllianceBossState state = getAllianceBossState(allianceId, globalStateId);
        return state != null && state.isValid();
    }

    // boss可以被看到,1:可以攻击, 2:等待最终关闭
    public boolean allianceBossCanView(long allianceId) {
        long globalStateId = AllianceBossWarManager.instance.getCurrentStateId();
        if (globalStateId <= 0) {
            return false;
        }
        AllianceBossState state = getAllianceBossState(allianceId, globalStateId);
        return state != null && !state.isClosed();
    }

    public long getAllianceBossTroopId(MapNode node) {
        if (node.getType() == GlobalType.mapAllianceFlag) {
            AllianceMapNode allianceNode = (AllianceMapNode) node;
            long allianceId = allianceNode.getAllianceId();
            if (allianceBossCanView(allianceId)) {
                return allianceNode.getAllianceBossTroopId();
            } else {
                return -1;
            }
        } else {
            return -1;
        }
    }

    public AllianceBossNpcInfo getAllianceBossNpcById(long allianceId, long allianceBossId) {
        List<AllianceBossNpcInfo> npcList = getAllAllianceNpcList(allianceId);
        for (AllianceBossNpcInfo npc : npcList) {
            if (npc.getId() == allianceBossId) {
                return npc;
            }
        }
        return null;
    }

    private List<AllianceBossNpcInfo> getAllAllianceNpcList(long allianceId) {
        return storageManager.query(AllianceBossNpcInfo.class, allianceId);
    }

    public AllianceBossState getCurrentAllianceBossState(long allianceId) {
        long globalStateId = AllianceBossWarManager.instance.getCurrentStateId();
        return getAllianceBossState(allianceId, globalStateId);
    }

    public UserAllianceBoss getCurrentUserAllianceBoss(long userId) {
        long globalStateId = AllianceBossWarManager.instance.getCurrentStateId();
        if (globalStateId < 0) {
            return null;
        }

        List<UserAllianceBoss> bossList = storageManager.query(UserAllianceBoss.class, userId);
        UserAllianceBoss ret = null;
        for (UserAllianceBoss boss : bossList) {
            if (boss.getGlobalStateId() == globalStateId) {
                ret = boss;
            }
        }
        return ret;
    }

    public UserAllianceBoss createUserAllianceBoss(long userId, AllianceBossState bossState) {
        UserAllianceBoss userBoss = new UserAllianceBoss();
        userBoss.setFightCount(0);
        userBoss.setGlobalStateId(bossState.getGlobalStateId());
        userBoss.setAllianceId(bossState.getAllianceId());
        userBoss.setScore(0);
        userBoss.setUserId(userId);
        storageManager.create(userBoss);
        return userBoss;
    }

    public void updateUserAllianceBoss(UserAllianceBoss userAllianceBoss) {
        storageManager.update(userAllianceBoss);

    }

    // 按照没有怪物,血量,距离 的优先级找到指定数量的联盟旗帜
    public List<MapNode> getCandidateFlagNode(long allianceId, int size, final long bossQuarterNodeId) {
        List<AllianceBuildingInfo> nodeList = AllianceBuildingService.instance.getAllianceBuildings(allianceId, GlobalType.mapAllianceFlag);
        final long mainCityId = AllianceBuildingService.instance.getAllianceBuilding(allianceId, GlobalType.mapAllianceCity).getNodeId();

        Collections.sort(nodeList, new Comparator<AllianceBuildingInfo>() {
            @Override
            public int compare(AllianceBuildingInfo o1, AllianceBuildingInfo o2) {
                int hp1 = o1.getHp();
                int hp2 = o2.getHp();
                int diff = hp1 - hp2;

                if (diff == 0) {
                    double dis1 = MapNode.distance(mainCityId, o1.getNodeId());
                    double dis2 = MapNode.distance(mainCityId, o2.getNodeId());
                    double doubleDiff = dis1 - dis2;
                    diff = doubleDiff > 0 ? 1 : doubleDiff < 0 ? -1 : 0;
                }
                if (diff == 0) {
                    long longDiff = o1.getId() - o2.getId();
                    diff = longDiff > 0 ? 1 : longDiff < 0 ? -1 : 0;
                }
                return diff;
            }
        });

        List<AllianceMapNode> allianceFlagList = new ArrayList<AllianceMapNode>();
        for (AllianceBuildingInfo building : nodeList) {
            MapNode node = MapNodeManager.getInstance().getMapNodeRead(building.getNodeId());
            if (node.getType() != GlobalType.mapAllianceFlag) {
                continue;
            }

            AllianceMapNode allianceNode = (AllianceMapNode) node;
            if (allianceNode.hasAllianceBossInMarching()) {
                continue;
            }
            allianceFlagList.add(allianceNode);
        }

        List<MapNode> retList = new ArrayList<MapNode>();
        LoggerService.trace("getCandidateFlagNode-total size:" + nodeList.size());
        for (AllianceMapNode node : allianceFlagList) {
            if (node.hasAllianceBossInMarching()) {
                continue;
            }
            retList.add(node);
        }
        if (retList.size() > size) {
            return retList.subList(0, size);
        } else {
            return retList;
        }

    }

    public AllianceBossNpcInfo createAllianceBossInfo(int gid, int level, AllianceBossState state, long id, long bossQuarterNodeId, boolean isFight, int wave) {
        AllianceBossNpcInfo npcInfo = new AllianceBossNpcInfo();
        long now = System.currentTimeMillis();
        npcInfo.setAllianceId(state.getAllianceId());
        npcInfo.setCreateTime(now);
        npcInfo.setGid(gid);
        npcInfo.setGlobalStateId(state.getGlobalStateId());
        npcInfo.setInitTime(now);
        npcInfo.setLevel(level);
        npcInfo.setNodeId(bossQuarterNodeId);
        npcInfo.setWave(wave);
        Map<Integer, Double> soldierMap = new HashMap<Integer, Double>();
        soldierMap.put(gid, 1.0);
        npcInfo.setSoldiders(soldierMap);
        if (isFight) {
            npcInfo.markFight();
        }
        storageManager.create(npcInfo);
        return npcInfo;
    }

    public List<AllianceBossNpcInfo> getAllAllianceBoss(AllianceBossState state) {
        List<AllianceBossNpcInfo> list = storageManager.query(AllianceBossNpcInfo.class, state.getAllianceId());
        List<AllianceBossNpcInfo> retList = new ArrayList<AllianceBossNpcInfo>();
        for (AllianceBossNpcInfo info : list) {
            if (info.getGlobalStateId() == state.getGlobalStateId()) {
                retList.add(info);
            }
        }
        return retList;
    }

    // 当有怪物被消灭,会触发此方法
    // 如果有未出笼的怪物,放出去
    public void tryToStartWaveBossMarch(final long allianceId, MapNode node) {
        final long nodeId = node.getId();
        ScheduleEvent startWaveBossMarchEvent = new ScheduleEvent() {
            @Override
            public void exec() {
                AllianceBossState currentState = getCurrentAllianceBossState(allianceId);
                if (currentState != null && currentState.isValid()) {
                    LoggerService.debug("startWaveBossMarchEvent alliance:{}", allianceId);
                    MapNodeManager.getInstance().lockNode(currentState.getBossQuarterNodeId());
                    AllianceBossState checkState = storageManager.getMysqlStorageProvider().getDbTool().get(AllianceBossState.class, currentState.getId());
                    if (!checkState.isValid()) {
                        LoggerService.debug("tryToStartWaveBossMarch error alliance:{},state:{} is sync modify", allianceId, currentState.getGlobalStateId());
                        return;
                    }

                    List<AllianceBossNpcInfo> npcList = getAllAllianceBoss(currentState);
                    boolean allBossDead = true;
                    for (AllianceBossNpcInfo npc : npcList) {
                        if (npc.isInCage()) {
                            LoggerService.debug("start wave boss npc incage npcId:{}, gid:{},allianceId:{},nodeId:{}", npc.getId(), npc.getGid(), allianceId, nodeId);
                            TroopService.instance.startAllianceBossMarch(npc.getGid(), npc.getLevel(), nodeId, currentState.getBossQuarterNodeId(), npc);
                            allBossDead = false;
                            break;
                        }

                        if (npc.isLive()) {
                            LoggerService.debug("start wave boss npc live npcId:{}, gid:{},allianceId:{},nodeId:{}", npc.getId(), npc.getGid(), allianceId, nodeId);
                            allBossDead = false;
                        }
                    }

                    // 联盟boss全部被消灭:没有活的boss,并且最后一波已经放出了
                    if (allBossDead == true && AllianceBossConfManager.instance.isBeyondMaxWave(currentState.getWave())) {
                        // 完成结算
                        ScheduleEventManager.instance.submit(new AllianceBossWarFinishEvent(100, allianceId, currentState.getGlobalStateId()));
                    }

                }
            }
        };
        ScheduleEventManager.instance.submit(startWaveBossMarchEvent);
    }

    public AllianceBossState closeAllianceBossByAllianceId(long allianceId, long globalStateId) {
        AllianceBossState state = getAllianceBossState(allianceId, globalStateId);
        closeAllianceBossStateWithReson(state, false);
        return state;
    }

    public AllianceBossState closeAllianceBossBecauseofMainCityDestory(long allianceId) {
        long stateId = AllianceBossWarManager.instance.getCurrentStateId();
        AllianceBossState state = getAllianceBossState(allianceId, stateId);
        closeAllianceBossStateWithReson(state, true);
        return state;
    }

    // 关闭一场联盟boss战
    private void closeAllianceBossStateWithReson(AllianceBossState st, boolean isMainCityDestroy) {
        if (st == null || st.isClosed()) {
            return;
        }

        LoggerService.debug("closeAllianceBossState allianceId:{},globalStateId:{},allianceStateId:{}", st.getAllianceId(), st.getGlobalStateId(), st.getId());
        boolean canClose = true;
        // 找到所有的联盟旗帜,如果联盟旗帜有正在进行的battle不做处理
        long allianceId = st.getAllianceId();
        List<AllianceBuildingInfo> flagBuildingList = AllianceBuildingService.instance.getAllianceBuildings(allianceId, GlobalType.mapAllianceFlag);
        List<Long> nodeIdList = new ArrayList<Long>();
        for (AllianceBuildingInfo n : flagBuildingList) {
            nodeIdList.add(n.getNodeId());
        }

        List<Long> lockList = Lists.newArrayList(nodeIdList);
        lockList.add(st.getBossQuarterNodeId());
        MapNodeManager.getInstance().lockNodes(lockList.toArray(new Long[0]));
        // 重新从数据库获取一次state 可能在其他线程中已经修改了这个state的数据
        AllianceBossState checkState = storageManager.getMysqlStorageProvider().getDbTool().get(AllianceBossState.class, st.getId());
        if (checkState.isClosed()) {
            LoggerService.debug("alliance boss state is already close state:{},globalStateId:{}", st.getId(), st.getGlobalStateId());
            return;
        }

        List<AllianceMapNode> list = new ArrayList<AllianceMapNode>();
        for (Long nodeId : nodeIdList) {
            MapNode node = MapNodeManager.getInstance().getMapNodeRead(nodeId);
            if (node.isInBattle()) 
            {
                LoggerService.debug("allianceBossState close error node:{},alliance:{} in battle", nodeId, allianceId);
                canClose = false;
                break;
            }
            if (!node.isAllianceNode()) {
                LoggerService.debug("closeAllianceBossStateWithReson node:{},allianceId:{} is not allianceMapNode", nodeId, st.getAllianceId());
                continue;
            }
            list.add((AllianceMapNode) node);
        }

        if (!canClose) {
            // 将boss战更改为中间无效状态,不准用户攻击boss
            st.markCannotFight();
            AllianceBossService.instance.updateAllianceBossState(st);
            AllianceBossService.instance.refreshActivity(st.getAllianceId());
            return;
        }

        // 首先设置关闭
        st.markComplete();
        List<AllianceBuildingInfo> allianceFlagList = AllianceBuildingService.instance.getAllianceBuildings(st.getAllianceId(), GlobalType.mapAllianceFlag);

        boolean allKilled = true;
        // 关闭联盟boss军队
        for (AllianceMapNode node : list) {
            if (node.hasAllianceBossInMarching()) {
                long bossTroopId = node.getAllianceBossTroopId();
                TroopInfo troopInfo = TroopService.instance.getTroopInfo(UserInfo.NPC_USER, bossTroopId);
                TroopService.instance.safeRemoveAllianceBossTroop(troopInfo);
                allKilled = false;
            }
        }

        for (AllianceBuildingInfo building : allianceFlagList) {
            building.setGlobalStateId(0);
            AllianceBuildingService.instance.update(building);
            AllianceBuildingService.instance.outfireThenRecoverToMaxByBuildingId(building.getAllianceId(), building.getId());
        }

        // 找到所有潜在的troop全部删除
        List<AllianceBossNpcInfo> allNpcList = AllianceBossService.instance.getAllianceBossNPC(st.getAllianceId(), st.getGlobalStateId());
        List<Long> npcIdList = new ArrayList<Long>();
        for (AllianceBossNpcInfo npc : allNpcList) {
            npcIdList.add(npc.getId());
            if (!npc.isKilled()) {
                allKilled = false;
            }
        }

        List<TroopInfo> allNpcTroops = TroopService.instance.getAllianceBossTroopByBossIds(npcIdList);
        for (TroopInfo troop : allNpcTroops) {
            TroopInfo tr = TroopService.instance.getTroopInfo(UserInfo.NPC_USER, troop.getId());
            if (tr != null) {
                allKilled = false;
                TroopService.instance.safeRemoveAllianceBossTroop(tr);
            }
        }

        // 删除所有的allianceNpcInfo
        for (AllianceBossNpcInfo npc : allNpcList) {
            deleteAllianceNpcInfo(npc);
        }

        boolean isPassAll = allKilled && AllianceBossConfManager.instance.isMaxWave(st.getCurrentWave());
        st.setPassAll(isPassAll);
        updateAllianceBossState(st);

        List<AllianceMember> memberList = AllianceService.instance.getAllianceMembers(allianceId);
        for (AllianceMember mem : memberList) {
            UserAllianceBoss userBoss = getUserAllianceBoss(mem.getUserId(), st.getGlobalStateId());
            if (userBoss != null && userBoss.getAllianceId() == allianceId) {
                LoggerService.debug("closeAllianceBossState send userScoreReward userId:{},allianceId{},score:{}", mem.getUserId(), mem.getAllianceId(), userBoss.getScore());
                if (OpeningSettlementLedger.claimDelivery(OpeningSettlementLedger.ACT_ALLIANCE_BOSS, st.getGlobalStateId(), mem.getUserId(), "boss_user_score", 0)) {
                    if (isMainCityDestroy) {
                        Mails.sendAllianceBossUserScoreReward(userBoss, st, AllianceBossCloseType.main_city_destroy);
                    } else {
                        if (isPassAll) {
                            Mails.sendAllianceBossUserScoreReward(userBoss, st, AllianceBossCloseType.pass_all);
                        } else {
                            Mails.sendAllianceBossUserScoreReward(userBoss, st, AllianceBossCloseType.failed_close);
                        }
                    }
                }
            } else {
                if (userBoss != null) {
                    LoggerService.debug("closeAllianceBossState send userScoreReward error userId:{},allianceId{},score:{},joinAlliance:{}, user has other alliance", mem.getUserId(), mem
                            .getAllianceId(), userBoss.getScore(), userBoss.getAllianceId());
                }
            }
        }

        AllianceBossService.instance.syncMemberAllianceBossWave(st);

        // 删除联盟涉及的所有event
        // createEvent
        ScheduleEventManager.instance.cancelFuture(AllianceBossWaveBossCreateEvent.getEventId(allianceId));
        AllianceBossService.instance.refreshActivity(st.getAllianceId());

        if (isPassAll) {
            TickerNoticeService.instance.addAllianceBossFinalWaveNotice(allianceId);
        }
    }

    @Deprecated //因为需求原因，这个功能被弃用
    private void finishFinalWave(long globalStateId, long allianceId) {
        AllianceBossGlobalState state = this.getAllianceBossGlobalStateById(globalStateId);
        if (state.getFinalWaveAlliance() == 0) {
            state.setFinalWaveAlliance(allianceId);
            state.setFinalWaveTime(Time.nowLong());
            this.updateGlobalState(state);
            TickerNoticeService.instance.addAllianceBossFinalWaveNotice(allianceId);
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
            if (alliance != null) {
                ScheduleEventManager.instance.submit(new AllianceBossFinishFinalMailEvent(null, alliance.getName(), alliance.getShortName()));
            } else {
                LoggerService.error("can not find worldalliance info!alliance=" + allianceId, new RuntimeException());
            }
        }
    }

    public void refreshActivity(long allianceId) {
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
        if (members.size() > 0) {
            long firstUserId = members.get(0).getUserId();
            ActivityExhibitionItem item = this.getActivityExhibitionItem(firstUserId);
            for (AllianceMember member : members) {
                if (WorldUserManager.getInstance().isOnline(member.getUserId())) {
                    CommonResponse.addUpdateView(member.getUserId(), item);
                }
            }
        }
    }

    public void syncUserAllianceBossData(long allianceId, long userId) {
        AllianceBossState st = getCurrentAllianceBossState(allianceId);
        if (st != null && !st.isClosed()) {
            CommonResponse.getUpdate(userId).allianceBossWave = st.getWave();
        }
    }

    public void syncMemberAllianceBossWave(AllianceBossState state) {
        long allianceId = state.getAllianceId();
        List<AllianceMember> memberList = AllianceService.instance.getAllianceMembers(allianceId);
        for (AllianceMember mem : memberList) {
            WorldUser wUser = WorldUserManager.getInstance().getUserRead(mem.getUserId());
            if (wUser == null || !wUser.isOnline()) {
                continue;
            }
            if (allianceBossCanView(allianceId)) {
                CommonResponse.getUpdate(wUser.getId()).allianceBossWave = state.getCurrentWave();
            } else {
                CommonResponse.getUpdate(wUser.getId()).allianceBossWave = -1;
            }
        }
    }

    private void deleteAllianceNpcInfo(AllianceBossNpcInfo npc) {
        storageManager.delete(npc);
        WorldAllianceBossNpcManager.getInstance().deleteBossNpc(npc.getId());

    }

    public AllianceBossNpcInfo getAllianceBossNpc(long allianceBossId) {
        return storageManager.get(AllianceBossNpcInfo.class, allianceBossId);
    }

    public void updateAllianceBossQuarter(AllianceBossState state) {
        long oldBossQuarterNodeId = state.getBossQuarterNodeId();
        long newBossQuarterNodeId = WorldMapManager.instance.findNerestNpc4(state.getAllianceId());
        LoggerService.debug("alliance:{},oldNodeId:{},newNodeId:{}", state.getId(), oldBossQuarterNodeId, newBossQuarterNodeId);

        state.setBossNodeId(newBossQuarterNodeId);
        AllianceBossService.instance.updateAllianceBossState(state);
    }

    public void testDeleteAllianceState(AllianceBossState allianceState) {
        storageManager.delete(allianceState);

    }

    // TODO 这里有bug,出现state过期但是troop创建成功,因为state没有锁定操作
    public AllianceBossState createWaveBoss(long allianceId) {
        AllianceBossState state = getCurrentAllianceBossState(allianceId);
        long now = Time.nowLong();
        // 如果波数已经到达最大则不再创建
        if (AllianceBossConfManager.instance.isBeyondMaxWave(state.getWave())) {
            return state;
        }

        if (!state.isValid()) {
            return state;
        }

        if (state.getNextWaveTime() <= now && !state.isClosed()) {
            MapNodeManager.getInstance().lockNode(state.getBossQuarterNodeId());
            AllianceBossState checkState = storageManager.getMysqlStorageProvider().getDbTool().get(AllianceBossState.class, state.getId());
            if (!checkState.isValid()) {
                LoggerService.debug("concurrent error alliance:{},state:{} is sync modify", allianceId, state.getGlobalStateId());
                return state;
            }

            List<WarriorConf> newNpcList = AllianceBossConfManager.instance.getNextWaveBossList(state.getWave());
            // 找到合法的旗帜,放出boss
            List<MapNode> flagNodes = AllianceBossService.instance.getCandidateFlagNode(state.getAllianceId(), newNpcList.size(), state.getBossQuarterNodeId());

            LoggerService.debug("AllianceBossWarManager-check size:" + flagNodes.size() + ",allianceId:" + state.getAllianceId() + ",npcSize:" + newNpcList.size());
            long bossQuarterNodeId = state.getBossQuarterNodeId();
            MapNode npcNode = MapNodeManager.getInstance().getMapNodeRead(bossQuarterNodeId);
            if (npcNode == null || !npcNode.isNpc4()) {
                AllianceBossService.instance.updateAllianceBossQuarter(state);
                bossQuarterNodeId = state.getBossQuarterNodeId();
            }

            AllianceBossWaveConf waveConf = AllianceBossConfManager.instance.getConfByWave(state.getWave());
            for (int index = 0; index < flagNodes.size(); index++) {
                WarriorConf conf = newNpcList.get(index);
                MapNode flagNade = flagNodes.get(index);
                // 应该先锁定后操作
                AllianceBossNpcInfo npcInfo = AllianceBossService.instance.createAllianceBossInfo(conf.getGid(), waveConf.getLevel(), state, flagNade.getId(), state.getBossQuarterNodeId(), true,
                        state.getWave());
                TroopService.instance.startAllianceBossMarch(conf.getGid(), waveConf.getLevel(), flagNade.getId(), state.getBossQuarterNodeId(), npcInfo);
            }

            for (int index = flagNodes.size(); index < newNpcList.size(); index++) {
                WarriorConf conf = newNpcList.get(index);
                AllianceBossService.instance.createAllianceBossInfo(conf.getGid(), waveConf.getLevel(), state, -1, state.getBossQuarterNodeId(), false, state.getWave());
            }
            state.setWave(state.getWave() + 1);
            long nextWaveTime = AllianceBossConfManager.instance.getNextWaveGenerateTime(now, state.getWave());
            if (AllianceBossConfManager.instance.isBeyondMaxWave(state.getWave())) {
                nextWaveTime = 0;
            }
            state.setNextBossGenerateTime(now + nextWaveTime);
            AllianceBossService.instance.updateAllianceBossState(state);
        }
        return state;

    }

    public ViewWatcher createAllianceBossViewWatcher(int towerLevel, TroopInfo troopInfo) {
        AllianceBossNpcInfo npcInfo = AllianceBossService.instance.getAllianceBossNpc(troopInfo.getAllianceBossId());
        ViewWatcher troopMessage = new ViewWatcher();
        troopMessage.id = troopInfo.getId();
        troopMessage.fromUser = createAllianceBossSimpleView(npcInfo);
        if (towerLevel < 9) {
            troopMessage.fromUser.cityLevel = null;
        }

        troopMessage.marchType = troopInfo.getMarchType().id();
        troopMessage.troopStatus = troopInfo.getStatus().id();

        if (towerLevel >= 5) {
            troopMessage.timeleft = troopInfo.getTimeLeft() / 1000;
            troopMessage.totalTime = troopInfo.getTotalTime() / 1000;
        }

        if (towerLevel >= 6) {
            MapNode fromNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getFromNodeId());
            troopMessage.fromX = fromNode.x();
            troopMessage.fromY = fromNode.y();
        }

        MapNode toNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());
        troopMessage.toNodeType = toNode.getTypeId();
        troopMessage.toX = toNode.x();
        troopMessage.toY = toNode.y();

        int soliderCount = 0;
        for (int num : troopInfo.getSoldiers().values()) {
            soliderCount += num;
        }
        if (towerLevel >= 14) {
            troopMessage.soliderCount = soliderCount;
            troopMessage.soldiers = GameUtility.convertMapToIntList(troopInfo.getSoldiers());
        } else if (towerLevel >= 11) {
            troopMessage.solidersInterval = IntervalConfManager.convertToTroopInterval(troopInfo.getSoldiers());
            troopMessage.soliderCountInterval = IntervalConfManager.toTroopInterval(soliderCount);
        } else if (towerLevel >= 7) {
            troopMessage.soliderCountInterval = IntervalConfManager.toTroopInterval(soliderCount);
        }

        if (towerLevel >= 24) { // 学院科技
        }

        if (towerLevel >= 28) { // 角色科技
        }
        return troopMessage;
    }

    private ViewUserSimple createAllianceBossSimpleView(AllianceBossNpcInfo npcInfo) {
        ViewUserSimple message = new ViewUserSimple();

        message.id = UserInfo.NPC_USER;
        message.customIcon = (long) npcInfo.getGid();
        message.level = npcInfo.getLevel();
        message.name = npcInfo.getGid() + "";
        message.cityLevel = npcInfo.getLevel();
        message.allianceId = 0L;
        message.serverId = ConstantConfig.server_id;
        return message;
    }

    private void deleteAllianceBossState(AllianceBossState state) {
        storageManager.delete(state);
    }

    // 解散联盟,删除所有排行数据
    public void dismissAlliance(long allianceId) {
        AllianceBossRankingManager allianceBossRankingManager = RankingManager.instance.getAllianceBossRankingManager();
        List<Long> allAllianceGlobalState = allianceBossRankingManager.getAllianceBossStateIds();
        int count = 0;
        for (int index = allAllianceGlobalState.size() - 1; index >= 0; index--) {
            AllianceBossState allianceBossState = getAllianceBossState(allianceId, allAllianceGlobalState.get(index));
            if (allianceBossState != null) {
                deleteAllianceBossState(allianceBossState);
                allianceBossRankingManager.removeAllianceRank(allianceId, allAllianceGlobalState.get(index));
            }
            count++;
            if (count >= 10) {
                break;
            }
        }
        // 如果联盟在boss战中
    }

    public AllianceBossGlobalState getAllianceBossGlobalStateById(long globalId) {
        return storageManager.get(AllianceBossGlobalState.class, globalId);
    }

    public void leaveAlliance(UserInfo userInfo, long oldAllianceId) {
        long globalStateId = AllianceBossWarManager.instance.getCurrentStateId();
        UserAllianceBoss userAllianceBoss = getUserAllianceBoss(userInfo.getId(), globalStateId);
        if (userAllianceBoss != null && userAllianceBoss.getAllianceId() == 0) {
            userAllianceBoss.setAllianceId(oldAllianceId);
            updateUserAllianceBoss(userAllianceBoss);
        }
        // delete掉联盟bosswave
        CommonResponse.getUpdate(userInfo.getId()).allianceBossWave = -1;
    }

    public void syncAllianceBossView(ViewUser viewMessage, UserInfo user) {
        if (user.hasAlliance()) {
            if (AllianceBossService.instance.allianceBossCanView(user.getAllianceId())) {
                AllianceBossState state = AllianceBossService.instance.getCurrentAllianceBossState(user.getAllianceId());
                viewMessage.allianceBossWave = state.getCurrentWave();
                UserAllianceBoss userBoss = AllianceBossService.instance.getUserAllianceBoss(user.getId(), state.getGlobalStateId());
                if (userBoss != null && userBoss.getAllianceId() != 0) {
                    viewMessage.allianceBossFightBefore = userBoss.getAllianceId() != user.getAllianceId();
                }
            } else {
                viewMessage.allianceBossWave = -1;
            }
        }
    }

    public void checkAllianceBossMatch(UserInfo user, MapNode targetNode) {
        if (targetNode.isAllianceFlagInBossWar()) {
            Assertion.isTrue(AllianceBossService.instance.allianceBossCanFight(user.getAllianceId()), RPCErrorType.ErrorAllianceBossExpired, "targetNodeId:" + targetNode.getId() + ",type:"
                    + targetNode.getType() + ",allianceId:" + user.getAllianceId());
            UserAllianceBoss userBoss = getCurrentUserAllianceBoss(user.getId());
            Assertion.isTrue(userBoss == null || userBoss.getAllianceId() == user.getAllianceId(), RPCErrorType.ErrorAllianceBossAnotherAlliance, "userId:%d,allianceId:%d,ubAllianceId:%s", user
                    .getId(), user.getAllianceId(), userBoss == null ? "null" : userBoss.getAllianceId() + "");
        }
    }

    public boolean canFightCurrentBoss(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user.hasAlliance()) {
            UserAllianceBoss userBoss = getCurrentUserAllianceBoss(user.getId());
            return userBoss == null || userBoss.getAllianceId() == user.getAllianceId();
        } else {
            return false;
        }
    }

    public void testDeleteUserAllianceBoss(UserAllianceBoss userBoss) {
        storageManager.delete(userBoss);

    }

    public Set<Long> getAllianceBossQuarterSet(long allianceId) {
        Set<Long> allianceBossQuarterSet = new HashSet<Long>();
        long globalStateId = AllianceBossWarManager.instance.getCurrentStateId();
        if (globalStateId <= 0) {
            return new HashSet<Long>();
        }
        List<AllianceBossState> allState = storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + AllianceBossState.EntryTableName + " where global_state_id = ?",
                AllianceBossState.class, new Object[] { globalStateId });

        for (AllianceBossState st : allState) {
            if (st.getAllianceId() != allianceId) {
                allianceBossQuarterSet.add(st.getBossQuarterNodeId());
            }
        }
        return allianceBossQuarterSet;

    }

    public boolean isOccupiedByBoss(AllianceMapNode allianceMapNode) {
        if (allianceMapNode.isAllianceFlagAndBossOpen()) {
            long troopId = allianceMapNode.getAllianceBossTroopId();
            if (troopId > 0) {
                MarchingTroop troop = MarchingTroopManager.getInstance().getTroopRead(troopId);
                return troop != null && troop.isAllianceBossStay();
            } else {
                return false;
            }
        } else {
            return false;
        }

    }

    public void submitMainCityDestroyEvent(long allianceId) {
        long currentStateId = AllianceBossWarManager.instance.getCurrentStateId();
        ScheduleEventManager.instance.submit(new AllianceBossWarFinishEvent(100, allianceId, currentStateId, true));
    }

    public List<Integer> createNpcTechData(long globalId, int wave) {
        List<Integer> techData = Lists.newArrayList();
        if (GlobalConf.instance.getAllianceBossIncreaseWave() == -1 || wave < GlobalConf.instance.getAllianceBossIncreaseWave()) {
            return techData;
        }
        AllianceBossGlobalState state = this.getAllianceBossGlobalStateById(globalId);
        if (state != null) {
            int addValue = state.getIncreaseRate();
            if (addValue > 0) {
                techData.add(TechEffectType.battleAtt.id());
                techData.add(addValue);
            }
        }
        return techData;
    }

}
