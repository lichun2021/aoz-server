package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.AllianceHospitalManager;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.MarchTimeType;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.BuildingProduction;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.configs.AllianceBossRankRewardConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.ExpeditionSuitConf;
import com.camelgames.doomsdayserver.configs.ExpeditionWarRewardConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.cross.AlliBattleDataManager;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarDisplayType;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarType;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionStarManager;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarDbToolManager;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarRouter;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarService;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionAlliInfo;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionUserInfo;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarBet;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagAlliance;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagSeason;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagServer;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagUser;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarPrepareGameAlliance;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarPrepareGameUser;
import com.camelgames.doomsdayserver.expeditionwar.schedules.ExpeditionWarSyncPrepareAllianceEvent;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWAddWallHp;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWDoBet;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWEnterWildMap;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWHealHospital;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWHornorOp;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWJoin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWLeave;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWQuery;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWQueryBattleScore;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWQueryBet;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWQueryHistory;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWQueryNode;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWQueryPrepareContributionRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWQueryReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWQuerySeasonJoinServers;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWSpeedUpHospital;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWTakePrepareReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWThumbPrepareContribution;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWTitleSuit;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWTotalRankBoard;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWUpdateStar;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWUsePrepareSkill;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCQueryServerSimple;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWBet;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWHistory;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWJoinServerHistory;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWPopup;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWPrepareAllianceScore;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWServerSimple;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWUserHistory;
import com.camelgames.doomsdayserver.raid.manager.AllianceRaidUserManager;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.ExpeditionWarPrepareService;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.activity.common.ExpeditionWarActivityConf;
import com.camelgames.doomsdayserver.service.activity.common.ExpeditionWarActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomService;
import com.camelgames.doomsdayserver.service.rank.Ranking;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldAllianceLockManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;

@RPCAnnotation
public class ExpeditionWarHandler {

    private void fillCommonReq(RequestContext context, CrossRequestMessage request) {
        ExpeditionWar war = ExpeditionWarService.instance.getCurrentWar();
        request.userId = context.getUser().getId();
        request.toServerId = war.getBattleServerId();
        request.fromServerId = ConstantConfig.server_id;
    }

    @RPCMethodAnnotation()
    public RPCEWJoin.Response ewJoin(RequestContext context, RPCEWJoin.Request request) {
        UserInfo user = context.getUser();
        MapNodeManager.getInstance().lockUser(user.getId());
        Assertion.isFalse(AlliBattleDataManager.instance.isJoinWar(user.getId()), RPCErrorType.ErrorLegendWarJoinLimit, "user %d cannot join expedition war", user.getId());
        Assertion.isFalse(AllianceRaidUserManager.instance.isJoinRaid(user.getId()), RPCErrorType.ErrorLegendWarJoinLimit, "user %d cannot join expedition war", user.getId());
        Assertion.isFalse(user.isJumpedCrossWar(), RPCErrorType.ErrorLegendWarJoinLimit, "user %d cannot join expedition war", user.getId());
        
        long serverOpenTime = GameUtility.getServerOpenTime();
        List<Integer> expeditionWarCityLeve = GlobalConf.instance.getExpeditionWarCityLevel();
        int cityLevelLimit = 0;
        int serverOpenDays = Time.getServerOpenDaysToNow(serverOpenTime);
        LoggerService.debug("serverOpenDays:{}",serverOpenDays);
        for(int i = 0;i<expeditionWarCityLeve.size();i +=2) {
        	if(serverOpenDays >= expeditionWarCityLeve.get(i)) {
        		cityLevelLimit = expeditionWarCityLeve.get(i+1);
        	}
        }
        
        Assertion.isTrue(CityService.instance.getCityLevel(user.getId())+1 >= cityLevelLimit, RPCErrorType.ErrorDataError, "user %d city level limit", user.getId());

        ExpeditionWar war = ExpeditionWarService.instance.getCurrentWar();
        Assertion.isTrue(war != null && war.inFight(), RPCErrorType.ErrorLegendWarJoinLimit, "user %d not have invalid expedition war", user.getId());

        Assertion.isFalse(WorldUserManager.getInstance().hasBattleTroop(user.getId()), RPCErrorType.ErrorDataError, "user %d has troop in battle, not allowed to recall", user.getId());
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d has no alliance", user.getId());

        MapNode city = MapNodeManager.getInstance().getMapNodeRead(user.getCityNodeId());
        for (Entry<Long, Long> ent : city.getDefendTroops().entrySet()) {
            TroopService.instance.sendBackMarch(ent.getValue(), ent.getKey(), MarchTimeType.Calc);
        }
        TroopService.instance.safeRemoveTroops(user.getId());

        request.enterData = ExpeditionWarService.instance.createEnterData(user);
        fillCommonReq(context, request);
        ExpeditionWarRouter.routeMsg(context, request);
        
        request.enterData.heros = "";
        request.enterData.equips = "";

        RPCEWJoin.Response resp = new RPCEWJoin.Response();
        resp.dropResp = true;
        return resp;
    }

    @RPCMethodAnnotation()
    public RPCEWLeave.Response ewLeave(RequestContext context, RPCEWLeave.Request request) {
        UserInfo user = context.getUser();
        ExpeditionWar war = ExpeditionWarService.instance.getCurrentWar();
        request.toServerId = war.getBattleServerId();
        request.fromServerId = ConstantConfig.server_id;
        request.userId = user.getId();
        ExpeditionWarRouter.routeMsg(context, request);

        RPCEWLeave.Response resp = new RPCEWLeave.Response();
        resp.dropResp = true;
        return resp;
    }

    @RPCMethodAnnotation()
    public void ewEnterWildMap(RequestContext context, RPCEWEnterWildMap.Request request) {
        UserInfo user = context.getUser();
        request.enterData = ExpeditionWarService.instance.createEnterData(user);
        fillCommonReq(context, request);
        ExpeditionWarRouter.routeMsg(context, request);
        request.enterData.heros = "";
        request.enterData.equips = "";
    }

