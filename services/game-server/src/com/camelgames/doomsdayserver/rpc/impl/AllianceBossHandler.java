package com.camelgames.doomsdayserver.rpc.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.AllianceBossStateType;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceBossNpcInfo;
import com.camelgames.doomsdayserver.bean.AllianceBossState;
import com.camelgames.doomsdayserver.bean.AllianceBuildingInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.UserAllianceBoss;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.chat.AllianceChat;
import com.camelgames.doomsdayserver.configs.AllianceBossConfManager;
import com.camelgames.doomsdayserver.configs.AllianceBossHurtConf;
import com.camelgames.doomsdayserver.configs.AllianceBossRankRewardConf;
import com.camelgames.doomsdayserver.configs.AllianceBossUserRankRewardConf;
import com.camelgames.doomsdayserver.configs.AllianceBossWaveConf;
import com.camelgames.doomsdayserver.configs.AllianceBuildingConf;
import com.camelgames.doomsdayserver.configs.AllianceBuildingConfManager;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceBossOpen;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceBossRefresh;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceBossStartNext;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetAllianceBossRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetAllianceBossRankConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBossFlag;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBossGlobalState;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBossState;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.AllianceBossWaveBossCreateEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.ChatService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBossService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBossWarManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.world.AllianceMapNode;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.MarchingTroop;
import com.camelgames.doomsdayserver.world.MarchingTroopManager;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.doomsdayserver.world.TerritoryManager;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceLockManager;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

@RPCAnnotation
public class AllianceBossHandler {

    @RPCMethodAnnotation
    public RPCAllianceBossOpen.Response allianceBossOpen(RequestContext context, RPCAllianceBossOpen.Request request) {
        Assertion.isFalse(GlobalConf.instance.getAllianceBossCloseDays().contains(GameUtility.getCNDayOfWeek()), RPCErrorType.ErrorAllianceBossNotAllow,
                "not allianceboss day!");

        long now = Time.nowLong();
        UserInfo user = context.getUser();
        Assertion.isTrue(AllianceService.instance.isAllianceLeader(user.getId()), RPCErrorType.ErrorDataError, "user %d rank level not enough", user.getId());
        // 找到最近的缘故遗迹
        long allianceId = user.getAllianceId();
        WorldAllianceLockManager.getInstance().lockAlliance(allianceId);

        long currentStateId = AllianceBossWarManager.instance.getCurrentStateId();
        Assertion.isTrue(currentStateId > 0, RPCErrorType.ErrorDataError, "allianceBossGlobalState:{}", currentStateId);
        ViewAllianceBossGlobalState globalState = AllianceBossWarManager.instance.getViewGlobalState();
        Assertion.notNull(globalState, RPCErrorType.ErrorDataError, "globalState is null allianceId:%s", allianceId);

        Assertion.isTrue(globalState.isOpenValidTime(), RPCErrorType.ErrorDataError, "time:%d is invalid,startTime:%d,endTime:%d", now, globalState.getStartTime(), globalState.getEndTime());

        AllianceBossState state = AllianceBossService.instance.getAllianceBossState(allianceId, currentStateId);
        Assertion.isNull(state, RPCErrorType.ErrorAllianceBoss, "allianceBossState:%d is not null", currentStateId);

        List<AllianceBuildingInfo> flagList = AllianceBuildingService.instance.getAllianceBuildings(allianceId, GlobalType.mapAllianceFlag);
        long[] allianceTs = TerritoryManager.instance.getAllianceTerritories(allianceId, true);
        Assertion.isTrue(allianceTs.length >= GlobalConf.instance.getAllianceBossTerritoryLimit(), RPCErrorType.ErrorAllianceBossFlagTooLittile,
                "allianceFlag count too little allianceId:%d,flagCount:%d", allianceId, flagList.size());

        state = new AllianceBossState();
        state.setAllianceId(allianceId);
        state.setGlobalStateId(currentStateId);
        state.setScore(0);
        state.setSendReward(false);
        state.setWave(0);
        state.setState(AllianceBossStateType.open.id());
        state.setStartTime(now);
        state.setNextBossGenerateTime(now);
        AllianceBossService.instance.createAllianceState(state);
        long delay = state.getNextWaveTime() - now;
        ScheduleEventManager.instance.submit(new AllianceBossWaveBossCreateEvent(delay, allianceId));

        AllianceBossService.instance.updateAllianceBossQuarter(state);

        // 设置联盟旗子状态
        List<Long> allianceFlagList = new ArrayList<Long>();
        // 所有地图的旗子的战斗状态需要重置
        for (AllianceBuildingInfo b : flagList) {
            b.setGlobalStateId(state.getGlobalStateId());
            AllianceBuildingService.instance.update(b);
            AllianceBuildingService.instance.outfireThenRecoverToMaxByBuildingId(b.getAllianceId(), b.getId());
            allianceFlagList.add(b.getNodeId());
        }

        MapNodeManager.getInstance().lockNodes(allianceFlagList.toArray(new Long[0]));
        for (Long flagNodeId : allianceFlagList) {
            MapNode currentNode = MapNodeManager.getInstance().getMapNodeRead(flagNodeId);
            Assertion.isFalse(currentNode.isInBattle(), RPCErrorType.ErrorAllianceBossFlagInBattle, "nodeId:" + flagNodeId + ",allianceId:" + allianceId);
            Map<Long, Long> defendTroops = currentNode.getDefendTroops();
            for (Long key : defendTroops.keySet()) {
                if (!BattleService.instance.isEnemy(defendTroops.get(key), currentNode)) {
                    // 如果队列是防守方,并且用户已经打过联盟boss 则撤军
                    long friendUserId = defendTroops.get(key);
                    UserAllianceBoss userBoss = AllianceBossService.instance.getCurrentUserAllianceBoss(friendUserId);
                    if (userBoss != null) {
                        TroopService.instance.recallMarch(friendUserId, key);
                    }
                }
            }
        }

        // 通知邮件
        Mails.sendAllianceBossOpen(allianceId, user.getName());
        // 离线通知
        AllianceBossService.instance.sendOpenMsg(allianceId);
        AllianceBossService.instance.syncMemberAllianceBossWave(state);
        AllianceBossService.instance.refreshActivity(allianceId);
        return new RPCAllianceBossOpen.Response();
    }

