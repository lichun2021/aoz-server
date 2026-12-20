package com.camelgames.doomsdayserver.rpc.impl;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.CarnivalWarStatus;
import com.camelgames.doomsdayserver.GameEnums.STWarDisplayType;
import com.camelgames.doomsdayserver.GameEnums.SpaceWarStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.SpaceWarBattleLog;
import com.camelgames.doomsdayserver.bean.UserIcon;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.SuperCycleActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.SuperCycleActivityConf.SuperCycleRewardConf;
import com.camelgames.doomsdayserver.bean.activity.common.SuperCycleActivityConf.SuperCycleTaskConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarService;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQuerySuperCycleHistory;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQuerySuperCycleInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQuerySuperCycleRank;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSTWarSimpleInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSTWarStatus;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSuperCycleBox;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSuperCycleCarnivalWar;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSuperCycleHistory;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSuperCycleNormalWar;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSuperCycleRealm;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSuperCycleSpaceWar;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.service.activity.common.SuperCycleActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarDataManager;
import com.camelgames.doomsdayserver.spacewar.SpaceWarFlagService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWar;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalHospitalService;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalService;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWar;
import com.camelgames.doomsdayserver.supercycle.SuperCycleDbToolManager;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService.SuperCycleGroup;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService.SuperCycleReward;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService.SuperCycleType;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleTime;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleWar;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleWarAlli;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleWarRealm;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleWarUser;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

@RPCAnnotation
public class SuperCycleHandler {