    @RPCMethodAnnotation()
    public RPCEWQuery.Response ewQuery(RequestContext context, RPCEWQuery.Request request) {
        UserInfo user = context.getUser();
        JdbcDBTool dbTool = ExpeditionWarDbToolManager.instance.getReadDbTool();
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(user.getId());
        if (ext != null && ext.getExpeditionWarId() > 0) {
            boolean joinWar = false;
            List<Map> rows = dbTool.getList("select * from expedition_war_node_city where user_id=" + user.getId(), new Object[] {});
            for (Map row : rows) {
                long warId = ((Number) row.get("war_id")).longValue();
                if (warId > 0) {
                    joinWar = true;
                }
            }
            if (!joinWar) {
                ExpeditionWarService.instance.leaveWar(user.getId());
            }
        }
        RPCEWQuery.Response resp = new RPCEWQuery.Response();
        resp.displayType = ExpeditionWarDisplayType.Wait.id();
        long endTime = Time.nowLong();
        long now = Time.nowLong();
        ExpeditionWar war = ExpeditionWarService.instance.getCurrentWar();
        ExpeditionWar nextWeekWar = ExpeditionWarService.instance.getCurrentOrNextWar();
        if (war != null) {
            resp.warId = war.getId();
            String scoreName = "";
            String joinName = "";
            if (now < war.getFight1() - GlobalConf.instance.getExpeditionWarMatchTime() * Time.Second) {
                endTime = war.getFight1();
                resp.battleIdx = 1;
            } else if (now < war.getFight1()) {
                endTime = war.getFight1();
                resp.battleIdx = 1;
                scoreName = "score1";
                joinName = "fight1";
            } else if (now < war.getFight1End()) {
                resp.displayType = ExpeditionWarDisplayType.Fight.id();
                endTime = war.getFight1End();
                resp.battleIdx = 1;
                scoreName = "score1";
                joinName = "fight1";
            } else if (now < war.getFight2()) {
                endTime = war.getFight2();
                resp.battleIdx = 2;
                scoreName = "score2";
                joinName = "fight2";
            } else if (now < war.getFight2End()) {
                resp.displayType = ExpeditionWarDisplayType.Fight.id();
                endTime = war.getFight2End();
                resp.battleIdx = 2;
                scoreName = "score2";
                joinName = "fight2";
            } else if (now < war.getFight3()) {
                endTime = war.getFight3();
                resp.battleIdx = 3;
                scoreName = "score3";
                joinName = "fight3";
            } else if (now < war.getFight3End()) {
                resp.displayType = ExpeditionWarDisplayType.Fight.id();
                endTime = war.getFight3End();
                resp.battleIdx = 3;
                scoreName = "score3";
                joinName = "fight3";
            } else {
                resp.displayType = ExpeditionWarDisplayType.Finish.id();
                endTime = war.getEndShowTime();
                if (war.getWarType() == ExpeditionWarType.Finals) {
                    resp.winner = ExpeditionWarService.instance.createViewEWSvr(war.getWinServer());
                } else {
                    scoreName = "score3";
                    joinName = "fight3";
                }
            }
            resp.warType = war.getWarType().id();
            resp.seasonIdx = war.getSeasonIdx();
            long clientIdx = ExpeditionWarActivityManager.instance.getClientIdx(war.getActivityId());
            if (clientIdx > 0) {
                resp.seasonIdx = clientIdx;
            }
            int loopCount = 0;
            List<Map> warRows = dbTool.getList("select war_type,activity_id,loop_idx  from " + ExpeditionWar.EntryTableName +  " where activity_id =" + war.getActivityId() + " and war_type = "+war.getWarType().id(),
                    new Object[] {});
            for (Map row : warRows) {
            	int l = ((Number) row.get("loop_idx")).intValue();
                if(l  > loopCount){
                	loopCount = l;
                }
            }
            resp.loopCount = loopCount;
            
            if (! StringUtil.isNullOrTrimEmpty(scoreName)) {
                List<Map> scoreRows = dbTool.getList("select server_id, " + scoreName + " as score from " + ExpeditionWarFlagServer.EntryTableName + " where war_id=" + war.getId() + " and no_use=0",
                        new Object[] {});
                List<Map> joinRows = dbTool.getList("select server_id, count(1) as count from " + ExpeditionWarFlagUser.EntryTableName + " where war_id=" + war.getId() + " and " + joinName
                        + "=true group by server_id", new Object[] {});
                Map<Integer, Long> scoreMap = Maps.newHashMap();
                for (Map row : scoreRows) {
                    scoreMap.put(((Number) row.get("server_id")).intValue(), ((Number) row.get("score")).longValue());
                }
                Map<Integer, Integer> joinMap = Maps.newHashMap();
                for (Map row : joinRows) {
                    joinMap.put(((Number) row.get("server_id")).intValue(), ((Number) row.get("count")).intValue());
                }
                List<ViewEWServerSimple> battleSvrList = Lists.newArrayList();
                for (int svrId : scoreMap.keySet()) {
                	if(GSService.instance.isBattleSvrMerged(svrId))
                		continue;
                    ViewEWServerSimple view = ExpeditionWarService.instance.createViewEWSvr(svrId);
                    if (view != null) {
                        view.score = scoreMap.get(svrId);
                        view.joinUser = joinMap.containsKey(svrId) ? Math.min(joinMap.get(svrId), GlobalConf.instance.getExpeditionWarMaxPpl()) : 0;
                        battleSvrList.add(view);
                    }
                }
                Collections.sort(battleSvrList, new Comparator<ViewEWServerSimple>() {
                    @Override
                    public int compare(ViewEWServerSimple o1, ViewEWServerSimple o2) {
                        return Integer.compare(o1.id, o2.id);
                    }
                });
                resp.realmList = battleSvrList;
            }
            if (war.getWarType() == ExpeditionWarType.Semi || war.getWarType() == ExpeditionWarType.Finals) {
                if (war.getFight1() - GlobalConf.instance.getExpeditionWarMatchTime() * Time.Second <= now && now <= war.getFight1()) {
                    resp.canBet = 1;
                }
            }
            boolean showUserRank = false;
            if (war.inFight()) {
                showUserRank = true;
            }
            resp.loseWar = dbTool.getJdbcTemplate().queryForList("select server_id from " + ExpeditionWarFlagServer.EntryTableName + " where war_id=" + war.getId() + " and no_use=false",
                    Integer.class).contains(ConstantConfig.server_id) ? 0 : 1;
            if (now >= war.getFight1()) {
                List<Map> alliScoreList = dbTool.getList("select alliance_id, score1+score2+score3 as score from " + ExpeditionWarFlagAlliance.EntryTableName + " where war_id=" + war.getId()
                        + " order by score desc, alliance_id asc", new Object[] {});
                for (int idx = 0; idx < alliScoreList.size(); idx++) {
                    Map row = alliScoreList.get(idx);
                    long alliance_id = ((Number) row.get("alliance_id")).longValue();
                    long score = ((Number) row.get("score")).longValue();
                    if (alliance_id == user.getAllianceId()) {
                        resp.allianceScore = score;
                        resp.allianceRank = idx + 1;
                    }
                }
            }
            if (war.inFinishStage()) {
                List<Map> realmScoreList = dbTool.getList("select server_id, score1+score2+score3 as score from " + ExpeditionWarFlagServer.EntryTableName + " where war_id=" + war.getId()
                        + " order by score desc, server_id asc", new Object[] {});
                for (int idx = 0; idx < realmScoreList.size(); idx++) {
                    Map row = realmScoreList.get(idx);
                    int server_id = ((Number) row.get("server_id")).intValue();
                    long score = ((Number) row.get("score")).longValue();
                    if (server_id == ConstantConfig.server_id) {
                        resp.realmScore = score;
                        resp.realmRank = idx + 1;
                    }
                }
                showUserRank = true;
            }
            if (showUserRank) {
                List<Map> userScoreList = dbTool.getList("select user_id, greatest(score1, score2, score3) as score from " + ExpeditionWarFlagUser.EntryTableName + " where war_id=" + war.getId()
                        + " order by score desc, server_id asc", new Object[] {});
                for (int idx = 0; idx < userScoreList.size(); idx++) {
                    Map row = userScoreList.get(idx);
                    int user_id = ((Number) row.get("user_id")).intValue();
                    long score = ((Number) row.get("score")).longValue();
                    if (user_id == user.getId()) {
                        resp.userScore = score;
                        if (score > 0) {
                            resp.userRank = idx + 1;
                        }
                    }
                }
            }
        } else {
            if (nextWeekWar != null) {
                resp.warId = nextWeekWar.getId();
                resp.warType = nextWeekWar.getWarType().id();
                endTime = nextWeekWar.getFight1();
                int loopCount = 0;
                List<Map> warRows = dbTool.getList("select war_type,activity_id,loop_idx  from " + ExpeditionWar.EntryTableName +  " where activity_id =" + nextWeekWar.getActivityId() + " and war_type = "+nextWeekWar.getWarType().id(),
                        new Object[] {});
                for (Map row : warRows) {
                	int l = ((Number) row.get("loop_idx")).intValue();
                    if(l  > loopCount){
                    	loopCount = l;
                    }
                }
                resp.loopCount = loopCount;
                resp.loseWar = dbTool.getJdbcTemplate().queryForList("select server_id from " + ExpeditionWarFlagServer.EntryTableName + " where war_id=" + nextWeekWar.getId() + " and no_use=false",
                        Integer.class).contains(ConstantConfig.server_id) ? 0 : 1;
            }
        }
        LoggerService.debug("ewQuery war:{},nextWeekWar:{}",war == null? "0":war.getId(),nextWeekWar == null? "0":nextWeekWar.getId());
        // 判断弹窗逻辑
        if(war == null && nextWeekWar != null && (nextWeekWar.getWarType() == ExpeditionWarType.Semi || nextWeekWar.getWarType() == ExpeditionWarType.Finals) ) {//本周活动结束 下周活动
        	ViewEWPopup pop = new ViewEWPopup();
        	pop.seasonIndex = nextWeekWar.getSeasonIdx();
        	pop.type = nextWeekWar.getWarType().id();
        	pop.win = dbTool.getJdbcTemplate().queryForList("select server_id from " + ExpeditionWarFlagServer.EntryTableName + " where war_id=" + nextWeekWar.getId() + " and no_use=false",
                    Integer.class).contains(ConstantConfig.server_id) ? true : false;
        	LoggerService.debug("nextWeekWarId : {}",nextWeekWar.getId());
        	if(nextWeekWar.getWarType() == ExpeditionWarType.Semi) {
                List<Integer> topSvrs = ExpeditionWarService.instance.findTopSvrs(dbTool, "select server_id, sum(war_score) totalWarScore, sum(score1+score2+score3) totalScore from "
                        + ExpeditionWarFlagServer.EntryTableName + " where season_idx="
                        + nextWeekWar.getSeasonIdx() + " and war_type=" + ExpeditionWarType.Preseason.id() + " and activity_id="
                        + nextWeekWar.getActivityId() + " group by server_id order by totalWarScore desc, totalScore desc limit " + 100);

        		for(int i = 0; i < topSvrs.size(); i++) {
        			if(ConstantConfig.server_id == topSvrs.get(i)) {
        				pop.rank = i+1;
        				break;
        			}
        		}
        	}else if(nextWeekWar.getWarType() == ExpeditionWarType.Finals){
                List<Integer> topSvrs = ExpeditionWarService.instance.findTopSvrs(dbTool, "select server_id, sum(war_score) totalWarScore, sum(score1+score2+score3) totalScore from "
                        + ExpeditionWarFlagServer.EntryTableName
                        + " where season_idx=" + nextWeekWar.getSeasonIdx() + " and war_type=" + ExpeditionWarType.Semi.id()
                        + " and activity_id=" + nextWeekWar.getActivityId() + " and no_use=0 "
                        + " group by server_id order by totalWarScore desc, totalScore desc ");
        		for(int i = 0; i < topSvrs.size(); i++) {
        			if(ConstantConfig.server_id == topSvrs.get(i)) {
        				pop.rank = i+1;
        				break;
        			}
        		}
			}
        	
        	resp.pop = pop;
        }
        
        if(war != null && resp.displayType == ExpeditionWarDisplayType.Finish.id() && war.getLoopIdx() >= 3) {//如果本周有远征 那么要是第三场结束后才有弹板
        	ExpeditionWar next2WeekWar = ExpeditionWarService.instance.getNextWar();
        	if(war.getLoopIdx() == 5) {
                List<Integer> topSvrs = ExpeditionWarService.instance.findTopSvrs(dbTool, "select server_id, sum(war_score) totalWarScore, sum(score1+score2+score3) totalScore from "
                        + ExpeditionWarFlagServer.EntryTableName + " where season_idx=" + war.getSeasonIdx() + " and war_type="
                        + ExpeditionWarType.Finals.id() + " and activity_id=" + war.getActivityId() + " and no_use=0 "
                        + " group by server_id order by totalWarScore desc, totalScore desc ");
        		if(topSvrs.size() > 0 && topSvrs.get(0) == ConstantConfig.server_id) {
        			ViewEWPopup pop = new ViewEWPopup();
        			pop.type = 3;
        			
        			resp.pop = pop;
        		}
        		
        	}else if(next2WeekWar != null) {
        		ViewEWPopup pop = new ViewEWPopup();
            	pop.seasonIndex = war.getSeasonIdx();
            	
            	pop.win = dbTool.getJdbcTemplate().queryForList("select server_id from " + ExpeditionWarFlagServer.EntryTableName + " where war_id=" + next2WeekWar.getId() + " and no_use=false",
                        Integer.class).contains(ConstantConfig.server_id) ? true : false;
            	resp.loseWar = pop.win ? 0 : 1;
            	if(war.getLoopIdx() == 3) {
                    List<Integer> topSvrs = ExpeditionWarService.instance.findTopSvrs(dbTool, "select server_id, sum(war_score) totalWarScore, sum(score1+score2+score3) totalScore from "
                            + ExpeditionWarFlagServer.EntryTableName + " where season_idx=" + war.getSeasonIdx() + " and war_type="
                            + ExpeditionWarType.Preseason.id() + " and activity_id=" + war.getActivityId()
                            + " group by server_id order by totalWarScore desc, totalScore desc limit " + 100);

            		for(int i = 0; i < topSvrs.size(); i++) {
            			if(ConstantConfig.server_id == topSvrs.get(i)) {
            				pop.rank = i+1;
            				break;
            			}
            		}
            		pop.type = 1;//半决赛
            	}else if(war.getLoopIdx() == 4){
                    List<Integer> topSvrs = ExpeditionWarService.instance.findTopSvrs(dbTool, "select server_id, sum(war_score) totalWarScore, sum(score1+score2+score3) totalScore from "
                            + ExpeditionWarFlagServer.EntryTableName + " where season_idx=" + war.getSeasonIdx() + " and war_type="
                            + ExpeditionWarType.Semi.id() + " and activity_id=" + war.getActivityId() + " and no_use=0 "
                            + " group by server_id order by totalWarScore desc, totalScore desc ");

            		for(int i = 0; i < topSvrs.size(); i++) {
            			if(ConstantConfig.server_id == topSvrs.get(i)) {
            				pop.rank = i+1;
            				break;
            			}
            		}
            		pop.type = 2;
    			}
            	
            	resp.pop = pop;
        	}
        	
        }
        
        
        resp.timeLeft = (int) ((endTime - now) / Time.Second);
        resp.maxJoinUser = GlobalConf.instance.getExpeditionWarMaxPpl();
        return resp;
    }
    
    @RPCMethodAnnotation()
    public RPCEWQueryBattleScore.Response ewQueryBattleScore(RequestContext context, RPCEWQueryBattleScore.Request request) {
        List<ViewEWServerSimple> stage1 = null;
        List<ViewEWServerSimple> stage2 = null;
        List<ViewEWServerSimple> stage3 = null;

        long now = Time.nowLong();
        ExpeditionWar war = ExpeditionWarService.instance.getCurrentWar();
        if (war != null && now >= war.getFight1()) {
            JdbcDBTool dbTool = ExpeditionWarDbToolManager.instance.getReadDbTool();
            List<Map> scoreRows = dbTool.getList("select server_id, score1, score2, score3 from " + ExpeditionWarFlagServer.EntryTableName + " where war_id=" + war.getId() + " and no_use=0",
                    new Object[] {});
            List<Map> userList = dbTool.getList("select user_id, server_id, score1, score2, score3 from " + ExpeditionWarFlagUser.EntryTableName + " where war_id=" + war.getId(), new Object[] {});
            if (now >= war.getFight1()) {
                stage1 = createViewEWServerSimpleList("score1", scoreRows, userList);
            }
            if (now >= war.getFight2()) {
                stage2 = createViewEWServerSimpleList("score2", scoreRows, userList);
            }
            if (now >= war.getFight3()) {
                stage3 = createViewEWServerSimpleList("score3", scoreRows, userList);
            }
        }
        RPCEWQueryBattleScore.Response resp = new RPCEWQueryBattleScore.Response();
        resp.stage1 = stage1;
        resp.stage2 = stage2;
        resp.stage3 = stage3;
        return resp;
    }