    @RPCMethodAnnotation
    public RPCAllianceBossRefresh.Response allianceBossRefresh(RequestContext context, RPCAllianceBossRefresh.Request request) {
        UserInfo user = context.getUser();
        ViewAllianceBossState viewState = new ViewAllianceBossState();
        long globalStateId = AllianceBossWarManager.instance.getCurrentStateId();
        AllianceBossState state = AllianceBossService.instance.getAllianceBossState(user.getAllianceId(), globalStateId);
        RPCAllianceBossRefresh.Response response = new RPCAllianceBossRefresh.Response();
        if (state != null) {
            RankUnit userUnit = RankingManager.instance.getAllianceBossRankUnit(RankInfoType.AllianceBossUserRank, globalStateId, user.getId());
            if (userUnit != null) {
                viewState.uRank = userUnit.getIndex();
                viewState.uScore = (int) userUnit.getScore();
            }

            RankUnit allianceUnit = RankingManager.instance.getAllianceBossRankUnit(RankInfoType.AllianceBossRank, globalStateId, user.getAllianceId());
            if (allianceUnit != null) {
                viewState.allianceRank = allianceUnit.getIndex();
                viewState.allianceScore = (int) allianceUnit.getScore();
            }

            if (state.isClosed()) {
                viewState.curretWave = state.getCurrentWave();
                List<ViewUserSimple> allianceRankList = getAllianceBossMemberRanks(user, globalStateId);
                viewState.memberRanks = allianceRankList;
            } else {
                long bossQuarterId = state.getBossQuarterNodeId();
                List<AllianceBossNpcInfo> npcList = AllianceBossService.instance.getAllianceBossNPC(user.getAllianceId(), state.getGlobalStateId());
                Map<Long, AllianceBossNpcInfo> npcMap = new HashMap<Long, AllianceBossNpcInfo>();
                int liveCount = 0;
                for (AllianceBossNpcInfo info : npcList) {
                    npcMap.put(info.getId(), info);
                    if (!info.dead()) {
                        liveCount++;
                    }
                }

                int currentWave = state.getCurrentWave();
                currentWave = currentWave < 0 ? 0 : currentWave;
                AllianceBossWaveConf waveConf = AllianceBossConfManager.instance.getConfByWave(currentWave);
                viewState.bossBuildingX = MapNode.idToX(bossQuarterId);
                viewState.bossBuildingY = MapNode.idToY(bossQuarterId);
                viewState.liveBossCount = liveCount;
                // 客户端显示
                viewState.currentLevel = waveConf.getLevel();
                viewState.curretWave = state.getCurrentWave();

                AllianceBossWaveConf nextWaveConf = AllianceBossConfManager.instance.getConfByWave(state.getWave());
                viewState.nextWaveTime = (int) (state.getNextWaveTime() / 1000);
                viewState.nextCount = nextWaveConf.getCount();
                // 客户端显示
                viewState.nextWaveLevel = nextWaveConf.getLevel();
                viewState.nextWaveIndex = Math.min(state.getWave(), nextWaveConf.getWave());
                viewState.state = state.canView() ? AllianceBossStateType.open.id() : state.getState();
                List<ViewAllianceBossFlag> flagViewList = createFlagViews(user, npcMap);
                viewState.flags = flagViewList;
                long clickTime = Time.Second * 30;
                if (freqMap.containsKey(user.getAllianceId())) {
                    clickTime += freqMap.get(user.getAllianceId());
                }
                viewState.clickNextWaveTimer = Math.max(clickTime - Time.nowLong(), 0) / Time.Second;
            }
        } else {
            viewState.state = AllianceBossStateType.not_open.id();
        }

        response.state = viewState;
        viewState.wave10 = getMaxWave(user);
        viewState.addTech = AllianceBossService.instance.createNpcTechData(globalStateId, GlobalConf.instance.getAllianceBossIncreaseWave());
        return response;
    }