    @RPCMethodAnnotation
    public RPCQuerySuperCycleInfo.Response querySuperCycleInfo(RequestContext context, RPCQuerySuperCycleInfo.Request request) {
        UserInfo user = context.getUser();
        SuperCycleWar curWar = SuperCycleService.instance.getCurrentWar();
        SuperCycleWar nextWar = SuperCycleService.instance.getNextWar();
        if (curWar == null && nextWar == null) {
            SuperCycleWar previous = SuperCycleService.instance.getPreWeekWar();
            if (previous != null && previous.periodConfig() != null) {
                RPCQuerySuperCycleInfo.Response review = querySuperCycleInfoEndView(user,Time.nowLong(),previous);
                if (review != null) return review;
            }
        }
        SuperCycleActivityConf conf = SuperCycleActivityManager.instance.getCurAct();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityNoExists, "No active cycle");
        SuperCycleTime sct = SuperCycleService.instance.getCycleTime();
        Assertion.isTrue(sct != null && sct.getNextTime() > 0, RPCErrorType.ErrorDataError, "Missing cycle time");
        if (curWar != null) {
            Assertion.isTrue(curWar.getCurType() != null && curWar.getCurStageInterval() != null,
                    RPCErrorType.ErrorDataError, "No active cycle stage");
        }
        SuperCycleWar shown = curWar != null ? curWar : nextWar;
        Assertion.notNull(shown, RPCErrorType.ErrorActivityNoExists, "Missing scheduled cycle");
        SuperCycleActivityConf bound = shown.periodConfig();
        Assertion.isTrue(bound != null && bound.getId() == conf.getId(), RPCErrorType.ErrorDataError, "Unbound cycle");
        conf = bound;
        AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(user.getAllianceId());
        JdbcDBTool crossTool = SuperCycleDbToolManager.instance.getReadDbTool();
        long now = Time.nowLong();
        RPCQuerySuperCycleInfo.Response resp = new RPCQuerySuperCycleInfo.Response();
        resp.superCycle = SuperCycleService.instance.getSuperCycleState();
        List<SuperCycleRewardConf> totalRewards = Lists.newArrayList();
        List<SuperCycleRewardConf> stageRewards = Lists.newArrayList();
        List<SuperCycleRewardConf> alliRewards = Lists.newArrayList();
        List<SuperCycleRewardConf> realmRewards = Lists.newArrayList();
        // 默认非跨服大循环
        {
            SuperCycleGroup groupType = SuperCycleGroup.NormalWar;
            resp.title = conf.getActTitle(groupType, user.getLanguage());
            resp.subTitle = conf.getActTitleVice(groupType, user.getLanguage());
            resp.desc = conf.getActDesc(groupType, user.getLanguage());
            resp.timeLeft = (int) ((sct.getNextTime() - Time.nowLong()) / Time.Second);
            totalRewards = conf.getRewardConfList(groupType, SuperCycleReward.User, null);
            stageRewards = conf.getRewardConfList(groupType, SuperCycleReward.Stage, SuperCycleType.power_score);
            alliRewards = conf.getRewardConfList(groupType, SuperCycleReward.Alli, null);
            realmRewards = conf.getRewardConfList(groupType, SuperCycleReward.Realm, null);
            resp.header = conf.getActTitle(groupType, user.getLanguage());
        }
        // 本周无大循环,下周有大循环,展示内容根据下周大循环的类型来展示
        if (curWar == null && nextWar != null) {
            SuperCycleGroup groupType = SuperCycleGroup.getGroup(nextWar);
            resp.title = conf.getActTitle(groupType, user.getLanguage());
            resp.subTitle = conf.getActTitleVice(groupType, user.getLanguage());
            resp.desc = conf.getActDesc(groupType, user.getLanguage());
            resp.timeLeft = (int) ((nextWar.getWeekStartTime() - Time.nowLong()) / Time.Second);
            totalRewards = conf.getRewardConfList(groupType, SuperCycleReward.User, null);
            stageRewards = conf.getRewardConfList(groupType, SuperCycleReward.Stage, SuperCycleType.power_score);
            alliRewards = conf.getRewardConfList(groupType, SuperCycleReward.Alli, null);
            realmRewards = conf.getRewardConfList(groupType, SuperCycleReward.Realm, null);
            resp.header = conf.getActTitle(groupType, user.getLanguage());
        }
        // 本周有大循环
        if (curWar != null) {
            Map<Integer, SuperCycleWarRealm> curWarRealmMap = SuperCycleDbToolManager.instance.findSuperCycleServerMap(curWar.getId());

            SuperCycleGroup groupType = SuperCycleGroup.getGroup(curWar);
            resp.title = conf.getStageText(groupType, user.getLanguage()) + curWar.getStageStr();
            resp.title += conf.getStageTitle(groupType, curWar.getCurType(), user.getLanguage());
            resp.subTitle = conf.getStageTitleVice(groupType, curWar.getCurType(), user.getLanguage());
            resp.desc = conf.getActDesc(groupType, user.getLanguage());
            resp.timeLeft = (int) ((curWar.getCurStageInterval()[1] - Time.nowLong()) / Time.Second);
            totalRewards = conf.getRewardConfList(groupType, SuperCycleReward.User, null);
            stageRewards = conf.getRewardConfList(groupType, SuperCycleReward.Stage, curWar.getCurType());
            alliRewards = conf.getRewardConfList(groupType, SuperCycleReward.Alli, null);
            realmRewards = conf.getRewardConfList(groupType, SuperCycleReward.Realm, null);
            resp.header = conf.getActTitle(groupType, user.getLanguage());

            ViewSuperCycleBox stageView = new ViewSuperCycleBox();
            SuperCycleTaskConf taskConf = conf.getTaskConf(curWar, curWar.getCurType(), user.getId());
            Assertion.notNull(taskConf, RPCErrorType.ErrorDataError, "Missing cycle task configuration");
            stageView.scorePoints = conf.getPoints(curWar, curWar.getCurType());
            Assertion.isTrue(!stageView.scorePoints.isEmpty(), RPCErrorType.ErrorDataError, "Missing cycle points");
            stageView.scorePointsType = taskConf.getTaskId();
            stageView.score1 = taskConf.getTarget1();
            stageView.reward1 = taskConf.getReward1();
            stageView.score2 = taskConf.getTarget2();
            stageView.reward2 = taskConf.getReward2();
            stageView.score3 = taskConf.getTarget3();
            stageView.reward3 = taskConf.getReward3();
            stageView.score4 = taskConf.getTarget4();
            stageView.reward4 = taskConf.getReward4();
            stageView.score5 = taskConf.getTarget5();
            stageView.reward5 = taskConf.getReward5();
            stageView.curStage = curWar.getStageCurNum();
            stageView.totalStage = curWar.getStageTotalNum();

            resp.stage = stageView;
            resp.superCycleTopList = getTopUserList(curWar.getId(), curWar.getCurType().name(), GlobalConf.instance.getKeRankNumber());

            SuperCycleWarUser warUser = SuperCycleDbToolManager.instance.findSuperCycleUser(curWar.getId(), user.getId());
            if (groupType == SuperCycleGroup.NormalWar) {
                resp.normalWar = new ViewSuperCycleNormalWar();
                resp.normalWar.userScore = getUserScore(curWar, warUser);
                resp.normalWar.userRank = getUserRank(crossTool, curWar, warUser);
                resp.normalWar.totalRank = getTotalRank(crossTool, curWar, warUser);
            } else if (groupType == SuperCycleGroup.SpaceWar) {
                ViewSTWarStatus status = SpaceWarService.instance.getSTWarStatus();

                resp.spaceWar = new ViewSuperCycleSpaceWar();
                resp.spaceWar.stage = status.status;
                resp.spaceWar.timeLeft = status.timeLeft;
                resp.spaceWar.warId = 0l;
                {
                    SpaceWar spaceWar = SpaceWarService.instance.getCurrentOrNextWar();
                    if (spaceWar != null) {
                        resp.spaceWar.warId = spaceWar.getId();
                        resp.spaceWar.killCount = 0l;
                        resp.spaceWar.deadCount = 0l;
                        resp.spaceWar.atkWin = 0l;
                        resp.spaceWar.defWin = 0l;
                        SpaceWarBattleLog battleLog = SpaceWarFlagService.instance.findBattleLog(user.getId(), spaceWar.getId());
                        if (spaceWar.getStatus() == SpaceWarStatus.Fight && battleLog != null) {
                            resp.spaceWar.killCount = battleLog.getKillCount();
                            resp.spaceWar.deadCount = battleLog.getDeadCount();
                            resp.spaceWar.atkWin = battleLog.getAtkWin();
                            resp.spaceWar.defWin = battleLog.getDefWin();
                        }
                    }
                }
                resp.spaceWar.userScore = getUserScore(curWar, warUser);
                resp.spaceWar.userRank = getUserRank(crossTool, curWar, warUser);
                resp.spaceWar.alliScore = getAlliScore(curWar, user);
                resp.spaceWar.alliRank = getAlliRank(crossTool, curWar, user);
                resp.spaceWar.totalRank = getTotalRank(crossTool, curWar, warUser);
                resp.spaceWar.lastKing = CrossKingdomWarService.instance.isLastKing(user.getId());
                resp.spaceWar.selfData = getViewRealm(curWar, curWarRealmMap, true);
                resp.spaceWar.otherData = getViewRealm(curWar, curWarRealmMap, false);
            } else if (groupType == SuperCycleGroup.CarnivalWar) {
                resp.carnivalWar = new ViewSuperCycleCarnivalWar();
                resp.carnivalWar.stage = CarnivalWarStatus.Waitting.id();
                resp.carnivalWar.warId = 0l;
                resp.carnivalWar.timeLeft = 0l;
                {
                    SuperCarnivalWar carnivalWar = SuperCarnivalService.instance.getCurrentWar();
                    if (carnivalWar != null && carnivalWar.getWeekStartTime() <= Time.nowLong() && Time.nowLong() <= carnivalWar.getFinishTime() + Time.Day) {
                        if (now <= carnivalWar.getStartTime()) {
                            resp.carnivalWar.stage = CarnivalWarStatus.Waitting.id();
                            resp.carnivalWar.timeLeft = (carnivalWar.getStartTime() - now) / Time.Second;
                        } else if (Time.nowLong() <= carnivalWar.getFinishTime()) {
                            resp.carnivalWar.stage = CarnivalWarStatus.Fight.id();
                            resp.carnivalWar.timeLeft = (carnivalWar.getFinishTime() - now) / Time.Second;
                        } else if (Time.nowLong() <= carnivalWar.getFinishTime() + Time.Day) {
                            resp.carnivalWar.stage = CarnivalWarStatus.Finish.id();
                            resp.carnivalWar.timeLeft = (carnivalWar.getFinishTime() + Time.Day - now) / Time.Second;
                        }
                        resp.carnivalWar.warId = carnivalWar.getId();
                        resp.carnivalWar.seizeHall = carnivalWar.isSeizeHall();
                        if (allianceInfo != null) {
                            resp.carnivalWar.superCarnivalSeizeHallAttackClock = allianceInfo.getSuperCarnivalSeizeHallAttackClock() >= 0 ? allianceInfo.getSuperCarnivalSeizeHallAttackClock() : 0;
                        }
                    }
                }
                resp.carnivalWar.userScore = getUserScore(curWar, warUser);
                resp.carnivalWar.userRank = getUserRank(crossTool, curWar, warUser);
                resp.carnivalWar.totalRank = getTotalRank(crossTool, curWar, warUser);
                resp.carnivalWar.hospital = SuperCarnivalHospitalService.instance.getHospitalView(user.getId());
                resp.carnivalWar.selfData = getViewRealm(curWar, curWarRealmMap, true);
                resp.carnivalWar.otherData = getViewRealm(curWar, curWarRealmMap, false);
                
            }
        }