    private List<ViewEWServerSimple> createViewEWServerSimpleList(String scoreName, List<Map> scoreRows, List<Map> userRows) {
        List<ViewEWServerSimple> list = Lists.newArrayList();
        for (Map scoreRow : scoreRows) {
            int svrId = ((Number) scoreRow.get("server_id")).intValue();
            ViewEWServerSimple view = ExpeditionWarService.instance.createViewEWSvr(svrId);
            if (view != null) {
                view.score = ((Number) scoreRow.get(scoreName)).longValue();
                for (Map userRow : userRows) {
                    int userSvr = ((Number) userRow.get("server_id")).intValue();
                    long userScore = ((Number) userRow.get(scoreName)).longValue();
                    if (userSvr == svrId && userScore > 0) {
                        view.joinUser += 1;
                    }
                }
                view.joinUser = Math.min(view.joinUser, GlobalConf.instance.getExpeditionWarMaxPpl());
                list.add(view);
            }
        }
        Collections.sort(list, new Comparator<ViewEWServerSimple>() {
            @Override
            public int compare(ViewEWServerSimple o1, ViewEWServerSimple o2) {
                return Integer.compare(o1.id, o2.id);
            }
        });
        return list;
    }

    @RPCMethodAnnotation()
    public RPCEWQuerySeasonJoinServers.Response ewQuerySeasonJoinServers(RequestContext context, RPCEWQuerySeasonJoinServers.Request request) {
        JdbcDBTool dbTool = ExpeditionWarDbToolManager.instance.getReadDbTool();
        ExpeditionWar war = ExpeditionWarService.instance.getCurrentOrNextWar();
        long seasonIndex = war.getSeasonIdx();
        List<ViewEWJoinServerHistory> hisList = Lists.newArrayList();
        String sql = "select * from " + ExpeditionWarFlagSeason.EntryTableName + " where server_id= " + ConstantConfig.server_id
                + " and season_idx = " + seasonIndex + " and activity_id = "+ war.getActivityId();
        List<ExpeditionWarFlagSeason> seasonFlags = dbTool.queryList(sql, ExpeditionWarFlagSeason.class, new Object[] {});
        List<Integer> finalWinServers = dbTool.getJdbcTemplate().queryForList("select win_server from " + ExpeditionWar.EntryTableName + " where war_type = 2 and season_idx = "+ war.getSeasonIdx(),Integer.class);
        for (ExpeditionWarFlagSeason seasonFlag : seasonFlags) {
            List<Long> warIds = dbTool.getJdbcTemplate().queryForList("select w.id from " + ExpeditionWar.EntryTableName + " w, " + ExpeditionWarFlagServer.EntryTableName
                    + " s where w.id=s.war_id "  + " and s.no_use=0 and w.activity_id=" + seasonFlag.getActivityId() + " and w.season_idx="
                    + seasonFlag.getSeasonIdx(), Long.class);
            if (!warIds.isEmpty()) {
                List<Map> warLoopItems = dbTool.getList(
                        "select w.id as wid, w.war_type as wt, w.activity_id as waid, w.loop_idx as wl, s.server_id as svr from "
                                + ExpeditionWar.EntryTableName + " w, " + ExpeditionWarFlagServer.EntryTableName + " s where w.id=s.war_id and s.no_use=0 and w.id in (" + GameUtility
                                        .convertListToString(warIds) + ")", new Object[] {});
                for (Map row : warLoopItems) {
                    int loopIdx = (int) (((Number) row.get("wl")).longValue());
                    int serverId = (int) (((Number) row.get("svr")).longValue());
                    ViewEWJoinServerHistory viewHis = new ViewEWJoinServerHistory();
                    viewHis.loopIdx = loopIdx;
                    viewHis.warType = ((Number) row.get("wt")).intValue();
                    viewHis.seasonIdx = seasonFlag.getSeasonIdx();
                    long actId = ((Number) row.get("waid")).longValue();
                    long clientIdx = ExpeditionWarActivityManager.instance.getClientIdx(actId);
                    if (clientIdx > 0) {
                        viewHis.seasonIdx = clientIdx;
                    }
                    ViewEWServerSimple viewSvr = ExpeditionWarService.instance.createViewEWSvr(serverId);
                    viewHis.ewServerSimple = viewSvr;
                    hisList.add(viewHis);
                }
                break;
            }
        }

        RPCEWQuerySeasonJoinServers.Response resp = new RPCEWQuerySeasonJoinServers.Response();
        resp.serverHistories = hisList;
        if(finalWinServers != null && finalWinServers.size() > 0) {
        	resp.finalWinServer = finalWinServers.get(0);
        }
        
        return resp;
    }
    
    @RPCMethodAnnotation()
    public RPCEWQueryHistory.Response ewQueryHistory(RequestContext context, RPCEWQueryHistory.Request request) {
        JdbcDBTool dbTool = ExpeditionWarDbToolManager.instance.getReadDbTool();
        Map<Integer, ViewEWHistory> hisMap = Maps.newHashMap();
        List<ExpeditionWarFlagSeason> seasonFlags = dbTool.queryList("select * from " + ExpeditionWarFlagSeason.EntryTableName + " where server_id=" + ConstantConfig.server_id
                + " order by season_idx desc", ExpeditionWarFlagSeason.class, new Object[] {});
        for (ExpeditionWarFlagSeason seasonFlag : seasonFlags) {
            List<Long> warIds = dbTool.getJdbcTemplate().queryForList("select w.id from " + ExpeditionWar.EntryTableName + " w, " + ExpeditionWarFlagServer.EntryTableName
                    + " s where w.id=s.war_id and s.server_id=" + ConstantConfig.server_id + " and s.no_use=0 and w.win_server>0 and w.activity_id=" + seasonFlag.getActivityId() + " and w.season_idx="
                    + seasonFlag.getSeasonIdx(), Long.class);
            if (!warIds.isEmpty()) {
                List<Map> warLoopItems = dbTool.getList(
                        "select w.id as wid, w.war_type as wt, w.activity_id as waid, w.loop_idx as wl, s.server_id as svr, war_score as min_score, s.score1+s.score2+s.score3 as max_score from "
                                + ExpeditionWar.EntryTableName + " w, " + ExpeditionWarFlagServer.EntryTableName + " s where w.id=s.war_id and s.no_use=0 and w.id in (" + GameUtility
                                        .convertListToString(warIds) + ")", new Object[] {});
                List<Map> joinUserItems = dbTool.getList("select loop_idx, server_id, count(1) as c from " + ExpeditionWarFlagUser.EntryTableName + " where war_id in (" + GameUtility
                        .convertListToString(warIds) + ") group by loop_idx, server_id", new Object[] {});

                for (Map row : warLoopItems) {
                    int loopIdx = (int) (((Number) row.get("wl")).longValue());

                    ViewEWHistory viewHis = hisMap.get(loopIdx);
                    if (viewHis == null) {
                        viewHis = new ViewEWHistory();
                        viewHis.loopIdx = loopIdx;
                        viewHis.warType = ((Number) row.get("wt")).intValue();
                        viewHis.seasonIdx = seasonFlag.getSeasonIdx();
                        long actId = ((Number) row.get("waid")).longValue();
                        long clientIdx = ExpeditionWarActivityManager.instance.getClientIdx(actId);
                        if (clientIdx > 0) {
                            viewHis.seasonIdx = clientIdx;
                        }
                        hisMap.put(loopIdx, viewHis);
                    }
                    int joinSvrId = ((Number) row.get("svr")).intValue();
                    ViewEWServerSimple viewSvr = ExpeditionWarService.instance.createViewEWSvr(joinSvrId);
                    if (viewSvr != null) {
                        viewSvr.score = ((Number) row.get("min_score")).longValue();
                        viewSvr.score2 = ((Number) row.get("max_score")).longValue();
                        for (Map joinUserRow : joinUserItems) {
                            int loopIdx2 = (int) (((Number) joinUserRow.get("loop_idx")).longValue());
                            int serverId2 = ((Number) joinUserRow.get("server_id")).intValue();
                            if (loopIdx2 - loopIdx == 0 && joinSvrId == serverId2) {
                                viewSvr.joinUser = Math.min(GlobalConf.instance.getExpeditionWarMaxPpl(), ((Number) joinUserRow.get("c")).intValue());
                            }
                        }
                        viewHis.s.add(viewSvr);
                    }
                    Collections.sort(viewHis.s, new Comparator<ViewEWServerSimple>() {
                        @Override
                        public int compare(ViewEWServerSimple o1, ViewEWServerSimple o2) {
                            return Integer.compare(o1.id, o2.id);
                        }
                    });
                }
                break;
            }
        }

        RPCEWQueryHistory.Response resp = new RPCEWQueryHistory.Response();
        resp.list = Lists.newArrayList(hisMap.values());
        Collections.sort(resp.list, new Comparator<ViewEWHistory>() {
            @Override
            public int compare(ViewEWHistory o1, ViewEWHistory o2) {
                return Integer.compare(o2.loopIdx, o1.loopIdx);
            }
        });
        return resp;
    }

    @RPCMethodAnnotation()
    public RPCEWDoBet.Response doBet(RequestContext context, RPCEWDoBet.Request request) {
        UserInfo user = context.getUser();
        request.mojoEnough = user.getMojoAndFreeMojo() >= request.betMojo;
        request.cityLevel = CityService.instance.getCityLevel(user.getId());
        fillCommonReq(context, request);
        ExpeditionWarRouter.routeMsg(context, request);

        RPCEWDoBet.Response resp = new RPCEWDoBet.Response();
        resp.dropResp = true;
        return resp;
    }

    @RPCMethodAnnotation()
    public RPCEWQueryBet.Response queryBet(RequestContext context, RPCEWQueryBet.Request request) {
        UserInfo user = context.getUser();

        int warType = 0;
        int timeLeft = 0;
        List<ViewEWBet> betViews = Lists.newArrayList();

        ExpeditionWar curWar = ExpeditionWarService.instance.getCurrentWar();
        long now = Time.nowLong();
        if (curWar != null && curWar.getWarType() != ExpeditionWarType.Preseason) {
            JdbcDBTool dbTool = ExpeditionWarDbToolManager.instance.getReadDbTool();
            List<ExpeditionWar> wars = dbTool.queryList("select * from " + ExpeditionWar.EntryTableName + " where season_idx=? and activity_id=? and war_type=?", ExpeditionWar.class, new Object[] {
                    curWar.getSeasonIdx(), curWar.getActivityId(), curWar.getWarType().id() });
            List<ExpeditionWarFlagServer> svrs = dbTool.queryList("select * from " + ExpeditionWarFlagServer.EntryTableName + " where season_idx=? and activity_id=? and war_type=? and no_use=0",
                    ExpeditionWarFlagServer.class, new Object[] { curWar.getSeasonIdx(), curWar.getActivityId(), curWar.getWarType().id() });
            List<ExpeditionWarBet> bets = Lists.newArrayList();
            if (!wars.isEmpty()) {
                List<Long> warIds = Lists.newArrayList();
                for (ExpeditionWar war : wars) {
                    warIds.add(war.getId());
                }
                bets = dbTool.queryList("select * from " + ExpeditionWarBet.EntryTableName + " where war_id in (" + GameUtility.convertListToString(warIds) + ") and user_id=" + user.getId(),
                        ExpeditionWarBet.class, new Object[] {});
            }

            List<Map> scoreList = dbTool.getList("select server_id, score1+score2+score3 as score from " + ExpeditionWarFlagServer.EntryTableName + " where season_idx=" + curWar.getSeasonIdx()
                    + " and war_type=" + curWar.getWarType().id(), new Object[] {});
            Map<Integer, Long> scoreMaps = Maps.newHashMap();
            for (Map row : scoreList) {
                int server_id = ((Number) row.get("server_id")).intValue();
                long score = ((Number) row.get("score")).longValue();
                scoreMaps.put(server_id, score);
            }

            if (!svrs.isEmpty()) { // 匹配完成
                for (ExpeditionWar war : wars) {
                    ViewEWBet viewBet = new ViewEWBet();
                    viewBet.warId = war.getId();
                    for (ExpeditionWarFlagServer svr : svrs) {
                        if (svr.getWarId() == war.getId()) {
                            ViewEWServerSimple viewSvr = ExpeditionWarService.instance.createViewEWSvr(svr.getServerId());
                            if (viewSvr != null) {
                                viewSvr.betMojo = 0;
                                viewSvr.score = scoreMaps.containsKey(svr.getServerId()) ? scoreMaps.get(svr.getServerId()) : 0;
                                for (ExpeditionWarBet bet : bets) {
                                    if (bet.getWarId() == war.getId() && bet.getBetServer() == svr.getServerId() && bet.getUserId() == user.getId()) {
                                        viewSvr.betMojo = bet.getBetMojo();
                                    }
                                }
                                viewBet.realmList.add(viewSvr);
                            }
                        }
                    }
                    Collections.sort(viewBet.realmList, new Comparator<ViewEWServerSimple>() {
                        @Override
                        public int compare(ViewEWServerSimple o1, ViewEWServerSimple o2) {
                            return Integer.compare(o1.id, o2.id);
                        }
                    });
                    betViews.add(viewBet);
                }
                timeLeft = Math.max(0, (int) ((curWar.getFight1() - GlobalConf.instance.getExpeditionWarBetTime() * Time.Second - now) / Time.Second));
            }
        }
        Collections.sort(betViews, new Comparator<ViewEWBet>() {
            @Override
            public int compare(ViewEWBet arg0, ViewEWBet arg1) {
                return Long.compare(arg0.warId, arg1.warId);
            }
        });
        RPCEWQueryBet.Response resp = new RPCEWQueryBet.Response();
        resp.warType = warType;
        resp.timeLeft = timeLeft;
        resp.bets = betViews;
        return resp;
    }