    protected List<ViewAllianceBossFlag> createFlagViews(UserInfo user, Map<Long, AllianceBossNpcInfo> npcMap) {
        List<ViewAllianceBossFlag> flagViewList = new ArrayList<ViewAllianceBossFlag>();

        List<AllianceMapNode> nodeList = TerritoryManager.instance.getAllAllianceFlagRead(user.getAllianceId());
        AllianceBuildingConf conf = AllianceBuildingConfManager.getInstance().getAllianceBuildingConf(GlobalType.mapAllianceFlag.id());
        int totalHp = conf.getHp();
        for (AllianceMapNode node : nodeList) {
            if (node.hasAllianceBossInMarching()) {
                ViewAllianceBossFlag viewFlag = new ViewAllianceBossFlag();
                viewFlag.id = node.getId();
                viewFlag.leftHp = node.getCurrentHp();
                viewFlag.x = MapNode.idToX(node.getId());
                viewFlag.y = MapNode.idToY(node.getId());
                viewFlag.totalHp = totalHp;
                viewFlag.timeLeft = 0;
                long troopId = node.getAllianceBossTroopId();
                MarchingTroop mTroop = MarchingTroopManager.getInstance().getTroopRead(troopId);
                if (mTroop != null) {
                    AllianceBossNpcInfo npcInfo = npcMap.get(mTroop.getNpcId());
                    if (npcInfo != null) {
                        viewFlag.bossGid = npcInfo.getGid();
                        viewFlag.timeLeft = Math.max(0, ((int) (mTroop.getEndMarchTime() - Time.nowLong()) / 1000));
                        viewFlag.level = npcInfo.getLevel();
                    }
                }

                Map<Long, Long> marchingTroops = node.getAllTroops();
                List<ViewUserSimple> simpleList = new ArrayList<ViewUserSimple>();
                for (Long defId : marchingTroops.keySet()) {
                    long userId = marchingTroops.get(defId);
                    if (userId == UserInfo.NPC_USER) {
                        continue;
                    }
                    simpleList.add(ViewService.instance.createUserInfoViewByOthers(userId));
                }

                viewFlag.defencerList = simpleList;
                flagViewList.add(viewFlag);
            }
        }
        Collections.sort(flagViewList, new Comparator<ViewAllianceBossFlag>() {
            @Override
            public int compare(ViewAllianceBossFlag o1, ViewAllianceBossFlag o2) {
                return o1.leftHp - o2.leftHp;
            }
        });
        return flagViewList;
    }