        SuperCycleWar previousWar = SuperCycleService.instance.getPreviousWar();
        if (curWar == null && previousWar != null) {
            List<ViewUserSimple> list = this.getTopUserList(previousWar.getId(), "total_score", 1);
            if (list != null && list.size() > 0) {
                resp.lastTopUser = list.get(0);
            }
        }

        for (SuperCycleRewardConf r : totalRewards) {
            resp.totalRewards.add(r.toView());
        }
        for (SuperCycleRewardConf r : stageRewards) {
            resp.subRewards.add(r.toView());
        }
        for (SuperCycleRewardConf r : alliRewards) {
            resp.alliRewards.add(r.toView());
        }
        for (SuperCycleRewardConf r : realmRewards) {
            resp.realmRewards.add(r.toView());
        }
        SuperCycleActivityManager.instance.syncAct(user.getId());
        return resp;
    }

    /**
     * 针对超级大循环结束以后查看上一次排名场景下的一个补丁，尽可能不影响原来代码逻辑表现
     * 
     * @param user
     * @return
     */
    private RPCQuerySuperCycleInfo.Response querySuperCycleInfoEndView(UserInfo user, long timeNow, SuperCycleWar preWar) {
        SuperCycleActivityConf conf = preWar.periodConfig();
        long weekStartTime = Time.mondayOfCurrentWeek(timeNow);
        int finishViewDay = SystemConfigService.instance.getSuperCycleFinishViewDay();
        long finishViewEndTime = weekStartTime + finishViewDay * Time.Day;
        if (timeNow > finishViewEndTime) {
            return null;
        }
        RPCQuerySuperCycleInfo.Response resp = new RPCQuerySuperCycleInfo.Response();
        resp.endView = true;
        resp.superCycle = SuperCycleService.instance.getSuperCycleState(preWar);
        SuperCycleGroup groupType = SuperCycleGroup.getGroup(preWar);

        SuperCycleType cycleType = groupType == SuperCycleGroup.CarnivalWar ? SuperCycleType.carnival1_score : SuperCycleType.kill_score;
        resp.title = conf.getEndViewTitle(user.getLanguage());
        resp.timeLeft = (int) ((finishViewEndTime - timeNow) / Time.Second);
        resp.header = conf.getActTitle(groupType, user.getLanguage());
        resp.subTitle = conf.getStageTitle(groupType, cycleType, user.getLanguage());

        ViewSuperCycleBox stageView = new ViewSuperCycleBox();
        resp.stage = stageView; //现在的实现就是一个纯占位，让客户端认为有数据，可以去调queryRank的api

        List<SuperCycleRewardConf> totalRewards = conf.getRewardConfList(groupType, SuperCycleReward.User, null);
        List<SuperCycleRewardConf> stageRewards = conf.getRewardConfList(groupType, SuperCycleReward.Stage, cycleType);
        List<SuperCycleRewardConf> alliRewards = conf.getRewardConfList(groupType, SuperCycleReward.Alli, null);
        List<SuperCycleRewardConf> realmRewards = conf.getRewardConfList(groupType, SuperCycleReward.Realm, null);
        resp.totalRewards = totalRewards.stream().map(c -> c.toView()).collect(Collectors.toList());
        resp.alliRewards = alliRewards.stream().map(c -> c.toView()).collect(Collectors.toList());
        resp.subRewards = stageRewards.stream().map(c -> c.toView()).collect(Collectors.toList());
        resp.realmRewards = realmRewards.stream().map(c -> c.toView()).collect(Collectors.toList());
        resp.superCycleTopList = getTopUserList(preWar.getId(), cycleType.toString(), 100);

        SuperCycleWarUser warUser = SuperCycleDbToolManager.instance.findSuperCycleUser(preWar.getId(), user.getId());
        JdbcDBTool crossTool = SuperCycleDbToolManager.instance.getReadDbTool();
        Map<Integer, SuperCycleWarRealm> curWarRealmMap = SuperCycleDbToolManager.instance.findSuperCycleServerMap(preWar.getId());

        if (groupType == SuperCycleGroup.SpaceWar) {
            resp.spaceWar = new ViewSuperCycleSpaceWar();
            resp.spaceWar.stage = STWarDisplayType.Finish.id();
            resp.spaceWar.timeLeft = 0;
            resp.spaceWar.warId = 0l; //在这个view场景下这些不一定需要
            resp.spaceWar.killCount = 0l;
            resp.spaceWar.deadCount = 0l;
            resp.spaceWar.atkWin = 0l;
            resp.spaceWar.defWin = 0l;
            resp.spaceWar.userScore = getUserScore(warUser, SuperCycleType.kill_score);
            resp.spaceWar.userRank = getUserRank(crossTool, preWar, warUser, SuperCycleType.kill_score);
            //resp.spaceWar.alliScore = getAlliScore(preWar, user);
            //resp.spaceWar.alliRank = getAlliRank(crossTool, preWar, user);
            resp.spaceWar.totalRank = getTotalRank(crossTool, preWar, warUser);

            resp.spaceWar.selfData = getViewRealm(preWar, curWarRealmMap, true);
            resp.spaceWar.otherData = getViewRealm(preWar, curWarRealmMap, false);
        } else if (groupType == SuperCycleGroup.CarnivalWar) {
            resp.carnivalWar = new ViewSuperCycleCarnivalWar();
            resp.carnivalWar.stage = CarnivalWarStatus.Finish.id();
            resp.carnivalWar.warId = 0l;
            resp.carnivalWar.timeLeft = resp.timeLeft.longValue();
            resp.carnivalWar.userScore = getUserScore(warUser, SuperCycleType.carnival1_score);
            resp.carnivalWar.userRank = getUserRank(crossTool, preWar, warUser, SuperCycleType.carnival1_score);
            resp.carnivalWar.totalRank = getTotalRank(crossTool, preWar, warUser);

            resp.carnivalWar.hospital = SuperCarnivalHospitalService.instance.getHospitalView(user.getId());
            resp.carnivalWar.selfData = getViewRealm(preWar, curWarRealmMap, true);
            resp.carnivalWar.otherData = getViewRealm(preWar, curWarRealmMap, false);
        }
        return resp;
    }

    private int getWinServerId(Map<Integer, SuperCycleWarRealm> warRealmMap) {
        int serverId = -1;
        long totalScore = -1;
        for (SuperCycleWarRealm realm : warRealmMap.values()) {
            if (realm.getTotalScore() > totalScore) {
                totalScore = realm.getTotalScore();
                serverId = realm.getServerId();
            }
        }
        return serverId;
    }
    
    private ViewSuperCycleRealm getViewRealm(SuperCycleWar war, Map<Integer, SuperCycleWarRealm> warRealmMap, boolean selfRealm) {
        List<ViewSuperCycleRealm> selfDatas = Lists.newArrayList();
        List<ViewSuperCycleRealm> otherDatas = Lists.newArrayList();
        for (SuperCycleWarRealm realm : warRealmMap.values()) {
            ViewSuperCycleRealm view = new ViewSuperCycleRealm();
            view.serverId = realm.getServerId();
            view.serverFlag = SpaceWarDataManager.instance.getKingdomFlag(realm.getServerId());
            view.kingdomName = SpaceWarDataManager.instance.getKingdomStr(realm.getServerId());
            view.powerScore = realm.getPowerScore();
            view.recruitScore = realm.getRecruitScore();
            view.farmScore = realm.getFarmScore();
            view.npcScore = realm.getNpcScore();
            if (war.getCurType() == SuperCycleType.carnival1_score) {
                view.killScore = realm.getCarnival1Score();
            } else {
                view.killScore = realm.getKillScore();
            }
            view.totalScore = realm.getTotalScore();
            if (realm.getServerId() == ConstantConfig.server_id) {
                selfDatas.add(view);
            } else {
                otherDatas.add(view);
            }
        }
        if (selfRealm) {
            return selfDatas.size() > 0 ? selfDatas.get(0) : null;
        } else {
            return otherDatas.size() > 0 ? otherDatas.get(0) : null;
        }
    }

    private void loadFromGS(int serverId, Set<Long> userIds, Map<Long, UserInfo> userInfoMap, Map<Long, UserIcon> userIconMap,
            Map<Long, CityBuff> userIconBoxMap, Map<Long, AllianceInfo> alliInfoMap) {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbToolByServerId(serverId);
        if (dbTool == null) {
            return;
        }
        Set<Long> alliIds = Sets.newHashSet();
        if (!userIds.isEmpty()) {
            List<UserInfo> userInfoList = dbTool.queryList("select * from " + UserInfo.EntryTableName + " where id in (" + GameUtility.convertListToString(userIds) + ")", UserInfo.class,
                    new Object[] {});
            for (UserInfo user : userInfoList) {
                userInfoMap.put(user.getId(), user);
                alliIds.add(user.getAllianceId());
            }
            List<UserIcon> userIconList = dbTool.queryList("select * from " + UserIcon.EntryTableName + " where user_id in (" + GameUtility.convertListToString(userIds) + ")", UserIcon.class,
                    new Object[] {});
            for (UserIcon l : userIconList) {
                userIconMap.put(l.getUserId(), l);
            }
            List<CityBuff> userCityBuffList = dbTool.queryList(
                    "select * from " + CityBuff.EntryTableName + " where user_id in (" + GameUtility.convertListToString(userIds)
                            + ") and default_skin= 1 and (permanent_skin=1 or expire_time > ?)",
                    CityBuff.class, new Object[] { Time.nowLong() });
            for (CityBuff buff : userCityBuffList) {
                if (GlobalType.isIconBoxSkin(buff.getGid())) {
                    userIconBoxMap.put(buff.getUserId(), buff);
                }
            }
        }
        loadFromGS(serverId, alliIds, alliInfoMap);
    }

    private void loadFromGS(int serverId, Set<Long> alliIds, Map<Long, AllianceInfo> alliInfoMap) {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbToolByServerId(serverId);
        if (dbTool == null) {
            return;
        }
        if (!alliIds.isEmpty()) {
            List<AllianceInfo> alliInfoList = dbTool.queryList("select * from " + AllianceInfo.EntryTableName + " where id in (" + GameUtility.convertListToString(alliIds) + ")", AllianceInfo.class,
                    new Object[] {});
            for (AllianceInfo l : alliInfoList) {
                alliInfoMap.put(l.getId(), l);
            }
        }
    }
    
    private Integer getMyRank(long userId,long warId,String scoreName) {
    	List<Map> orderRows = SuperCycleDbToolManager.instance.getReadDbTool().getList("select user_id as u, server_id as s, " + scoreName + " as p from " + SuperCycleWarUser.EntryTableName
                + " where war_id=" + warId + " and " + scoreName + " >0 order by " + scoreName + " desc, user_id asc  ", new Object[] {});
   	 int rankIdx = 1;
   	 for (Map row : orderRows) {
            long uid = ((Number) row.get("u")).longValue();
            if(uid == userId) {
           	  return rankIdx;
            }
            rankIdx += 1;
        }
   	 return null;
   }

    private List<ViewUserSimple> getTopUserList(long warId, String scoreName, int limit) {
        List<Map> orderRows = SuperCycleDbToolManager.instance.getReadDbTool().getList("select user_id as u, server_id as s, " + scoreName + " as p from " + SuperCycleWarUser.EntryTableName
                + " where war_id=" + warId + " and " + scoreName + " >0 order by " + scoreName + " desc, user_id asc limit " + limit, new Object[] {});

        Set<Integer> serverIds = Sets.newHashSet();
        Set<Long> userIds = Sets.newHashSet();
        for (Map row : orderRows) {
            serverIds.add(((Number) row.get("s")).intValue());
            userIds.add(((Number) row.get("u")).longValue());
        }

        Map<Long, UserInfo> userInfoMap = Maps.newHashMap();
        Map<Long, UserIcon> userIconMap = Maps.newHashMap();
        Map<Long, AllianceInfo> alliInfoMap = Maps.newHashMap();
        Map<Long, CityBuff> userIconBoxMap = Maps.newHashMap();
        for (int serverId : serverIds) {
            loadFromGS(serverId, userIds, userInfoMap, userIconMap, userIconBoxMap, alliInfoMap);
        }
        List<ViewUserSimple> ret = Lists.newArrayList();
        int rankIdx = 1;
        for (Map row : orderRows) {
            long userId = ((Number) row.get("u")).longValue();
            UserInfo user = userInfoMap.get(userId);
            if (user == null) {
                continue;
            }
            ViewUserSimple view = new ViewUserSimple();
            view.id = user.getId();
            view.name = user.getName();
            view.language = user.getLanguage().id();
            view.power = 0;
            UserIcon icon = userIconMap.get(userId);
            view.icon = icon == null ? UserIcon.SYS_ICON : icon.getSystemIcon();
            view.customIcon = icon == null ? UserIcon.NO_ICON : icon.getCustomIcon();
            {
                CityBuff iconBox = userIconBoxMap.get(userId);
                if (iconBox != null) {
                    view.iconBox = iconBox.getGid();
                } else {
                    view.iconBox = icon == null ? UserIcon.DEFAULT_ICON_BOX : icon.getIconBox();
                }
            }

            view.allianceId = user.getAllianceId();
            AllianceInfo alliInfo = alliInfoMap.get(user.getAllianceId());
            if (alliInfo != null) {
                view.allianceFullName = alliInfo.getName();
                view.allianceShortName = alliInfo.getShortName();
                view.allianceFlag = AllianceService.instance.getFlag(alliInfo.getFlag(), alliInfo.getCustomFlag(), alliInfo.getCustomFlagEffect());
            }
            view.serverId = ((Number) row.get("s")).intValue();
            view.commnRankScore = ((Number) row.get("p")).longValue();
            view.commonRankIndex = rankIdx;
            ret.add(view);
            rankIdx += 1;
        }
        return ret;
    }

    @RPCMethodAnnotation
    public RPCQuerySuperCycleRank.Response querySuperCycleRank(RequestContext context, RPCQuerySuperCycleRank.Request request) {
        UserInfo user = context.getUser();

        SuperCycleWar war = SuperCycleService.instance.getCurrentWar();
        if (war == null) { //主要用于大循环结束以后的展示阶段
            war = SuperCycleService.instance.getPreWeekWar();
        }
        Assertion.notNull(war, RPCErrorType.ErrorActivityNoExists, "user %d supercycle activity not exists", user.getId());
        List<SuperCycleWarRealm> list = SuperCycleDbToolManager.instance.getReadDbTool().queryList("select * from " + SuperCycleWarRealm.EntryTableName + " where war_id=" + war.getId(),
                SuperCycleWarRealm.class, new Object[] {});

        RPCQuerySuperCycleRank.Response resp = new RPCQuerySuperCycleRank.Response();
        if (SuperCycleGroup.getGroup(war) == SuperCycleGroup.NormalWar) {
            resp.userList = getTopUserList(war.getId(), "total_score", GlobalConf.instance.getKeRankNumber());
        } else {
            resp.serverList = Lists.newArrayList();
            for (SuperCycleWarRealm l : list) {
                ViewSTWarSimpleInfo view = new ViewSTWarSimpleInfo();
                view.serverId = l.getServerId();
                view.serverFlag = SpaceWarDataManager.instance.getKingdomFlag(l.getServerId());
                view.kingdomName = "#" + l.getServerId();
                view.score = l.getTotalScore();
                resp.serverList.add(view);
            }
            resp.userList = getTopUserList(war.getId(), "total_score", GlobalConf.instance.getKeRankNumber());
            resp.alliList = getTopAlliList(war.getId(), "total_score", 100);
        }
        resp.myRank = getMyRank(user.getId(), war.getId(), "total_score");
        return resp;
    }

    @RPCMethodAnnotation
    public RPCQuerySuperCycleHistory.Response querySuperCycleHistory(RequestContext context, RPCQuerySuperCycleHistory.Request request) {
        ConcurrentMap<Long, SuperCycleWar> map = SuperCycleDbToolManager.instance.loadServerWars(ConstantConfig.server_id);

        RPCQuerySuperCycleHistory.Response resp = new RPCQuerySuperCycleHistory.Response();
        int totalCnt = 0;
        int winCnt = 0;
        for (SuperCycleWar war : map.values()) {
            if (war.getRealmMap().size() > 1 && war.getWeekStartTime() <= Time.nowLong() - Time.Week) {
                long selfScore = 0;
                long otherScore = 0;
                for (SuperCycleWarRealm realm : war.getRealmMap().values()) {
                    if (realm.getServerId() == ConstantConfig.server_id) {
                        selfScore = realm.getTotalScore();
                    } else {
                        otherScore = realm.getTotalScore();
                    }
                }
                if (selfScore > otherScore) {
                    winCnt++;
                }
                totalCnt++;
            }
        }
        resp.winCount = winCnt;
        resp.winRate = 0;
        if (totalCnt > 0) {
            resp.winRate = winCnt * 100 / totalCnt;
        }
        for (SuperCycleWar war : map.values()) {
            ViewSuperCycleHistory view = new ViewSuperCycleHistory();
            view.superCycle = SuperCycleService.instance.getSuperCycleState(war);
            view.warId = war.getId();
            view.warTime = (int) (war.getWeekStartTime() / Time.Second);
            view.selfData = getViewRealm(war, war.getRealmMap(), true);
            view.otherData = getViewRealm(war, war.getRealmMap(), false);
            if (view.superCycle == 1) {
                view.win = getWinServerId(war.getRealmMap()) == ConstantConfig.server_id;
            }
            resp.list.add(view);
        }
        Collections.reverse(resp.list);
        return resp;
    }

    private List<ViewAlliance> getTopAlliList(long warId, String scoreName, int limit) {
        List<Map> orderRows = SuperCycleDbToolManager.instance.getReadDbTool().getList("select alliance_id as u, server_id as s, " + scoreName + " as p from " + SuperCycleWarAlli.EntryTableName
                + " where war_id=" + warId + " and " + scoreName + ">0 order by " + scoreName + " desc, alliance_id asc limit " + limit, new Object[] {});
        Set<Integer> serverIds = Sets.newHashSet();
        Set<Long> alliIds = Sets.newHashSet();
        for (Map row : orderRows) {
            serverIds.add(((Number) row.get("s")).intValue());
            alliIds.add(((Number) row.get("u")).longValue());
        }

        Map<Long, AllianceInfo> alliInfoMap = Maps.newHashMap();
        for (int serverId : serverIds) {
            loadFromGS(serverId, alliIds, alliInfoMap);
        }
        List<ViewAlliance> ret = Lists.newArrayList();
        int rankIdx = 1;
        for (Map row : orderRows) {
            long alliId = ((Number) row.get("u")).longValue();
            AllianceInfo alli = alliInfoMap.get(alliId);
            if (alli == null) {
                continue;
            }
            ViewAlliance view = new ViewAlliance();
            view.id = alli.getId();
            view.name = alli.getName();
            view.shortName = alli.getShortName();
            view.flag = AllianceService.instance.getFlag(alli.getFlag(), alli.getCustomFlag(), alli.getCustomFlagEffect());
            view.serverId = ((Number) row.get("s")).intValue();
            view.commnRankScore = ((Number) row.get("p")).longValue();
            view.commonRankIndex = rankIdx;
            ret.add(view);
            rankIdx += 1;
        }
        return ret;
    }

    private long getUserScore(SuperCycleWar curWar, SuperCycleWarUser warUser) {
        return getUserScore(warUser, curWar.getCurType());
    }

    private long getUserScore(SuperCycleWarUser warUser, SuperCycleType cycleType) {
        return warUser == null ? 0l : warUser.getStageScore(cycleType);
    }

    private long getUserRank(JdbcDBTool crossTool, SuperCycleWar curWar, SuperCycleWarUser warUser) {
        return getUserRank(crossTool, curWar, warUser, curWar.getCurType());
    }

    private long getUserRank(JdbcDBTool crossTool, SuperCycleWar curWar, SuperCycleWarUser warUser, SuperCycleType cycleType) {
        long userScore = getUserScore(warUser, cycleType);
        if (userScore > 0) {
            String sql = "select count(1) from " + SuperCycleWarUser.EntryTableName + " where war_id=" + curWar.getId() + " and ((" + cycleType.name() + ">"
                    + userScore + ") or (" + cycleType.name() + "=" + userScore + " and user_id<=" + warUser.getUserId() + "))";
            return crossTool.getJdbcTemplate().queryForLong(sql);
        }
        return -1l;
    }

    private long getAlliScore(SuperCycleWar curWar, UserInfo user) {
        if (user.hasAlliance()) {
            SuperCycleWarAlli warAlli = SuperCycleDbToolManager.instance.findSuperCycleAlli(curWar.getId(), user.getAllianceId());
            if (warAlli != null) {
                return warAlli.getStageScore(curWar.getCurType());
            }
        }
        return 0;
    }

    private long getAlliRank(JdbcDBTool crossTool, SuperCycleWar curWar, UserInfo user) {
        long alliScore = getAlliScore(curWar, user);
        if (user.hasAlliance() && alliScore > 0) {
            String sql = "select count(1) from " + SuperCycleWarAlli.EntryTableName + " where war_id=" + curWar.getId() + " and ((" + curWar.getCurType().name()
                    + ">" + alliScore + ") or (" + curWar.getCurType().name() + "=" + alliScore + " and alliance_id<=" + user.getAllianceId() + "))";
            return crossTool.getJdbcTemplate().queryForLong(sql);
        }
        return -1;
    }

    private long getTotalScore(SuperCycleWar curWar, SuperCycleWarUser warUser) {
        return warUser == null ? 0l : warUser.getTotalScore();
    }

    private long getTotalRank(JdbcDBTool crossTool, SuperCycleWar curWar, SuperCycleWarUser warUser) {
        long totalScore = getTotalScore(curWar, warUser);
        if (totalScore > 0) {
            String sql = "select count(1) from " + SuperCycleWarUser.EntryTableName + " where war_id=" + curWar.getId() + " and ((total_score>" + totalScore
                    + " ) or (total_score=" + totalScore + " and user_id<=" + warUser.getUserId() + "))";
            return crossTool.getJdbcTemplate().queryForLong(sql);
        }
        return -1l;
    }

}