    @RPCMethodAnnotation()
    public RPCEWQueryReward.Response ewQueryReward(RequestContext context, RPCEWQueryReward.Request request) {
        RPCEWQueryReward.Response resp = new RPCEWQueryReward.Response();
        for (int idx = 0; idx < ConfigManager.getInstance().getExpeditionUserBattleRewardConfList().size(); idx++) {
            ExpeditionWarRewardConf conf = ConfigManager.getInstance().getExpeditionUserBattleRewardConfList().get(idx);
            AllianceBossRankRewardConf view = conf.toView();
            if (idx == ConfigManager.getInstance().getExpeditionUserBattleRewardConfList().size() - 1) {
                view.setEndRank(view.getRank());
            }
            resp.rw1.add(view);
        }
        Collections.sort(resp.rw1, new Comparator<AllianceBossRankRewardConf>() {
            @Override
            public int compare(AllianceBossRankRewardConf arg0, AllianceBossRankRewardConf arg1) {
                return Integer.compare(arg1.getEndRank(), arg0.getEndRank());
            }
        });
        for (ExpeditionWarRewardConf conf : ConfigManager.getInstance().getExpeditionAlliLoopRewardConfList()) {
            resp.rw2.add(conf.toView());
            resp.c2 = Math.max(resp.c2, conf.getMax());
        }
        for (ExpeditionWarRewardConf conf : ConfigManager.getInstance().getExpeditionRealmLoopRewardConfList()) {
            resp.rw3.add(conf.toView());
        }
        for (ExpeditionWarRewardConf conf : ConfigManager.getInstance().getExpeditionUserSeasonRewardConfList()) {
            resp.rw4.add(conf.toView());
            resp.c1 = Math.max(resp.c1, conf.getMax());
        }
        for (ExpeditionWarRewardConf conf : ConfigManager.getInstance().getExpeditionRealmSeasonRewardConfList()) {
            resp.rw5.add(conf.toView());
        }
        for (ExpeditionSuitConf conf : ConfigManager.getInstance().getExpeditionSuitConfMap().values()) {
            resp.suits.add(conf.getGid());
        }
        return resp;
    }

    @RPCMethodAnnotation()
    public RPCEWAddWallHp.Response ewAddWallHp(RequestContext context, RPCEWAddWallHp.Request request) {
        request.warId = ExpeditionWarService.instance.getCurrentWar().getId();
        fillCommonReq(context, request);
        ExpeditionWarRouter.routeMsg(context, request);

        RPCEWAddWallHp.Response resp = new RPCEWAddWallHp.Response();
        resp.dropResp = true;
        return resp;
    }

    @RPCMethodAnnotation()
    public RPCEWSpeedUpHospital.Response ewSpeedUpHospital(RequestContext context, RPCEWSpeedUpHospital.Request request) {
        UserInfo user = context.getUser();
        request.currentMojo = user.getMojoAndFreeMojo();
        List<Integer> speedUpItems = request.speedUpItems;
        List<Integer> currentCounts = Lists.newArrayList();
        if (speedUpItems != null && speedUpItems.size() % 3 == 0) {
            for (int i = 0; i < speedUpItems.size(); i += 3) {
                ItemInfo item = ItemService.instance.getItem(user.getId(), speedUpItems.get(i), speedUpItems.get(i + 1));
                if (item == null) {
                    currentCounts.add(0);
                } else {
                    currentCounts.add(item.getCount());
                }
            }
        }
        request.currentCounts = currentCounts;
        fillCommonReq(context, request);
        ExpeditionWarRouter.routeMsg(context, request);
        RPCEWSpeedUpHospital.Response resp = new RPCEWSpeedUpHospital.Response();
        resp.dropResp = true;
        return resp;
    }

    @RPCMethodAnnotation()
    public RPCEWHealHospital.Response ewHealHospital(RequestContext context, RPCEWHealHospital.Request request) {
        UserInfo user = context.getUser();
        Map<Integer, Integer> treatment = GameUtility.convertIntListToMap(request.soldiers);
        List<BuildingProduction> prods = Lists.newArrayList();
        for (Entry<Integer, Integer> ent : treatment.entrySet()) {
            prods.add(new BuildingProduction(ent.getKey(), ent.getValue()));
        }
        request.useTime = AllianceHospitalManager.calcHealCost(user, prods);
        request.costs = Lists.newArrayList();
        request.totalMojo = user.getMojoAndFreeMojo();
        fillCommonReq(context, request);
        ExpeditionWarRouter.routeMsg(context, request);

        RPCEWHealHospital.Response resp = new RPCEWHealHospital.Response();
        resp.dropResp = true;
        return resp;
    }

    @RPCMethodAnnotation()
    public RPCEWUpdateStar.Response ewUpdateStar(RequestContext context, RPCEWUpdateStar.Request request) {
        UserInfo user = context.getUser();
        request.currentKing = KingdomService.instance.isCurrentKing(user.getId());
        ExpeditionWarRouter.routeToMinSvr(user, request);

        RPCEWUpdateStar.Response resp = new RPCEWUpdateStar.Response();
        resp.dropResp = true;
        return resp;
    }