    protected List<ViewUserSimple> getAllianceBossMemberRanks(UserInfo user, long globalStateId) {
        List<AllianceMember> memberList = AllianceService.instance.getAllianceMembers(user.getAllianceId());
        LinkedHashMap<Long, Long> scoreMap = new LinkedHashMap<Long, Long>();
        for (AllianceMember mem : memberList) {
            // 使用getScore
            long score = RankingManager.instance.getAllianceBossRankScore(RankInfoType.AllianceBossUserRank, globalStateId, mem.getUserId());
            if (score == 0) {
                continue;
            }
            scoreMap.put(mem.getUserId(), score);
        }
        scoreMap = GameUtility.sortByValue(scoreMap);
        List<ViewUserSimple> allianceRankList = new ArrayList<ViewUserSimple>();
        for (Long uid : scoreMap.keySet()) {
            if (!WorldUserManager.getInstance().isLocalUser(uid)) {
                continue;
            }
            WorldUser oUser = WorldUserManager.getInstance().getUserRead(uid);
            ViewUserSimple rank = new ViewUserSimple();
            rank.name = oUser.getName();
            rank.commnRankScore = scoreMap.get(uid).longValue();
            allianceRankList.add(rank);
        }
        Collections.reverse(allianceRankList);
        if (allianceRankList.size() > 10) {
            allianceRankList = allianceRankList.subList(0, 10);
        }
        return allianceRankList;
    }

    @RPCMethodAnnotation
    public RPCGetAllianceBossRank.Response getAllianceBossRank(RequestContext context, RPCGetAllianceBossRank.Request request) {
        long oldId = request.oldId;
        boolean isUserRank = request.isUserRank;
        RankInfoType rankType = null;
        if (isUserRank) {
            // 如果newId为0 ,那么 返回最新的10条
            rankType = RankInfoType.AllianceBossUserRank;
        } else {
            rankType = RankInfoType.AllianceBossRank;
        }

        List<Long> idList = new ArrayList<Long>();
        if (oldId != 0) {
            // 尝试获取老数据
            idList = RankingManager.instance.getAllianceBossOldId(oldId);
        } else {
            // 尝试最新的10个
            idList = RankingManager.instance.getAllianceBossOldId(AllianceBossWarManager.instance.getCurrentStateId() + 1);
        }

        ViewAllianceBossGlobalState currentViewGlobal = AllianceBossWarManager.instance.getViewGlobalState();
        Assertion.isTrue(currentViewGlobal != null, RPCErrorType.ErrorAllianceBossExpired, "current globalState is null");

        Map<Long, List<MessageBase>> retList = new LinkedHashMap<Long, List<MessageBase>>();
        if (idList.size() > 0) {
            for (int index = idList.size() - 1; index >= 0; index--) {
                Long id = idList.get(index);
                if (currentViewGlobal.getId() == id && !currentViewGlobal.isFinish()) {
                    continue;
                }

                List<MessageBase> ranks = new ArrayList<MessageBase>();
                List<RankUnit> rList = RankingManager.instance.getAllianceBossTop10(rankType, id);
                int rankIndex = 0;
                for (RankUnit rn : rList) {
                    ViewUserSimple simple = createRankViewByType(rankType, id, rn, rankIndex);
                    if (simple == null) {
                        continue;
                    } else {
                        rankIndex++;
                        ranks.add(simple);
                    }
                }
                retList.put(id - 1, ranks);
            }
        }

        RPCGetAllianceBossRank.Response res = new RPCGetAllianceBossRank.Response();
        res.ranks = retList;
        return res;
    }

    protected ViewUserSimple createRankViewByType(RankInfoType rankType, long globalStateId, RankUnit rn, int rankIndex) {
        ViewUserSimple simple = new ViewUserSimple();
        simple.id = rn.getId();
        simple.commonRankIndex = rankIndex;
        simple.commnRankScore = rn.getScore();
        simple.commonRankType = rankType.id();
        simple.commonRankTypeId = globalStateId;
        if (rankType == RankInfoType.AllianceBossUserRank) {
            if (!WorldUserManager.getInstance().isLocalUser(rn.getId())) {
                return null;
            }
            WorldUser user = WorldUserManager.getInstance().getUserRead(rn.getId());
            if (user != null) {
                simple.name = user.getName();
            } else {
                return null;
            }

            if (user.getAllianceId() != 0) {
                WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
                if (alliance != null) {
                    simple.allianceShortName = alliance.getShortName();
                }
            }
        } else {
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(rn.getId());
            if (alliance != null) {
                simple.name = alliance.getName();
                simple.allianceShortName = alliance.getShortName();
            } else {
                return null;
            }
        }
        return simple;
    }