    /**
     * 1:初赛, 2:半决赛, 3:决赛 4.个人 5.历史-王国 6.历史-个人 7.本轮战斗-王国 8.本轮战斗-联盟 9.本轮战斗-个人
     */
    @RPCMethodAnnotation()
    public RPCEWTotalRankBoard.Response ewTotalRankBoard(RequestContext context, RPCEWTotalRankBoard.Request request) {
        UserInfo user = context.getUser();
        JdbcDBTool dbTool = ExpeditionWarDbToolManager.instance.getReadDbTool();
        int currentRank = -1;
        long currentShowScore = 0;
        ViewEWServerSimple lastWinner = null;
        List<ViewEWServerSimple> list012 = Lists.newArrayList();
        List<ViewUserSimple> list3 = Lists.newArrayList();
        List<ViewEWHistory> list4 = Lists.newArrayList();
        List<ViewEWUserHistory> list5 = Lists.newArrayList();
        List<ViewEWServerSimple> list6 = Lists.newArrayList();
        List<ViewAlliance> list7 = Lists.newArrayList();
        List<ViewUserSimple> list8 = Lists.newArrayList();

        List<Map> seasonIdxRows = dbTool.getList("select w.season_idx, w.activity_id from " + ExpeditionWar.EntryTableName + " w, " + ExpeditionWarFlagSeason.EntryTableName
                + " s where w.season_idx=s.season_idx and w.activity_id=s.activity_id and s.server_id=" + ConstantConfig.server_id + " and w.start_time<=" + Time.nowLong()
                + "  order by start_time desc limit 1", new Object[] {});
        if (seasonIdxRows.size() > 0) {
            Map seasonIdxRow = seasonIdxRows.get(0);
            long lastSeasonIdx = ((Number) seasonIdxRow.get("season_idx")).longValue();
            long activityId = ((Number) seasonIdxRow.get("activity_id")).longValue();
            // 查询上个赛季最强王国
            List<ExpeditionWar> oldWinners = dbTool.queryList("select w.* from " + ExpeditionWar.EntryTableName + " w, " + ExpeditionWarFlagSeason.EntryTableName
                    + " s where w.season_idx=s.season_idx and w.activity_id=s.activity_id and w.war_type=" + ExpeditionWarType.Finals.id() + " and w.win_server>0 and s.server_id="
                    + ConstantConfig.server_id + " order by start_time desc limit 1", ExpeditionWar.class, new Object[] {});
            if (oldWinners.size() == 1) {
                ExpeditionWar lastWar = oldWinners.get(0);
                lastWinner = ExpeditionWarService.instance.createViewEWSvr(lastWar.getWinServer());
                if (lastWinner != null) {
                    ExpeditionWarActivityConf lastConf = ExpeditionWarActivityManager.instance.getActById(lastWar.getActivityId());
                    if (lastConf != null) {
                        lastWinner.minSvr = lastConf.getExpeditionServer(false);
                        lastWinner.maxSvr = lastConf.getExpeditionServer(true);
                    } else {
                        int starId = ExpeditionStarManager.getStarId(lastWinner.id);
                        lastWinner.minSvr = ExpeditionStarManager.getStarMinServer(starId);
                        lastWinner.maxSvr = ExpeditionStarManager.getStarMaxServer(starId);
                    }
                }
            }
            if (request.rankType == 1 || request.rankType == 2 || request.rankType == 3) {
                List<Integer> warTypes = Lists.newArrayList();
                if (request.rankType == 1) {
                    warTypes.add(ExpeditionWarType.Preseason.id());
                    warTypes.add(ExpeditionWarType.Semi.id());
                    warTypes.add(ExpeditionWarType.Finals.id());
                } else if (request.rankType == 2) {
                    warTypes.add(ExpeditionWarType.Semi.id());
                } else if (request.rankType == 3) {
                    warTypes.add(ExpeditionWarType.Finals.id());
                }
                String sql = "select server_id as svr, sum(war_score) as min_score, sum(score1+score2+score3) as max_score from " + ExpeditionWarFlagServer.EntryTableName + " where activity_id="
                        + activityId + " and season_idx = " + lastSeasonIdx + " and war_type in (" + GameUtility.convertListToString(warTypes) + ") and no_use=false group by svr order by min_score desc, max_score desc, svr desc";
                List<Map> scoreList = dbTool.getList(sql, new Object[] {});
                for (int idx = 0; idx < scoreList.size(); idx++) {
                    Map row = scoreList.get(idx);
                    int server_id = ((Number) row.get("svr")).intValue();
                    long score = ((Number) row.get("min_score")).longValue();
                    long score2 = ((Number) row.get("max_score")).longValue();
                    if (score + score2 == 0) {
                        continue;
                    }
                    ViewEWServerSimple view = ExpeditionWarService.instance.createViewEWSvr(server_id);
                    if (view != null) {
                        view.score = score;
                        view.score2 = score2;
                        list012.add(view);
                        if (server_id == ConstantConfig.server_id) {
                            currentRank = idx + 1;
                        }
                    }
                }
            } else if (request.rankType == 5) {
                List<Map> seasonSvrList = dbTool.getList("select season_idx, max(server_id) as m1, min(server_id) as m2 from " + ExpeditionWarFlagSeason.EntryTableName + " group by season_idx",
                        new Object[] {});
                List<Long> finishedActIdxs = dbTool.getJdbcTemplate().queryForList("select activity_id from " + ExpeditionWar.EntryTableName + " where win_server>0 and war_type="
                        + ExpeditionWarType.Finals.id(), Long.class);
                TreeMap<Long, Long> seasonActMaps = new TreeMap<>();
                List<Map> tempRows = dbTool.getList("select season_idx, activity_id from " + ExpeditionWarFlagSeason.EntryTableName + " where server_id=" + ConstantConfig.server_id
                        + " order by season_idx desc", new Object[] {});
                for (Map tempRow : tempRows) {
                    seasonActMaps.put(((Number) tempRow.get("season_idx")).longValue(), ((Number) tempRow.get("activity_id")).longValue());
                }
                for (Entry<Long, Long> ent : seasonActMaps.entrySet()) {
                    long tempSeason = ent.getKey();
                    long tempAct = ent.getValue();
                    if (!finishedActIdxs.contains(tempAct)) {
                        continue;
                    }
                    List<Map> rows = dbTool.getList("select server_id, war_score as min_score, score1+score2+score3 as max_score from " + ExpeditionWarFlagServer.EntryTableName + " where war_type="
                            + ExpeditionWarType.Finals.id() + " and no_use=false and season_idx=" + tempSeason + " order by min_score desc, max_score desc limit 4", new Object[] {});
                    if (rows.isEmpty()) {
                        continue;
                    }
                    ViewEWHistory viewHistory = new ViewEWHistory();
                    viewHistory.seasonIdx = tempSeason;
                    if (ExpeditionWarActivityManager.instance.getClientIdx(tempAct) > 0) {
                        viewHistory.seasonIdx = ExpeditionWarActivityManager.instance.getClientIdx(tempAct);
                    }
                    ExpeditionWarActivityConf lastConf = ExpeditionWarActivityManager.instance.getActById(tempAct);
                    if (lastConf != null) {
                        viewHistory.minSvr = lastConf.getExpeditionServer(false);
                        viewHistory.maxSvr = lastConf.getExpeditionServer(true);
                    }
                    for (Map row : rows) {
                        ViewEWServerSimple view = ExpeditionWarService.instance.createViewEWSvr(((Number) row.get("server_id")).intValue());
                        if (view != null) {
                            view.score = ((Number) row.get("min_score")).longValue();
                            view.score2 = ((Number) row.get("max_score")).longValue();
                            viewHistory.s.add(view);
                        }
                    }
                    for (Map row : seasonSvrList) {
                        if (((Number) row.get("season_idx")).longValue() == tempSeason) {
                            viewHistory.maxSvr = ((Number) row.get("m1")).intValue();
                            viewHistory.minSvr = ((Number) row.get("m2")).intValue();
                        }
                    }
                    list4.add(viewHistory);
                }
            } else if (request.rankType == 6) {
            	List<Map> seasonSvrList = dbTool.getList("select season_idx, max(server_id) as m1, min(server_id) as m2 from " + ExpeditionWarFlagSeason.EntryTableName + " group by season_idx",
                        new Object[] {});
                TreeMap<Long, Long> seasonActMaps = new TreeMap<>();
                List<Map> tempRows = dbTool.getList("select season_idx, activity_id from " + ExpeditionWarFlagSeason.EntryTableName + " where server_id=" + ConstantConfig.server_id
                        + " order by season_idx desc", new Object[] {});
                for (Map tempRow : tempRows) {
                    seasonActMaps.put(((Number) tempRow.get("season_idx")).longValue(), ((Number) tempRow.get("activity_id")).longValue());
                }
                Set<Long> allianceIds = Sets.newHashSet(0l);
                Map<Long, List<Map>> seasonScoreMap = Maps.newLinkedHashMap();
                for (Entry<Long, Long> ent : seasonActMaps.entrySet()) {
                    long tempSeason = ent.getKey();
                    long tempAct = ent.getValue();
                    List<Map> scoreRowList = dbTool.getList(
                            "select f.user_id as id, u.name, u.language as ulan , u.power as up, u.alliance_id, u.sys_icon, u.cus_icon, u.server_id, f.score1+f.score2+f.score3 as score from "
                                    + ExpeditionWarFlagUser.EntryTableName + " f ," + ExpeditionUserInfo.EntryTableName + " u where f.season_idx=" + tempSeason + " and activity_id=" + tempAct
                                    + " and f.user_id=u.id and f.war_type=" + ExpeditionWarType.Finals.id() + " order by score desc limit 10", new Object[] {});
                    for (Map scoreRow : scoreRowList) {
                        allianceIds.add(((Number) scoreRow.get("alliance_id")).longValue());
                    }
                    seasonScoreMap.put(tempSeason, scoreRowList);
                }
                List<Map> alliRowList = dbTool.getList("select id, name as fn, short_name as sn, flag, custom_flag, custom_flag_effect from " + ExpeditionAlliInfo.EntryTableName + " where id in ("
                        + GameUtility.convertListToString(allianceIds) + ")", new Object[] {});
                List<Long> finishActivityIds = dbTool.getJdbcTemplate().queryForList("select activity_id from " + ExpeditionWar.EntryTableName + " where win_server>0 and war_type="
                        + ExpeditionWarType.Finals.id(), Long.class);
                for (Entry<Long, Long> ent : seasonActMaps.entrySet()) {
                    long tempSeason = ent.getKey();
                    long tempAct = ent.getValue();
                    if (!finishActivityIds.contains(tempAct)) {
                        continue;
                    }
                    List<Map> resultMap = seasonScoreMap.get(tempSeason);
                    if (resultMap.isEmpty()) {
                        continue;
                    }
                    ViewEWUserHistory viewHistory = new ViewEWUserHistory();
                    viewHistory.seasonIdx = tempSeason;
                    if (ExpeditionWarActivityManager.instance.getClientIdx(tempAct) > 0) {
                        viewHistory.seasonIdx = ExpeditionWarActivityManager.instance.getClientIdx(tempAct);
                    }
                    for (Map row : seasonSvrList) {
                        if (((Number) row.get("season_idx")).longValue() == tempSeason) {
                            viewHistory.maxSvr = ((Number) row.get("m1")).intValue();
                            viewHistory.minSvr = ((Number) row.get("m2")).intValue();
                        }
                    }
                    viewHistory.rank = -1;
                    for (int idx = 0; idx < resultMap.size(); idx++) {
                        Map resultItem = resultMap.get(idx);
                        long id = ((Number) resultItem.get("id")).longValue();

                        ViewUserSimple view = new ViewUserSimple();
                        view.id = id;
                        view.name = resultItem.get("name").toString();
                        view.language = ((Number) resultItem.get("ulan")).intValue();
                        view.power = (int) ((Number) resultItem.get("up")).longValue();
                        view.icon = ((Number) resultItem.get("sys_icon")).longValue();
                        view.customIcon = ((Number) resultItem.get("cus_icon")).longValue();
                        view.serverId = ((Number) resultItem.get("server_id")).intValue();
                        view.commnRankScore = ((Number) resultItem.get("score")).longValue();
                        view.commonRankIndex = idx + 1;

                        long alliance_id = ((Number) resultItem.get("alliance_id")).longValue();
                        view.allianceId = alliance_id;
                        if (alliance_id > 0) {
                            for (Map alliRow : alliRowList) {
                                long aid = ((Number) alliRow.get("id")).longValue();
                                if (aid == alliance_id) {
                                    view.allianceFullName = alliRow.get("fn").toString();
                                    view.allianceShortName = alliRow.get("sn").toString();

                                    String flag = alliRow.get("flag").toString();
                                    long custom_flag = ((Number) alliRow.get("custom_flag")).longValue();
                                    int custom_flag_effect = ((Number) alliRow.get("custom_flag_effect")).intValue();
                                    view.allianceFlag = AllianceService.instance.getFlag(flag, custom_flag, custom_flag_effect);
                                    break;
                                }
                            }
                        }
                        viewHistory.userList.add(view);
                        if (id == user.getId()) {
                            viewHistory.rank = idx + 1;
                        }
                    }
                    if (viewHistory.rank == -1) {
                        List<Long> templist = dbTool.getJdbcTemplate().queryForList("select score1+score2+score3 score from " + ExpeditionWarFlagUser.EntryTableName + " where user_id=" + user.getId()
                                + " and season_idx=" + tempSeason + " and activity_id=" + tempAct + " and war_type=" + ExpeditionWarType.Finals.id(), Long.class);
                        long currentScore = templist.isEmpty() ? 0 : templist.get(0);
                        viewHistory.rank = dbTool.getJdbcTemplate().queryForInt("select count(1)+1 from " + ExpeditionWarFlagUser.EntryTableName + " where season_idx=" + tempSeason
                                + " and activity_id=" + tempAct + " and war_type=" + ExpeditionWarType.Finals.id() + " and score1+score2+score3>" + currentScore);
                    }
                    list5.add(viewHistory);
                }
            }
        }
        {
            if (request.rankType == 4) {
                List<ExpeditionWarFlagSeason> sortedSeasons = dbTool.queryList("select * from " + ExpeditionWarFlagSeason.EntryTableName + " where server_id=" + ConstantConfig.server_id
                        + " order by season_idx desc", ExpeditionWarFlagSeason.class, new Object[] {});
                if (!sortedSeasons.isEmpty()) {
                    ExpeditionWarFlagSeason lastSeason = sortedSeasons.get(0);
                    List<Map> scoreRowList = dbTool.getList(
                            "select u.id, u.name, u.language as ulan , u.power as up, u.alliance_id, u.sys_icon, u.cus_icon, u.server_id, max(greatest(f.score1, f.score2, f.score3)) as score from "
                                    + ExpeditionWarFlagUser.EntryTableName + " f , " + ExpeditionUserInfo.EntryTableName + " u where f.season_idx=" + lastSeason.getSeasonIdx() + " and activity_id="
                                    + lastSeason.getActivityId() + " and f.user_id=u.id group by u.id order by score desc, id limit 100", new Object[] {});
                    Set<Long> allianceIds = Sets.newHashSet(0l);
                    for (Map scoreRow : scoreRowList) {
                        allianceIds.add(((Number) scoreRow.get("alliance_id")).longValue());
                    }
                    List<Map> alliRowList = dbTool.getList("select id, name as fn, short_name as sn, flag, custom_flag, custom_flag_effect from " + ExpeditionAlliInfo.EntryTableName + " where id in ("
                            + GameUtility.convertListToString(allianceIds) + ")", new Object[] {});

                    int rank = 1;
                    for (Map scoreRow : scoreRowList) {
                        long id = ((Number) scoreRow.get("id")).longValue();

                        ViewUserSimple view = new ViewUserSimple();
                        view.id = id;
                        view.name = scoreRow.get("name").toString();
                        view.language = ((Number) scoreRow.get("ulan")).intValue();
                        view.power = (int) ((Number) scoreRow.get("up")).longValue();
                        view.icon = ((Number) scoreRow.get("sys_icon")).longValue();
                        view.customIcon = ((Number) scoreRow.get("cus_icon")).longValue();
                        view.serverId = ((Number) scoreRow.get("server_id")).intValue();
                        view.commnRankScore = ((Number) scoreRow.get("score")).longValue();
                        view.commonRankIndex = rank;

                        long alliance_id = ((Number) scoreRow.get("alliance_id")).longValue();
                        view.allianceId = alliance_id;
                        if (alliance_id > 0) {
                            for (Map alliRow : alliRowList) {
                                long aid = ((Number) alliRow.get("id")).longValue();
                                if (aid == alliance_id) {
                                    view.allianceFullName = alliRow.get("fn").toString();
                                    view.allianceShortName = alliRow.get("sn").toString();

                                    String flag = alliRow.get("flag").toString();
                                    long custom_flag = ((Number) alliRow.get("custom_flag")).longValue();
                                    int custom_flag_effect = ((Number) alliRow.get("custom_flag_effect")).intValue();
                                    view.allianceFlag = AllianceService.instance.getFlag(flag, custom_flag, custom_flag_effect);
                                    break;
                                }
                            }
                        }
                        list3.add(view);
                        if (id == user.getId()) {
                            currentRank = rank;
                            currentShowScore = view.commnRankScore;
                        }
                        rank += 1;
                    }
                    if (currentRank == -1) {
                        long currentScore = 0;
                        List<Map> rows = dbTool.getList("select score1,score2,score3 from " + ExpeditionWarFlagUser.EntryTableName + " where user_id=? and season_idx=? and activity_id=?",
                                new Object[] { user.getId(), lastSeason.getSeasonIdx(), lastSeason.getActivityId() });
                        for (Map row : rows) {
                            currentScore = Math.max(currentScore, ((Number) row.get("score1")).longValue());
                            currentScore = Math.max(currentScore, ((Number) row.get("score2")).longValue());
                            currentScore = Math.max(currentScore, ((Number) row.get("score3")).longValue());
                        }
                        if (currentScore > 0) {
                            currentRank = dbTool.getJdbcTemplate().queryForInt("select count(1)+1 from (select user_id, max(greatest(score1,score2,score3)) score from "
                                    + ExpeditionWarFlagUser.EntryTableName + " where season_idx=" + lastSeason.getSeasonIdx() + " and activity_id=" + lastSeason.getActivityId()
                                    + " group by user_id) b where b.score>" + currentScore + " or (b.score = " + currentScore + " and b.user_id < "+ user.getId() + ")");
                        }
                        currentShowScore = currentScore;
                    }
                }
            }
        }

        ExpeditionWar currentWar = ExpeditionWarService.instance.getCurrentWar();
        if (currentWar != null) {
            if (request.rankType == 7) {
                if (!Strings.isNullOrEmpty(currentWar.getScoreName())) {
                    List<Map> scoreList = dbTool.getList("select server_id, " + currentWar.getScoreName() + " as score from " + ExpeditionWarFlagServer.EntryTableName + " where war_id=" + currentWar
                            .getId() + " and no_use=false order by score desc , server_id asc", new Object[] {});
                    for (int idx = 0; idx < scoreList.size(); idx++) {
                        Map row = scoreList.get(idx);
                        int server_id = ((Number) row.get("server_id")).intValue();
                        long score = ((Number) row.get("score")).longValue();
                        ViewEWServerSimple view = ExpeditionWarService.instance.createViewEWSvr(server_id);
                        if (view != null) {
                            view.score = score;
                            list6.add(view);
                            if (server_id == ConstantConfig.server_id) {
                                currentRank = idx + 1;
                            }
                        }
                    }
                }
            }
            if (request.rankType == 8) {
                if (!Strings.isNullOrEmpty(currentWar.getScoreName())) {
                    List<Map> scoreRowList = dbTool.getList("select f.alliance_id, a.server_id, a.name as fn, a.short_name as sn, a.language as alan,a.flag,a.custom_flag,a.custom_flag_effect, f."
                            + currentWar.getScoreName() + " as score from " + ExpeditionWarFlagAlliance.EntryTableName + " f, " + ExpeditionAlliInfo.EntryTableName + " a where f.war_id=" + currentWar
                                    .getId() + " and f.alliance_id=a.id order by score desc limit 100", new Object[] {});
                    int rank = 1;
                    for (Map scoreRow : scoreRowList) {
                        ViewAlliance view = new ViewAlliance();
                        view.id = ((Number) scoreRow.get("alliance_id")).longValue();
                        view.name = scoreRow.get("fn").toString();
                        view.shortName = scoreRow.get("sn").toString();
                        String flag = scoreRow.get("flag").toString();
                        long custom_flag = ((Number) scoreRow.get("custom_flag")).longValue();
                        int custom_flag_effect = ((Number) scoreRow.get("custom_flag_effect")).intValue();
                        view.flag = AllianceService.instance.getFlag(flag, custom_flag, custom_flag_effect);
                        view.commnRankScore = ((Number) scoreRow.get("score")).longValue();
                        view.commonRankIndex = rank;
                        if (view.id == user.getAllianceId()) {
                            currentRank = rank;
                        }
                        view.serverId = ((Number) scoreRow.get("server_id")).intValue();
                        list7.add(view);
                        rank += 1;
                    }
                }
            }
            if (request.rankType == 9) {
                if (!Strings.isNullOrEmpty(currentWar.getScoreName())) {
                    List<Map> scoreRowList = dbTool.getList("select u.id, u.name, u.language as ulan , u.power as up, u.alliance_id, u.sys_icon, u.cus_icon, u.server_id, " + currentWar.getScoreName()
                            + " as score from " + ExpeditionWarFlagUser.EntryTableName + " f ," + ExpeditionUserInfo.EntryTableName + " u where f.war_id=" + currentWar.getId()
                            + " and f.user_id=u.id order by score desc, id limit 100", new Object[] {});
                    Set<Long> allianceIds = Sets.newHashSet(0l);
                    for (Map row : scoreRowList) {
                        allianceIds.add(((Number) row.get("alliance_id")).longValue());
                    }
                    List<Map> alliRowList = dbTool.getList("select id, name as fn, short_name as sn, flag, custom_flag, custom_flag_effect from " + ExpeditionAlliInfo.EntryTableName + " where id in ("
                            + GameUtility.convertListToString(allianceIds) + ")", new Object[] {});

                    int rank = 1;
                    for (Map scoreRow : scoreRowList) {
                        long id = ((Number) scoreRow.get("id")).longValue();

                        ViewUserSimple view = new ViewUserSimple();
                        view.id = id;
                        view.name = scoreRow.get("name").toString();
                        view.language = ((Number) scoreRow.get("ulan")).intValue();
                        view.power = (int) ((Number) scoreRow.get("up")).longValue();
                        view.icon = ((Number) scoreRow.get("sys_icon")).longValue();
                        view.customIcon = ((Number) scoreRow.get("cus_icon")).longValue();
                        view.serverId = ((Number) scoreRow.get("server_id")).intValue();
                        view.commnRankScore = ((Number) scoreRow.get("score")).longValue();
                        view.commonRankIndex = rank;

                        long alliance_id = ((Number) scoreRow.get("alliance_id")).longValue();
                        view.allianceId = alliance_id;
                        if (alliance_id > 0) {
                            for (Map alliRow : alliRowList) {
                                long aid = ((Number) alliRow.get("id")).longValue();
                                if (aid == alliance_id) {
                                    view.allianceFullName = alliRow.get("fn").toString();
                                    view.allianceShortName = alliRow.get("sn").toString();

                                    String flag = alliRow.get("flag").toString();
                                    long custom_flag = ((Number) alliRow.get("custom_flag")).longValue();
                                    int custom_flag_effect = ((Number) alliRow.get("custom_flag_effect")).intValue();
                                    view.allianceFlag = AllianceService.instance.getFlag(flag, custom_flag, custom_flag_effect);
                                    break;
                                }
                            }
                        }
                        list8.add(view);
                        if (id == user.getId()) {
                            currentRank = rank;
                            currentShowScore = view.commnRankScore;
                        }
                        rank += 1;
                    }
                    if (currentRank == -1) {
                        int currentScore = dbTool.getJdbcTemplate().queryForInt("select " + currentWar.getScoreName() + " score from " + ExpeditionWarFlagUser.EntryTableName + " where user_id=" + user
                                .getId() + " and war_id=" + currentWar.getId());
                        currentRank = dbTool.getJdbcTemplate().queryForInt("select count(1)+1 from (select user_id, " + currentWar.getScoreName() + " score from "
                                + ExpeditionWarFlagUser.EntryTableName + " where war_id=" + currentWar.getId() + ") b where b.score>" + currentScore + " or (b.score = " + currentScore + " and b.user_id < " + user.getId() + ")");
                        currentShowScore = currentScore;
                    }
                }
            }
        }

        RPCEWTotalRankBoard.Response resp = new RPCEWTotalRankBoard.Response();
        resp.currentRank = currentRank;
        resp.currentScore = currentShowScore;
        if (lastWinner != null) {
            resp.lastWinner = lastWinner;
        }
        resp.list012 = list012;
        resp.list3 = list3;
        resp.list4 = list4;
        resp.list5 = list5;
        resp.list6 = list6;
        resp.list7 = list7;
        resp.list8 = list8;
        return resp;
    }

    @RPCMethodAnnotation()
    public RPCEWQueryNode.Response ewQueryNode(RequestContext context, RPCEWQueryNode.Request request) {
        request.expeditionWarId = ExpeditionWarService.instance.getCurrentWar().getId();
        fillCommonReq(context, request);
        ExpeditionWarRouter.routeMsg(context, request);

        RPCEWQueryNode.Response resp = new RPCEWQueryNode.Response();
        resp.dropResp = true;
        return resp;
    }

    @RPCMethodAnnotation()
    public RPCQueryServerSimple.Response queryServerSimple(RequestContext context, RPCQueryServerSimple.Request request) {
        RPCQueryServerSimple.Response resp = new RPCQueryServerSimple.Response();
        resp.viewServer = ExpeditionWarService.instance.createViewEWSvr(request.serverId);;
        return resp;
    }

    @RPCMethodAnnotation()
    public RPCEWHornorOp.Response ewHornorOp(RequestContext context, RPCEWHornorOp.Request request) {
        JdbcDBTool dbTool = ExpeditionWarDbToolManager.instance.getReadDbTool();
        List<ViewEWHistory> list2 = Lists.newArrayList();
        List<ViewEWUserHistory> list3 = Lists.newArrayList();
        
        List<ViewEWHistory> list4 = Lists.newArrayList();
        List<ViewEWUserHistory> list5 = Lists.newArrayList();
        
        int serverId = ConstantConfig.server_id;
        
        long lastSeasonIdx = 0;
        //服务器排名
        List<Map> activitySvrList = dbTool.getList("select season_idx,activity_id, max(server_id) as m1, min(server_id) as m2 from " + ExpeditionWarFlagSeason.EntryTableName + " group by season_idx",
                new Object[] {});
        List<Long> myWorldSeasons = Lists.newArrayList();
        Map<Long, Long> seasonActMap = Maps.newHashMap();
        for (Map row : activitySvrList) {
            if (serverId <= ((Number) row.get("m1")).intValue() && serverId >= ((Number) row.get("m2")).intValue()) {
            	long season = ((Number) row.get("season_idx")).longValue();
            	long actId = ((Number) row.get("activity_id")).longValue();
            	myWorldSeasons.add(season);
            	seasonActMap.put(season, actId);
            }
        }
        
        List<Long> finishedSeasonIdxs = dbTool.getJdbcTemplate().queryForList("select season_idx from " + ExpeditionWar.EntryTableName + " where win_server>0 and war_type="
                + ExpeditionWarType.Finals.id(), Long.class);
        for (Long tempSeason : myWorldSeasons) {
            if (!finishedSeasonIdxs.contains(tempSeason)) {
                continue;
            }
            lastSeasonIdx = tempSeason;
            List<Map> rows = dbTool.getList("select server_id, war_score as min_score, score1+score2+score3 as max_score from " + ExpeditionWarFlagServer.EntryTableName + " where war_type="
                    + ExpeditionWarType.Finals.id() + " and no_use=false and season_idx=" + tempSeason + " order by min_score desc, max_score desc limit 4", new Object[] {});
            if (rows.isEmpty()) {
                continue;
            }
            ViewEWHistory viewHistory = new ViewEWHistory();
            viewHistory.seasonIdx = tempSeason;
            for (Map row : rows) {
                ViewEWServerSimple view = ExpeditionWarService.instance.createViewEWSvr(((Number) row.get("server_id")).intValue());
                if (view != null) {
                    view.score = ((Number) row.get("min_score")).longValue();
                    view.score2 = ((Number) row.get("max_score")).longValue();
                    viewHistory.s.add(view);
                }
            }
            for (Map row : activitySvrList) {
                if (((Number) row.get("season_idx")).longValue() == tempSeason) {
                    viewHistory.maxSvr = ((Number) row.get("m1")).intValue();
                    viewHistory.minSvr = ((Number) row.get("m2")).intValue();
                }
            }
            list2.add(viewHistory);
        }
        /**
         * 取不到其他服的活动数据,所以无法得到clientSeasonIdx,只能按照从低到高排序,从第一届开始
         */
        Collections.sort(list2, new Comparator<ViewEWHistory>() {
            @Override
            public int compare(ViewEWHistory arg0, ViewEWHistory arg1) {
                return Long.compare(arg0.seasonIdx, arg1.seasonIdx);
            }
        });
        long clientIdx = 1;
        for (ViewEWHistory t : list2) {
            t.seasonIdx = clientIdx;
            clientIdx += 1;
        }
        
        
        // 玩家个人排名 

        Set<Long> allianceIds = Sets.newHashSet(0l);
        Map<Long, List<Map>> seasonScoreMap = Maps.newLinkedHashMap();
        for (Long tempSeason : myWorldSeasons) {
            if (!finishedSeasonIdxs.contains(tempSeason)) {
                continue;
            }
            List<Map> scoreRowList = dbTool.getList(
                    "select f.user_id as id, u.name, u.language as ulan , u.power as up, u.alliance_id, u.sys_icon, u.cus_icon, u.icon_box, u.server_id, max(greatest(f.score1, f.score2, f.score3)) as score from "
                            + ExpeditionWarFlagUser.EntryTableName + " f ," + ExpeditionUserInfo.EntryTableName + " u where f.season_idx=" + tempSeason 
                            + " and f.user_id=u.id group by id order by score desc, id asc limit 10", new Object[] {});
            for (Map scoreRow : scoreRowList) {
                allianceIds.add(((Number) scoreRow.get("alliance_id")).longValue());
            }
            seasonScoreMap.put(tempSeason, scoreRowList);
        }
        List<Map> alliRowList = dbTool.getList("select id, name as fn, short_name as sn, flag, custom_flag, custom_flag_effect from " + ExpeditionAlliInfo.EntryTableName + " where id in ("
                + GameUtility.convertListToString(allianceIds) + ")", new Object[] {});
        for (Long tempSeason : myWorldSeasons) {
            if (!finishedSeasonIdxs.contains(tempSeason)) {
                continue;
            }
            List<Map> resultMap = seasonScoreMap.get(tempSeason);
            if (resultMap.isEmpty()) {
                continue;
            }
            ViewEWUserHistory viewHistory = new ViewEWUserHistory();
            viewHistory.seasonIdx = tempSeason;
            viewHistory.rank = -1;
            for (Map row : activitySvrList) {
                if (((Number) row.get("season_idx")).longValue() == tempSeason) {
                    viewHistory.maxSvr = ((Number) row.get("m1")).intValue();
                    viewHistory.minSvr = ((Number) row.get("m2")).intValue();
                }
            }
            for (int idx = 0; idx < resultMap.size(); idx++) {
                Map resultItem = resultMap.get(idx);
                long id = ((Number) resultItem.get("id")).longValue();

                ViewUserSimple view = new ViewUserSimple();
                view.id = id;
                view.name = resultItem.get("name").toString();
                view.language = ((Number) resultItem.get("ulan")).intValue();
                view.power = (int) ((Number) resultItem.get("up")).longValue();
                view.icon = ((Number) resultItem.get("sys_icon")).longValue();
                view.customIcon = ((Number) resultItem.get("cus_icon")).longValue();
                view.iconBox = ((Number) resultItem.get("icon_box")).intValue();
                view.serverId = ((Number) resultItem.get("server_id")).intValue();
                view.commnRankScore = ((Number) resultItem.get("score")).longValue();
                view.commonRankIndex = idx + 1;

                long alliance_id = ((Number) resultItem.get("alliance_id")).longValue();
                view.allianceId = alliance_id;
                if (alliance_id > 0) {
                    for (Map alliRow : alliRowList) {
                        long aid = ((Number) alliRow.get("id")).longValue();
                        if (aid == alliance_id) {
                            view.allianceFullName = alliRow.get("fn").toString();
                            view.allianceShortName = alliRow.get("sn").toString();

                            String flag = alliRow.get("flag").toString();
                            long custom_flag = ((Number) alliRow.get("custom_flag")).longValue();
                            int custom_flag_effect = ((Number) alliRow.get("custom_flag_effect")).intValue();
                            view.allianceFlag = AllianceService.instance.getFlag(flag, custom_flag, custom_flag_effect);
                            break;
                        }
                    }
                }
                viewHistory.userList.add(view);
            }
            list3.add(viewHistory);
        }
        /**
         * 取不到其他服的活动数据,所以无法得到clientSeasonIdx,只能按照从低到高排序,从第一届开始
         */
        Collections.sort(list3, new Comparator<ViewEWUserHistory>() {
            @Override
            public int compare(ViewEWUserHistory arg0, ViewEWUserHistory arg1) {
                return Long.compare(arg0.seasonIdx, arg1.seasonIdx);
            }
        });
        long clientIdx1 = 1;
        for (ViewEWUserHistory t : list3) {
            t.seasonIdx = clientIdx1;
            clientIdx1 += 1;
        }
        
        
        ///////////////////////////////取其他服数据
        LoggerService.debug("lastSeasonIdx is :{}",lastSeasonIdx);
        if(seasonActMap.size() > 0 && lastSeasonIdx > 0) {
        	long lastGroupActId = seasonActMap.get(lastSeasonIdx);
        	//同一期活动其他组
        	List<Long> otherFinishSeasonIdxs = dbTool.getJdbcTemplate().queryForList("select season_idx from " + ExpeditionWar.EntryTableName + " where win_server>0 and war_type="
                 + ExpeditionWarType.Finals.id() + " and activity_id = " + lastGroupActId + " and season_idx <> " + lastSeasonIdx, Long.class);
        	
        	 Set<Long> allianceIds1 = Sets.newHashSet(0l);
             Map<Long, List<Map>> seasonScoreMap1 = Maps.newLinkedHashMap();
        	
        	for(long tempSeason : otherFinishSeasonIdxs) {
        		//服务器排名
        		List<Map> rows = dbTool.getList("select server_id, war_score as min_score, score1+score2+score3 as max_score from " + ExpeditionWarFlagServer.EntryTableName + " where war_type="
                        + ExpeditionWarType.Finals.id() + " and no_use=false and season_idx=" + tempSeason + " order by min_score desc, max_score desc limit 4", new Object[] {});
                if (rows.isEmpty()) {
                    continue;
                }
                ViewEWHistory viewHistory = new ViewEWHistory();
                viewHistory.seasonIdx = tempSeason;
                for (Map row : rows) {
                    ViewEWServerSimple view = ExpeditionWarService.instance.createViewEWSvr(((Number) row.get("server_id")).intValue());
                    if (view != null) {
                        view.score = ((Number) row.get("min_score")).longValue();
                        view.score2 = ((Number) row.get("max_score")).longValue();
                        viewHistory.s.add(view);
                    }
                }
                for (Map row : activitySvrList) {
                    if (((Number) row.get("season_idx")).longValue() == tempSeason) {
                        viewHistory.maxSvr = ((Number) row.get("m1")).intValue();
                        viewHistory.minSvr = ((Number) row.get("m2")).intValue();
                    }
                }
                list4.add(viewHistory);
                
                // 个人排名
                
                
               
                List<Map> scoreRowList = dbTool.getList(
                        "select f.user_id as id, u.name, u.language as ulan , u.power as up, u.alliance_id, u.sys_icon, u.cus_icon, u.icon_box, u.server_id, max(greatest(f.score1, f.score2, f.score3)) as score from "
                                + ExpeditionWarFlagUser.EntryTableName + " f ," + ExpeditionUserInfo.EntryTableName + " u where f.season_idx=" + tempSeason 
                                + " and f.user_id=u.id group by id order by score desc, id asc limit 10", new Object[] {});
                for (Map scoreRow : scoreRowList) {
                    allianceIds1.add(((Number) scoreRow.get("alliance_id")).longValue());
                }
                seasonScoreMap1.put(tempSeason, scoreRowList);
                
                
                
        	}
        	
        	
        	List<Map> alliRowList1 = dbTool.getList("select id, name as fn, short_name as sn, flag, custom_flag, custom_flag_effect from " + ExpeditionAlliInfo.EntryTableName + " where id in ("
                    + GameUtility.convertListToString(allianceIds1) + ")", new Object[] {});
            for (Long tempSeason : otherFinishSeasonIdxs) {
                List<Map> resultMap = seasonScoreMap1.get(tempSeason);
                if (resultMap.isEmpty()) {
                    continue;
                }
                ViewEWUserHistory viewHistory = new ViewEWUserHistory();
                viewHistory.seasonIdx = tempSeason;
                viewHistory.rank = -1;
                for (Map row : activitySvrList) {
                    if (((Number) row.get("season_idx")).longValue() == tempSeason) {
                        viewHistory.maxSvr = ((Number) row.get("m1")).intValue();
                        viewHistory.minSvr = ((Number) row.get("m2")).intValue();
                    }
                }
                for (int idx = 0; idx < resultMap.size(); idx++) {
                    Map resultItem = resultMap.get(idx);
                    long id = ((Number) resultItem.get("id")).longValue();

                    ViewUserSimple view = new ViewUserSimple();
                    view.id = id;
                    view.name = resultItem.get("name").toString();
                    view.language = ((Number) resultItem.get("ulan")).intValue();
                    view.power = (int) ((Number) resultItem.get("up")).longValue();
                    view.icon = ((Number) resultItem.get("sys_icon")).longValue();
                    view.customIcon = ((Number) resultItem.get("cus_icon")).longValue();
                    view.iconBox = ((Number) resultItem.get("icon_box")).intValue();
                    view.serverId = ((Number) resultItem.get("server_id")).intValue();
                    view.commnRankScore = ((Number) resultItem.get("score")).longValue();
                    view.commonRankIndex = idx + 1;

                    long alliance_id = ((Number) resultItem.get("alliance_id")).longValue();
                    view.allianceId = alliance_id;
                    if (alliance_id > 0) {
                        for (Map alliRow : alliRowList1) {
                            long aid = ((Number) alliRow.get("id")).longValue();
                            if (aid == alliance_id) {
                                view.allianceFullName = alliRow.get("fn").toString();
                                view.allianceShortName = alliRow.get("sn").toString();

                                String flag = alliRow.get("flag").toString();
                                long custom_flag = ((Number) alliRow.get("custom_flag")).longValue();
                                int custom_flag_effect = ((Number) alliRow.get("custom_flag_effect")).intValue();
                                view.allianceFlag = AllianceService.instance.getFlag(flag, custom_flag, custom_flag_effect);
                                break;
                            }
                        }
                    }
                    viewHistory.userList.add(view);
                }
                list5.add(viewHistory);
            }
        }

        RPCEWHornorOp.Response resp = new RPCEWHornorOp.Response();
        resp.list2 = list2;
        resp.list3 = list3;
        resp.list4 = list4;
        resp.list5 = list5;
        return resp;
    }