    @RPCMethodAnnotation
    public RPCGetAllianceBossRankConf.Response getAllianceRankConf(RequestContext context, RPCGetAllianceBossRankConf.Request request) {
        RPCGetAllianceBossRankConf.Response res = new RPCGetAllianceBossRankConf.Response();
        List<AllianceBossRankRewardConf> allianceRankConfs = ConfigManager.getInstance().getAllianceBossRankConfs();
        List<AllianceBossUserRankRewardConf> allianceUserRankConfs = ConfigManager.getInstance().getAllianceBossUserRankConfs();
        List<AllianceBossHurtConf> allianceBossHurtConfs = ConfigManager.getInstance().getRevertAllianceBossHurtConfs();
        res.allianceRankConfs = allianceRankConfs;
        res.userRankConfs = allianceUserRankConfs;
        res.hurtConfs = allianceBossHurtConfs;
        return res;

    }

    public static Map<Long, Long> freqMap = Maps.newConcurrentMap();

    @RPCMethodAnnotation
    public RPCAllianceBossStartNext.Response allianceBossStartNext(RequestContext context, RPCAllianceBossStartNext.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance() && AllianceService.instance.isAllianceLeader(user.getId()), RPCErrorType.ErrorAlliancePermission,
                "user %d not leader", user.getId());

        long delaySecond = 3 * Time.Second;

        AllianceBuildingInfo alliCity = AllianceBuildingService.instance.getAllianceBuilding(user.getAllianceId(), GlobalType.mapAllianceCity);
        MapNodeManager.getInstance().lockNode(alliCity.getNodeId());

        long globalStateId = AllianceBossWarManager.instance.getCurrentStateId();
        AllianceBossState state = AllianceBossService.instance.getAllianceBossState(user.getAllianceId(), globalStateId);
        Assertion.notNull(state, RPCErrorType.ErrorDataError, "allianceBossState:%d is not null", globalStateId);
        Assertion.isFalse(AllianceBossConfManager.instance.isMaxWave(state.getCurrentWave()), RPCErrorType.ErrorAllianceBossStartNext, "");
        Assertion.isTrue(state.getState() == AllianceBossStateType.open.id() && state.getNextWaveTime() + delaySecond > Time.nowLong(),
                RPCErrorType.ErrorFrequentOperation, "user %d error", user.getId());

        long now = Time.nowLong();
        long preTime = freqMap.containsKey(user.getAllianceId()) ? freqMap.get(user.getAllianceId()) : 0;
        Assertion.isTrue(preTime + Time.Second * 30 < now, RPCErrorType.ErrorFrequentOperation, "user %d freq ", user.getId());

        int maxWave = getMaxWave(user);
        Assertion.isTrue(maxWave >= GlobalConf.instance.getAllianceBossJumpMinWave(), RPCErrorType.ErrorDataError, "user %d max wave error", user.getId());


        AllianceChat chatMsg = ChatService.instance.addAllianceBossNext(user, state.getWave() + 1);
        ChatService.instance.pushAllianceChatToAlliance(chatMsg);

        state.setNextBossGenerateTime(Time.nowLong() + delaySecond);
        AllianceBossService.instance.updateAllianceBossState(state);

        ScheduleEventManager.instance.cancelFuture(AllianceBossWaveBossCreateEvent.getEventId(user.getAllianceId()));
        ScheduleEventManager.instance.submit(new AllianceBossWaveBossCreateEvent(state.getNextWaveTime() - Time.nowLong(), user.getAllianceId()));

        freqMap.put(user.getAllianceId(), now);

        RPCAllianceBossStartNext.Response resp = new RPCAllianceBossStartNext.Response();
        return resp;
    }

    public int getMaxWave(UserInfo user) {
        List<Integer> waves = Lists.newArrayList(0);
        if (user.hasAlliance()) {
            waves.addAll(GameStorageManager.getInstance().getDbTool().getJdbcTemplate().queryForList(
                    "select current_wave from " + AllianceBossState.EntryTableName + " where alliance_id=" + user.getAllianceId(), Integer.class));
        }
        return GameUtility.max(waves);
    }

}