    @RPCMethodAnnotation()
    public RPCEWTitleSuit.Response ewTitleSuit(RequestContext context, RPCEWTitleSuit.Request request) {
        RPCEWTitleSuit.Response resp = new RPCEWTitleSuit.Response();
        for (ExpeditionSuitConf conf : ConfigManager.getInstance().getExpeditionSuitConfMap().values()) {
            resp.list.add(conf.getGid());
        }
        return resp;
    }

    @RPCMethodAnnotation
    public RPCEWTakePrepareReward.Response ewTakePrepareReward(RequestContext context, RPCEWTakePrepareReward.Request request) {
        UserInfo user = context.getUser();
        ExpeditionWar war = ExpeditionWarService.instance.getCurrentWar();
        Assertion.isTrue(Objects.nonNull(war), RPCErrorType.ErrorDataError, "expedition war is null.");
        ExpeditionWarActivityConf conf = ExpeditionWarActivityManager.instance.getActById(war.getActivityId());
        Assertion.isTrue(Objects.nonNull(conf) && conf.isPrepareValid(war.getFight1()), RPCErrorType.ErrorDataError, "expedition %d prepare not open.", war.getId());
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "expedition prepare user %d take reward has no alliance.", user.getId());
        RPCEWTakePrepareReward.Response resp = new RPCEWTakePrepareReward.Response();
        if (Objects.nonNull(request.taskId)) {
            ExpeditionWarPrepareGameUser gameUser = ExpeditionWarPrepareService.instance.getExpeditionWarUser(user.getId(), war.getId());
            Integer status = gameUser.getStatus().get(request.taskId);
            Assertion.isTrue(Objects.nonNull(status) && status.equals(GameEnums.ActivityTaskStatus.finished.id()),
                    RPCErrorType.ErrorDataError, "user reward prepare task status error");
            boolean excludePrepareScore = ExpeditionWarPrepareService.instance.excludeUserPrepareScoreReward(user.getId(), user.getAllianceId(), conf.getGroupOneJoinAllianceTime());
            List<Reward> rewards = conf.getPrepareTaskReward(request.taskId, excludePrepareScore);
            RewardService.getInstance().giveRewards(user, rewards);
            gameUser.getStatus().put(request.taskId, GameEnums.ActivityTaskStatus.rewarded.id());
            if (conf.isAddScorePaidTask(request.taskId)) {
                WorldAllianceLockManager.getInstance().lockAlliance(user.getAllianceId());
                ExpeditionWarPrepareGameAlliance alliance = ExpeditionWarPrepareService.instance.getExpeditionWarAlliance(user.getAllianceId(), war.getId());
                if (Objects.isNull(alliance)) {
                    alliance = ExpeditionWarPrepareService.instance.createPrepareAlliance(user.getAllianceId(), war);
                }
                alliance.addPayUser(user.getId());
                ExpeditionWarPrepareService.instance.updateEntryObject(alliance);
            }
            ExpeditionWarPrepareService.instance.updateEntryObject(gameUser);
            CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
            resp.showReward = rewards;
        }
        resp.prepare = ExpeditionWarPrepareService.instance.getUserViewPrepare(user, conf, war);
        if (Objects.nonNull(request.taskId)) {
            int prepareAllianceLevel = resp.prepare.currentLevel;
            for (ViewEWPrepareAllianceScore allianceScore : resp.prepare.allianceScores) {
                if (allianceScore.prepareLevel == prepareAllianceLevel) {
                    RPCEWUsePrepareSkill.Request skillRequest = new RPCEWUsePrepareSkill.Request();
                    skillRequest.allianceId = user.getAllianceId();
                    skillRequest.warId = war.getId();
                    skillRequest.buffType = GameEnums.ExpeditionSyncBuffType.PrepareAllianceBuff.id();
                    skillRequest.prepareLevel = allianceScore.prepareLevel;
                    skillRequest.prepareBuff = allianceScore.prepareBuff;
                    skillRequest.expireTime = conf.getPrepareBuffExpireTime(war.getFight1());
                    skillRequest.userIds = ExpeditionWarPrepareService.instance.getOnlineAllianceMembers(user.getAllianceId());
                    fillCommonReq(context, skillRequest);
                    ExpeditionWarSyncPrepareAllianceEvent event = new ExpeditionWarSyncPrepareAllianceEvent(3 * Time.Second, user.getId(), skillRequest);
                    if (ScheduleEventManager.instance.hasFuture(event.getId())) {
                        ScheduleEventManager.instance.submit(event);
                        LoggerService.debug("submit ew sync prepare event. userId: {}", user.getId());
                    } else {
                        LoggerService.debug("duplicate ew sync prepare event. userId: {}", user.getId());
                    }
                }
            }
        }
        return resp;
    }

    @RPCMethodAnnotation
    public RPCEWQueryPrepareContributionRank.Response ewQueryContributionRank(RequestContext context, RPCEWQueryPrepareContributionRank.Request request) {
        UserInfo user = context.getUser();
        ExpeditionWar war = ExpeditionWarService.instance.getCurrentWar();
        Assertion.isTrue(Objects.nonNull(war), RPCErrorType.ErrorDataError, "expedition war is null.");
        ExpeditionWarActivityConf conf = ExpeditionWarActivityManager.instance.getActById(war.getActivityId());
        Assertion.isTrue(Objects.nonNull(conf) && conf.isPrepareValid(war.getFight1()), RPCErrorType.ErrorDataError, "expedition %d prepare not open.", war.getId());
        ExpeditionWarPrepareGameAlliance alliance = ExpeditionWarPrepareService.instance.getExpeditionWarAlliance(user.getAllianceId(), war.getId());
        Ranking ranking = ExpeditionWarPrepareService.instance.getAllianceRankData(alliance);
        RPCEWQueryPrepareContributionRank.Response response = new RPCEWQueryPrepareContributionRank.Response();
        response.viewRank = ExpeditionWarPrepareService.instance.queryUserPrepareRank(user.getId(), war.getId(), ranking, alliance);
        int payUserNumber = Objects.nonNull(alliance) ? alliance.getPayUser().size() : 0;
        response.addRate = payUserNumber * conf.getScoreAddRate();
        return response;
    }

    @RPCMethodAnnotation
    public RPCEWThumbPrepareContribution.Response ewThumbPrepareContribution(RequestContext context, RPCEWThumbPrepareContribution.Request request) {
        UserInfo user = context.getUser();
        ExpeditionWar war = ExpeditionWarService.instance.getCurrentWar();
        Assertion.isTrue(Objects.nonNull(war), RPCErrorType.ErrorDataError, "expedition war is null.");
        ExpeditionWarActivityConf conf = ExpeditionWarActivityManager.instance.getActById(war.getActivityId());
        Assertion.isTrue(Objects.nonNull(conf) && conf.isPrepareValid(war.getFight1()), RPCErrorType.ErrorDataError, "expedition %d prepare not open.", war.getId());
        ExpeditionWarPrepareGameAlliance gameAlliance = ExpeditionWarPrepareService.instance.getExpeditionWarAlliance(user.getAllianceId(), war.getId());
        Assertion.notNull(gameAlliance, RPCErrorType.ErrorDataError, "user has no game alliance data");
        Assertion.isTrue(gameAlliance.getDonateUser().containsKey(request.thumbUserId), RPCErrorType.ErrorDataError, "user can not thumb user %d", request.thumbUserId);
        RPCEWThumbPrepareContribution.Response response = new RPCEWThumbPrepareContribution.Response();
        ExpeditionWarPrepareGameUser gameUser = ExpeditionWarPrepareService.instance.getExpeditionWarUser(user.getId(), war.getId());
        if (Objects.isNull(gameUser)) {
            gameUser = ExpeditionWarPrepareService.instance.createPrepareUser(user.getId(), war, conf);
        }
        Assertion.isTrue(!gameUser.getThumbUser().contains(request.thumbUserId), RPCErrorType.ErrorDataError, "user %d has already thumb user $d.", user.getId(), request.thumbUserId);
        response.thumbNumbers = ExpeditionWarPrepareService.instance.processThumb(request.thumbUserId, user.getAllianceId(), gameUser, war);
        return response;
    }

    @RPCMethodAnnotation
    public RPCEWUsePrepareSkill.Response ewUsePrepareSkill(RequestContext context, RPCEWUsePrepareSkill.Request request) {
        UserInfo user = context.getUser();
        ExpeditionWar war = ExpeditionWarService.instance.getCurrentWar();
        Assertion.isTrue(Objects.nonNull(war) && war.inFight(), RPCErrorType.ErrorDataError, "expedition war is null.");
        ExpeditionWarActivityConf conf = ExpeditionWarActivityManager.instance.getActById(war.getActivityId());
        Assertion.isTrue(Objects.nonNull(conf) && conf.isPrepareValid(war.getFight1()), RPCErrorType.ErrorDataError, "expedition %d prepare not open.", war.getId());
        AllianceMember allianceMember = AllianceService.instance.getAllianceMember(user.getAllianceId(), user.getId());
        Assertion.isTrue(Objects.nonNull(allianceMember) && allianceMember.getRank() >= ConstantConfig.alliance_member_rank4, RPCErrorType.ErrorDataError, "user %d can not use prepareSkill.", user.getId());
        WorldAllianceLockManager.getInstance().lockAlliance(user.getAllianceId());
        ExpeditionWarPrepareGameAlliance gameAlliance = ExpeditionWarPrepareService.instance.getExpeditionWarAlliance(allianceMember.getAllianceId(), war.getId());
        Assertion.notNull(gameAlliance, RPCErrorType.ErrorDataError, "user has no game alliance data");
        ExpeditionWarActivityConf.PrepareAllianceConf allianceConf = ExpeditionWarPrepareService.instance.getPrepareAllianceConf(gameAlliance.getScore(), conf);
        Assertion.notNull(allianceConf, RPCErrorType.ErrorDataError, "alliance score conf not exist.");
        Assertion.isTrue(allianceConf.getPrepareSkill().get(0).equals(request.skillGid) && allianceConf.getPrepareSkill().get(1) > gameAlliance.getSkillUseTime(war.getWarStatus()), RPCErrorType.ErrorDataError, "alliance %d can not use expedition war prepare skill.no left time.", user.getAllianceId());
        Assertion.isTrue(Time.nowLong() > gameAlliance.getSkillNextExpireTime(), RPCErrorType.ErrorDataError, "duplicate use expedition prepare alliance skill.");
        fillCommonReq(context, request);
        ExpeditionWarPrepareService.instance.useExpeditionPrepareAllianceSkill(request, user.getId(), user.getName(), allianceMember.getAllianceId(), war.getId(), request.skillGid, war.getWarStatus(), gameAlliance);
        RPCEWUsePrepareSkill.Response response = new RPCEWUsePrepareSkill.Response();
        response.dropResp = true;
        return response;
    }

}
