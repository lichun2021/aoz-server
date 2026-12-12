package com.camelgames.doomsdayserver.rpc.impl;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.Assertion;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.doomsdayserver.AllianceHospitalManager;
import com.camelgames.doomsdayserver.FrequentMessageLimit;
import com.camelgames.doomsdayserver.GameEnums.GameCountryFlag;
import com.camelgames.doomsdayserver.GameEnums.LegendWarStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.MarchTimeType;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.BuildingProduction;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.LegendWarKillConfManager;
import com.camelgames.doomsdayserver.configs.STWarRewardConf;
import com.camelgames.doomsdayserver.cross.AlliBattleDataManager;
import com.camelgames.doomsdayserver.legendwar.LegendService;
import com.camelgames.doomsdayserver.legendwar.LegendWarDbToolManager;
import com.camelgames.doomsdayserver.legendwar.LegendWarRouter;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.legendwar.bean.LegendAlliInfo;
import com.camelgames.doomsdayserver.legendwar.bean.LegendServerInfo;
import com.camelgames.doomsdayserver.legendwar.bean.LegendUserInfo;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWar;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWarFlagAlliance;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWarFlagServer;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWarFlagUser;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWAddWallHp;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWEnterWildMap;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWHealHospital;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWJoin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWLeave;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWQuery;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWQueryBattleScore;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWQueryHistory;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWQueryReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWQueryRule;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWQueryTask;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWRankBoard;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWRewardTask;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWSpeedUpHospital;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWTotalRankBoard;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWBattleScore;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewServerSimple;
import com.camelgames.doomsdayserver.raid.manager.AllianceRaidUserManager;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

@RPCAnnotation
public class LegendWarHandler {

    private void fillCommonReq(RequestContext context, CrossRequestMessage request) {
        LegendWar war = LegendWarService.instance.getCurrentWar();
        request.userId = context.getUser().getId();
        request.toServerId = war.getBattleServerId();
        request.fromServerId = ConstantConfig.server_id;
    }

    @RPCMethodAnnotation()
    public RPCLWQuery.Response lwQuery(RequestContext context, RPCLWQuery.Request request) {
        UserInfo user = context.getUser();
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(user.getId());
        if (ext != null && ext.getLegendWarId() > 0) {
            boolean joinWar = false;
            List<Map> rows = LegendWarDbToolManager.instance.getReadDbTool().getList("select * from legend_war_node_city where user_id=" + user.getId(), new Object[] {});
            for (Map row : rows) {
                long warId = ((Number) row.get("war_id")).longValue();
                if (warId > 0) {
                    joinWar = true;
                }
            }
            if (!joinWar) {
                LegendWarService.instance.leaveWar(user.getId());
            }
        }
        RPCLWQuery.Response resp = new RPCLWQuery.Response();
        resp.legendWarStatus = LegendWarService.instance.getLWStatus(context.getUser().getId());
        long serverOpenTime = GameUtility.getServerOpenTime();
        List<Integer> legendWarCityLeve = GlobalConf.instance.getLegendWarCityLevel();
        int cityLevelLimit = 0;
        if(Time.nowLong() - serverOpenTime> legendWarCityLeve.get(0)*Time.Day) {
        	cityLevelLimit = legendWarCityLeve.get(1);
        }else if(Time.nowLong()-serverOpenTime > legendWarCityLeve.get(2)*Time.Day) {
        	cityLevelLimit = legendWarCityLeve.get(3);
        }else if(Time.nowLong()-serverOpenTime > legendWarCityLeve.get(4)*Time.Day) {
        	cityLevelLimit = legendWarCityLeve.get(5);
        }
        resp.cityLevelLimit = cityLevelLimit;
        
        return resp;
    }

    @RPCMethodAnnotation()
    public RPCLWJoin.Response lwJoin(RequestContext context, RPCLWJoin.Request request) {
        UserInfo user = context.getUser();
        MapNodeManager.getInstance().lockUser(user.getId());
        Assertion.isFalse(AlliBattleDataManager.instance.isJoinWar(user.getId()), RPCErrorType.ErrorLegendWarJoinLimit, "user %d cannot join legend war", user.getId());
        Assertion.isFalse(AllianceRaidUserManager.instance.isJoinRaid(user.getId()), RPCErrorType.ErrorLegendWarJoinLimit, "user %d cannot join legend war", user.getId());
        Assertion.isFalse(user.isJumpedCrossWar(), RPCErrorType.ErrorLegendWarJoinLimit, "user %d cannot join legend war", user.getId());
        FrequentMessageLimit.instance.checkFreq(user.getId(), "RPCLWJoin");
        Assertion.isFalse(WorldUserManager.getInstance().hasBattleTroop(user.getId()), RPCErrorType.ErrorDataError, "user %d has troop in battle, not allowed to recall", user.getId());

        MapNode city = MapNodeManager.getInstance().getMapNodeRead(user.getCityNodeId());
        for (Entry<Long, Long> ent : city.getDefendTroops().entrySet()) {
            TroopService.instance.sendBackMarch(ent.getValue(), ent.getKey(), MarchTimeType.Calc);
        }
        TroopService.instance.safeRemoveTroops(user.getId());

        LegendWar war = LegendWarService.instance.getCurrentWar();
        boolean freeJoin = LegendService.instance.isFreeJoin(war.getId(), user.getId());
        if (!freeJoin) {
            Assertion.isTrue(ItemService.instance.hasEnoughItem(user.getId(), GlobalType.itemLWTicket.id(), 0, 1), RPCErrorType.ErrorDataError, "user %d legend war ticker not enough", user.getId());
        }

        request.enterData = LegendWarService.instance.createEnterData(user);
        fillCommonReq(context, request);
        LegendWarRouter.routeMsg(context, request);
        
        

        RPCLWJoin.Response resp = new RPCLWJoin.Response();
        resp.dropResp = true;
        return resp;
    }

    @RPCMethodAnnotation()
    public RPCLWLeave.Response lwLeave(RequestContext context, RPCLWLeave.Request request) {
        RPCLWLeave.Response resp = new RPCLWLeave.Response();
        resp.dropResp = true;
        UserInfo user = context.getUser();
        LegendWar war = LegendWarService.instance.getCurrentWar();
        request.toServerId = war.getBattleServerId();
        request.fromServerId = ConstantConfig.server_id;
        request.userId = user.getId();
        LegendWarRouter.routeMsg(context, request);
        return resp;
    }

    @RPCMethodAnnotation()
    public RPCLWQueryTask.Response lwQueryTask(RequestContext context, RPCLWQueryTask.Request request) {
        UserInfo user = context.getUser();
        LegendWar war = LegendWarService.instance.getCurrentWar();
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "user %d current legend war is null", user.getId());
        Assertion.isTrue(war.inFight(), RPCErrorType.ErrorDataError, "user %d current legend war %d not in fight", user.getId(), war.getId());
        RPCLWQueryTask.Response resp = new RPCLWQueryTask.Response();
        resp.timeLeft = LegendWarService.instance.getTaskTimeLeft(war);
        resp.task = LegendWarService.instance.createViewTask(war, user.getId());
        return resp;
    }

    @RPCMethodAnnotation()
    public RPCLWRewardTask.Response lwRewardTask(RequestContext context, RPCLWRewardTask.Request request) {
        UserInfo user = context.getUser();
        LegendWar war = LegendWarService.instance.getCurrentWar();
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "user %d current legend war is null", user.getId());
        Assertion.isTrue(war.inFight(), RPCErrorType.ErrorDataError, "user %d current legend war %d not in fight", user.getId(), war.getId());

        request.userId = user.getId();
        request.legendWarId = war.getId();
        request.legendWarStatus = war.getStatus().id();
        LegendWarRouter.routeMsg(context, request);

        RPCLWRewardTask.Response resp = new RPCLWRewardTask.Response();
        resp.dropResp = true;
        return resp;
    }

    @RPCMethodAnnotation()
    public RPCLWQueryBattleScore.Response lwQueryBattleScore(RequestContext context, RPCLWQueryBattleScore.Request request) {
        UserInfo user = context.getUser();
        LegendWar war = LegendWarService.instance.getCurrentWar();
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "user %d legend war not exists", user.getId());

        JdbcDBTool dbTool = LegendWarDbToolManager.instance.getReadDbTool();

        List<Map> relamScores = dbTool.getList("select server_id as id, score1 as s1, score2 as s2, score3 as s3, score4 as s4 from " + LegendWarFlagServer.EntryTableName + " where war_id=" + war
                .getId(), new Object[] {});
        List<Map> alliScores = dbTool.getList("select alliance_id as id, score1 as s1, score2 as s2, score3 as s3, score4 as s4 from " + LegendWarFlagAlliance.EntryTableName + " where war_id=" + war
                .getId(), new Object[] {});
        List<Map> userScores = dbTool.getList("select user_id as id, score1 as s1, score2 as s2, score3 as s3, score4 as s4 from " + LegendWarFlagUser.EntryTableName + " where war_id=" + war.getId(),
                new Object[] {});

        RPCLWQueryBattleScore.Response resp = new RPCLWQueryBattleScore.Response();
        if (war.getStatus() != LegendWarStatus.Cancel && war.getStatus() != LegendWarStatus.Wait1) {
            if (war.getStatus().id() >= LegendWarStatus.Fight1.id()) {
                resp.stage1 = createViewLWBattleScore(user.getId(), user.getAllianceId(), relamScores, alliScores, userScores, "s1");
            }
            if (war.getStatus().id() >= LegendWarStatus.Fight2.id()) {
                resp.stage2 = createViewLWBattleScore(user.getId(), user.getAllianceId(), relamScores, alliScores, userScores, "s2");
            }
            if (war.getStatus().id() >= LegendWarStatus.Fight3.id()) {
                resp.stage3 = createViewLWBattleScore(user.getId(), user.getAllianceId(), relamScores, alliScores, userScores, "s3");
            }
            if (war.getStatus().id() >= LegendWarStatus.Fight4.id()) {
                resp.stage4 = createViewLWBattleScore(user.getId(), user.getAllianceId(), relamScores, alliScores, userScores, "s4");
            }
        }
        return resp;
    }

    private ViewLWBattleScore createViewLWBattleScore(long userId, long allianceId, List<Map> relamScores, List<Map> alliScores, List<Map> userScores, String valueName) {
        long serverId = ConstantConfig.server_id;
        Map<Long, Long> relamScoreMap = Maps.newHashMap();
        for (Map row : relamScores) {
            long id = ((Number) row.get("id")).intValue();
            long s = ((Number) row.get(valueName)).longValue();
            relamScoreMap.put(id, s);
        }

        Map<Long, Long> alliScoreMap = Maps.newHashMap();
        for (Map row : alliScores) {
            long id = ((Number) row.get("id")).longValue();
            long s = ((Number) row.get(valueName)).longValue();
            alliScoreMap.put(id, s);
        }

        Map<Long, Long> userScoreMap = Maps.newHashMap();
        for (Map row : userScores) {
            long id = ((Number) row.get("id")).longValue();
            long s = ((Number) row.get(valueName)).longValue();
            userScoreMap.put(id, s);
        }

        ViewLWBattleScore view = new ViewLWBattleScore();
        if (relamScoreMap.containsKey(serverId)) {
            view.relamScore = relamScoreMap.get(serverId);
            view.relamRank = rank(serverId, relamScoreMap);
        } else {
            view.relamScore = -1l;
            view.relamRank = -1l;
        }

        if (alliScoreMap.containsKey(allianceId)) {
            view.alliScore = alliScoreMap.get(allianceId);
            view.alliRank = rank(allianceId, alliScoreMap);
        } else {
            view.alliScore = -1l;
            view.alliRank = -1l;
        }

        if (userScoreMap.containsKey(userId)) {
            view.userScore = userScoreMap.get(userId);
            view.userRank = rank(userId, userScoreMap);
        } else {
            view.userScore = -1l;
            view.alliRank = -1l;
        }
        return view;
    }

    private long rank(long id, final Map<Long, Long> map) {
        if (map.containsKey(id)) {
            List<Long> list = Lists.newArrayList(map.keySet());
            Collections.sort(list, new Comparator<Long>() {
                @Override
                public int compare(Long o1, Long o2) {
                    long v1 = map.get(o1);
                    long v2 = map.get(o2);
                    if (v1 == v2)
                        return Long.compare(o1, o2);
                    return Long.compare(v2, v1);
                }
            });
            return list.indexOf(id) + 1;
        }
        return map.size() + 1;
    }

    @RPCMethodAnnotation()
    public void lwQueryHistory(RequestContext context, RPCLWQueryHistory.Request request) {

    }

    @RPCMethodAnnotation()
    public RPCLWQueryReward.Response lwQueryReward(RequestContext context, RPCLWQueryReward.Request request) {
        RPCLWQueryReward.Response resp = new RPCLWQueryReward.Response();
        for (STWarRewardConf conf : ConfigManager.getInstance().getLegendRelamReward()) {
            resp.relamRewards.add(conf.toView());
        }
        resp.alliNum = 0;
        for (STWarRewardConf conf : ConfigManager.getInstance().getLegendAlliReward()) {
            resp.alliRewards.add(conf.toView());
            resp.alliNum = Math.max(resp.alliNum, conf.getMax());
        }
        resp.userNum = 0;
        for (STWarRewardConf conf : ConfigManager.getInstance().getLegendUserReward()) {
            resp.userRewards.add(conf.toView());
            resp.userNum = Math.max(resp.userNum, conf.getMax());
        }
        return resp;
    }

    @RPCMethodAnnotation()
    public RPCLWRankBoard.Response lwUserRank(RequestContext context, RPCLWRankBoard.Request request) {
        UserInfo user = context.getUser();
        LegendWar war = LegendWarService.instance.getCurrentWar();

        int timeLeft = 0;
        String valueName = "score1";
        switch (war.getStatus()) {
        case Fight1:
            timeLeft = war.getFight1End() - Time.nowInt();
            valueName = "score1";
            break;
        case Wait2:
            valueName = "score1";
            break;
        case Fight2:
            timeLeft = war.getFight2End() - Time.nowInt();
            valueName = "score2";
            break;
        case Wait3:
            valueName = "score2";
            break;
        case Fight3:
            timeLeft = war.getFight3End() - Time.nowInt();
            valueName = "score3";
            break;
        case Wait4:
            valueName = "score3";
            break;
        case Fight4:
            timeLeft = war.getFight4End() - Time.nowInt();
            valueName = "score4";
            break;
        case WaitFinish:
            valueName = "score4";
            break;
        }
        int currentRank = -1;
        int topRank = 0;
        long currentScore = 0;
        JdbcDBTool dbTool = LegendWarDbToolManager.instance.getReadDbTool();

        List<MessageBase> list = Lists.newArrayList();
        if (request.rankType == 1) {
            List<Map> resultMap = dbTool.getList("select f.server_id as id , f." + valueName + " as score, s.kingdom_name as kn, s.kingdom_flag as kf from " + LegendWarFlagServer.EntryTableName
                    + " f, " + LegendServerInfo.EntryTableName + " s where war_id=" + war.getId() + " and f.server_id=s.id order by score desc, id asc", new Object[] {});
            int index = 1;
            for (Map row : resultMap) {
                int serverId = ((Number) row.get("id")).intValue();
                long score = ((Number) row.get("score")).longValue();

                ViewServerSimple view = new ViewServerSimple();
                view.id = serverId;
                view.kingdomName = row.get("kn").toString();
                view.kingdomFlag = row.get("kf").toString();
                if (view.kingdomFlag.equals("0")) {
                    view.kingdomFlag = "" + GameCountryFlag.US.id();
                }
                view.commnRankScore = score;
                view.commonRankIndex = index;
                list.add(view);
                if (serverId == ConstantConfig.server_id) {
                    currentRank = index;
                    currentScore = score;
                }
                index++;
            }
            if (currentRank == -1) {
                currentRank = dbTool.getJdbcTemplate().queryForInt("select count(1) as a from " + LegendWarFlagServer.EntryTableName + " where war_id=" + war.getId() + " and " + valueName
                        + " >= (select ifnull((select " + valueName + " from " + LegendWarFlagServer.EntryTableName + " where war_id=" + war.getId() + " and server_id=" + ConstantConfig.server_id
                        + "), -1))");
                currentScore = dbTool.getJdbcTemplate().queryForInt("select ifnull((select " + valueName + " from " + LegendWarFlagServer.EntryTableName + " where war_id=" + war.getId()
                        + " and server_id=" + ConstantConfig.server_id + "), 0)");
            }
            topRank = dbTool.getJdbcTemplate().queryForInt("select min(a) from (" + "select count(1) as a from " + LegendWarFlagServer.EntryTableName + " where war_id=" + war.getId()
                    + " and score1 >= (select ifnull((select score1 from legend_war_flag_server where war_id=" + war.getId() + " and server_id=" + ConstantConfig.server_id + "), -1)) union "
                    + "select count(1) as a from " + LegendWarFlagServer.EntryTableName + " where war_id=" + war.getId()
                    + " and score2 >= (select ifnull((select score2 from legend_war_flag_server where war_id=" + war.getId() + " and server_id=" + ConstantConfig.server_id + "), -1)) union "
                    + "select count(1) as a from " + LegendWarFlagServer.EntryTableName + " where war_id=" + war.getId()
                    + " and score3 >= (select ifnull((select score3 from legend_war_flag_server where war_id=" + war.getId() + " and server_id=" + ConstantConfig.server_id + "), -1)) union "
                    + "select count(1) as a from " + LegendWarFlagServer.EntryTableName + " where war_id=" + war.getId()
                    + " and score4 >= (select ifnull((select score4 from legend_war_flag_server where war_id=" + war.getId() + " and server_id=" + ConstantConfig.server_id + "), -1))) b");
            topRank = Math.min(currentRank, topRank);
        } else if (request.rankType == 2) {
            List<Map> resultMap = dbTool.getList("select f.alliance_id as id , f." + valueName
                    + " as score, s.name, s.short_name, s.language, s.flag, s.custom_flag, s.custom_flag_effect, s.power, s.server_id from " + LegendWarFlagAlliance.EntryTableName + " f, "
                    + LegendAlliInfo.EntryTableName + " s where war_id=" + war.getId() + " and f.alliance_id=s.id order by score desc, id asc limit 100;", new Object[] {});
            int rankIdx = 1;
            for (Map resultItem : resultMap) {
                long id = ((Number) resultItem.get("id")).longValue();
                String name = resultItem.get("name").toString();
                String shortName = resultItem.get("short_name").toString();
                int language = ((Number) resultItem.get("language")).intValue();
                String flag = resultItem.get("flag").toString();
                long custom_flag = ((Number) resultItem.get("custom_flag")).longValue();
                int custom_flag_effect = ((Number) resultItem.get("custom_flag_effect")).intValue();
                long power = ((Number) resultItem.get("power")).longValue();
                int server_id = ((Number) resultItem.get("server_id")).intValue();
                long score = ((Number) resultItem.get("score")).longValue();

                ViewAlliance view = new ViewAlliance();
                view.id = id;
                view.name = name;
                view.shortName = shortName;
                view.language = language;
                view.flag = getFlag(flag, custom_flag, custom_flag_effect);
                view.power = power;
                view.serverId = server_id;
                view.commnRankScore = score;
                view.commonRankIndex = rankIdx;
                list.add(view);
                if (id == user.getAllianceId()) {
                    currentRank = rankIdx;
                    currentScore = score;
                }
                rankIdx += 1;
            }
            if (currentRank == -1) {
                currentRank = dbTool.getJdbcTemplate().queryForInt("select count(1) as a from " + LegendWarFlagAlliance.EntryTableName + " where war_id=" + war.getId() + " and " + valueName
                        + " >= (select ifnull((select " + valueName + " from " + LegendWarFlagAlliance.EntryTableName + " where war_id=" + war.getId() + " and alliance_id=" + user.getAllianceId()
                        + "), -1))");
                currentScore = dbTool.getJdbcTemplate().queryForInt("select ifnull((select " + valueName + " from " + LegendWarFlagAlliance.EntryTableName + " where war_id=" + war.getId()
                        + " and alliance_id=" + user.getAllianceId() + "), 0)");
            }
            topRank = dbTool.getJdbcTemplate().queryForInt("select min(a) from (" + "select count(1) as a from " + LegendWarFlagAlliance.EntryTableName + " where war_id=" + war.getId()
                    + " and score1 >= (select ifnull((select score1 from " + LegendWarFlagAlliance.EntryTableName + " where war_id=" + war.getId() + " and alliance_id=" + user.getAllianceId()
                    + "), -1)) union " + "select count(1) as a from " + LegendWarFlagAlliance.EntryTableName + " where war_id=" + war.getId() + " and score2 >= (select ifnull((select score2 from "
                    + LegendWarFlagAlliance.EntryTableName + " where war_id=" + war.getId() + " and alliance_id=" + user.getAllianceId() + "), -1)) union " + "select count(1) as a from "
                    + LegendWarFlagAlliance.EntryTableName + " where war_id=" + war.getId() + " and score3 >= (select ifnull((select score3 from " + LegendWarFlagAlliance.EntryTableName
                    + " where war_id=" + war.getId() + " and alliance_id=" + user.getAllianceId() + "), -1)) union " + "select count(1) as a from " + LegendWarFlagAlliance.EntryTableName
                    + " where war_id=" + war.getId() + " and score4 >= (select ifnull((select score4 from " + LegendWarFlagAlliance.EntryTableName + " where war_id=" + war.getId()
                    + " and alliance_id=" + user.getAllianceId() + "), -1))) b");
            topRank = Math.min(currentRank, topRank);
        } else if (request.rankType == 3) {
            List<Map> resultMap = dbTool.getList("select u.id,u.name,u.language as ulan,u.power as up,u.alliance_id,u.sys_icon,u.cus_icon,u.server_id,s." + valueName
                    + " as score,a.name as fn,a.short_name as sn,a.language as alan,a.flag,a.custom_flag,a.custom_flag_effect from " + LegendWarFlagUser.EntryTableName + " s, "
                    + LegendUserInfo.EntryTableName + " u left join  " + LegendAlliInfo.EntryTableName + " a on u.alliance_id=a.id  where s.war_id=" + war.getId()
                    + " and s.user_id=u.id  order by score desc, id asc limit 100;", new Object[] {});
            int rankIdx = 1;
            for (Map resultItem : resultMap) {
                long id = ((Number) resultItem.get("id")).longValue();
                long score = ((Number) resultItem.get("score")).longValue();

                ViewUserSimple view = new ViewUserSimple();
                view.id = id;
                view.name = resultItem.get("name").toString();
                view.language = ((Number) resultItem.get("ulan")).intValue();
                view.power = (int) ((Number) resultItem.get("up")).longValue();
                view.icon = ((Number) resultItem.get("sys_icon")).longValue();
                view.customIcon = ((Number) resultItem.get("cus_icon")).longValue();
                view.serverId = ((Number) resultItem.get("server_id")).intValue();
                view.commnRankScore = score;
                view.commonRankIndex = rankIdx;

                long alliance_id = ((Number) resultItem.get("alliance_id")).longValue();
                view.allianceId = alliance_id;
                if (alliance_id > 0) {
                    view.allianceFullName = resultItem.get("fn").toString();
                    view.allianceShortName = resultItem.get("sn").toString();

                    String flag = resultItem.get("flag").toString();
                    long custom_flag = ((Number) resultItem.get("custom_flag")).longValue();
                    int custom_flag_effect = ((Number) resultItem.get("custom_flag_effect")).intValue();
                    view.allianceFlag = getFlag(flag, custom_flag, custom_flag_effect);
                }

                list.add(view);

                if (id == user.getId()) {
                    currentRank = rankIdx;
                    currentScore = score;
                }
                rankIdx += 1;
            }
            if (currentRank == -1) {
                currentRank = dbTool.getJdbcTemplate().queryForInt("select count(1) as a from " + LegendWarFlagUser.EntryTableName + " where war_id=" + war.getId() + " and " + valueName
                        + " >= (select ifnull((select " + valueName + " from " + LegendWarFlagUser.EntryTableName + " where war_id=" + war.getId() + " and user_id=" + user.getId() + "), -1))");
                currentScore = dbTool.getJdbcTemplate().queryForInt("select ifnull((select " + valueName + " from " + LegendWarFlagUser.EntryTableName + " where war_id=" + war.getId()
                        + " and user_id=" + user.getId() + "), 0)");
            }
            topRank = dbTool.getJdbcTemplate().queryForInt("select min(a) from (" + "select count(1) as a from " + LegendWarFlagUser.EntryTableName + " where war_id=" + war.getId()
                    + " and score1 >= (select ifnull((select score1 from " + LegendWarFlagUser.EntryTableName + " where war_id=" + war.getId() + " and user_id=" + user.getId() + "), -1)) union "
                    + "select count(1) as a from " + LegendWarFlagUser.EntryTableName + " where war_id=" + war.getId() + " and score2 >= (select ifnull((select score2 from "
                    + LegendWarFlagUser.EntryTableName + " where war_id=" + war.getId() + " and user_id=" + user.getId() + "), -1)) union " + "select count(1) as a from "
                    + LegendWarFlagUser.EntryTableName + " where war_id=" + war.getId() + " and score3 >= (select ifnull((select score3 from " + LegendWarFlagUser.EntryTableName + " where war_id="
                    + war.getId() + " and user_id=" + user.getId() + "), -1)) union " + "select count(1) as a from " + LegendWarFlagUser.EntryTableName + " where war_id=" + war.getId()
                    + " and score4 >= (select ifnull((select score4 from " + LegendWarFlagUser.EntryTableName + " where war_id=" + war.getId() + " and user_id=" + user.getId() + "), -1))) b");
            topRank = Math.min(topRank, currentRank);
        }

        RPCLWRankBoard.Response resp = new RPCLWRankBoard.Response();
        resp.timeLeft = timeLeft;
        resp.currentScore = currentScore;
        resp.currentRank = currentRank;
        resp.topRank = topRank;
        resp.list = list;
        return resp;
    }

    private String getFlag(String flag, long custom_flag, int custom_flag_effect) {
        if (custom_flag != AllianceInfo.NoCustomFlag) {
            int flagEffect = custom_flag_effect == AllianceInfo.NoCustomFlagEffect ? AllianceInfo.DefaultFlagEffect : custom_flag_effect;
            return flag + ";" + custom_flag + "," + flagEffect;
        }
        return flag;
    }

    @RPCMethodAnnotation()
    public void lwEnterWildMap(RequestContext context, RPCLWEnterWildMap.Request request) {
        UserInfo user = context.getUser();
        request.enterData = LegendWarService.instance.createEnterData(user);
        fillCommonReq(context, request);
        LegendWarRouter.routeMsg(context, request);
    }

    @RPCMethodAnnotation()
    public RPCLWSpeedUpHospital.Response lwSpeedUpHospital(RequestContext context, RPCLWSpeedUpHospital.Request request) {
        UserInfo user = context.getUser();
        request.currentMojo = user.getMojoAndFreeMojo();
        List<Integer> speedUpItems = request.speedUpItems;
        List<Integer> currentCounts = Lists.newArrayList();
        if(speedUpItems!=null&&speedUpItems.size()%3==0) {
            for (int i = 0; i < speedUpItems.size(); i += 3) {
                ItemInfo item = ItemService.instance.getItem(user.getId(), speedUpItems.get(i), speedUpItems.get(i + 1));
                if (item == null) {
                    currentCounts.add(0);
                } else {
                    currentCounts.add(item.getCount());
                }
            }
        }
        request.currentCounts=currentCounts;
        fillCommonReq(context, request);
        LegendWarRouter.routeMsg(context, request);
        RPCLWSpeedUpHospital.Response resp = new RPCLWSpeedUpHospital.Response();
        resp.dropResp = true;
        return resp;
    }

    @RPCMethodAnnotation()
    public RPCLWHealHospital.Response lwHealHospital(RequestContext context, RPCLWHealHospital.Request request) {
        UserInfo user = context.getUser();
        request.currentMojo = user.getMojoAndFreeMojo();
        Map<Integer, Integer> treatment = GameUtility.convertIntListToMap(request.soldiers);
        List<BuildingProduction> prods = Lists.newArrayList();
        for (Entry<Integer, Integer> ent : treatment.entrySet()) {
            prods.add(new BuildingProduction(ent.getKey(), ent.getValue()));
        }
        List<Reward> cost = Lists.newArrayList();
        int useTime = AllianceHospitalManager.calcHealCost(user, prods, request.directComplete, cost);
        request.finishTime = Time.nowInt() + useTime;
        request.costs = RewardUtil.toList(cost);
        fillCommonReq(context, request);
        LegendWarRouter.routeMsg(context, request);

        RPCLWHealHospital.Response resp = new RPCLWHealHospital.Response();
        resp.dropResp = true;
        return resp;
    }

    @RPCMethodAnnotation()
    public RPCLWAddWallHp.Response RPCLWAddWallHp(RequestContext context, RPCLWAddWallHp.Request request) {
        request.warId = LegendWarService.instance.getCurrentWar().getId();
        fillCommonReq(context, request);
        LegendWarRouter.routeMsg(context, request);

        RPCLWAddWallHp.Response resp = new RPCLWAddWallHp.Response();
        resp.dropResp = true;
        return resp;
    }

    @RPCMethodAnnotation()
    public RPCLWQueryRule.Response lwQueryRule(RequestContext context, RPCLWQueryRule.Request request) {
        RPCLWQueryRule.Response resp = new RPCLWQueryRule.Response();
        resp.soliderScore = LegendWarKillConfManager.getLevelScoreList(1);
        resp.monsterScore = LegendWarKillConfManager.getLevelScoreList(2);
        return resp;
    }

    @RPCMethodAnnotation()
    public RPCLWTotalRankBoard.Response lwTotalRankBoard(RequestContext context, RPCLWTotalRankBoard.Request request) {
        UserInfo user = context.getUser();
        LegendWar war = LegendWarService.instance.getCurrentWar();
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "user %d legend war is null", user.getId());

        int currentRank = -1;
        long currentScore = 0;
        JdbcDBTool dbTool = LegendWarDbToolManager.instance.getReadDbTool();

        List<MessageBase> list = Lists.newArrayList();
        if (request.rankType == 1) {
            List<Map> resultMap = dbTool.getList("select s.id id , s.kingdom_name as kn, s.kingdom_flag as kf , f.score1 + f.score2 + f.score3 + f.score4 as score from "
                    + LegendServerInfo.EntryTableName + " s, " + LegendWarFlagServer.EntryTableName + " f where f.war_id=" + war.getId() + " and f.server_id=s.id order by score desc;",
                    new Object[] {});
            int index = 1;
            for (Map row : resultMap) {
                int serverId = ((Number) row.get("id")).intValue();
                long score = ((Number) row.get("score")).longValue();

                ViewServerSimple view = new ViewServerSimple();
                view.id = serverId;
                view.kingdomName = row.get("kn").toString();
                view.kingdomFlag = row.get("kf").toString();
                if (view.kingdomFlag.equals("0")) {
                    view.kingdomFlag = "" + GameCountryFlag.US.id();
                }
                view.commnRankScore = score;
                view.commonRankIndex = index;
                list.add(view);
                if (serverId == ConstantConfig.server_id) {
                    currentRank = index;
                    currentScore = score;
                }
                index++;
            }
        } else if (request.rankType == 2) {
            List<Map> resultMap = dbTool.getList(
                    "select f.alliance_id as id , f.score1 + f.score2 + f.score3 + f.score4 as score, s.name, s.short_name, s.language, s.flag, s.custom_flag, s.custom_flag_effect, s.power, s.server_id from "
                            + LegendWarFlagAlliance.EntryTableName + " f, " + LegendAlliInfo.EntryTableName + " s where war_id=" + war.getId()
                            + " and f.alliance_id=s.id order by score desc, id asc limit 100;", new Object[] {});
            int rankIdx = 1;
            for (Map resultItem : resultMap) {
                long id = ((Number) resultItem.get("id")).longValue();
                String name = resultItem.get("name").toString();
                String shortName = resultItem.get("short_name").toString();
                int language = ((Number) resultItem.get("language")).intValue();
                String flag = resultItem.get("flag").toString();
                long custom_flag = ((Number) resultItem.get("custom_flag")).longValue();
                int custom_flag_effect = ((Number) resultItem.get("custom_flag_effect")).intValue();
                long power = ((Number) resultItem.get("power")).longValue();
                int server_id = ((Number) resultItem.get("server_id")).intValue();
                long score = ((Number) resultItem.get("score")).longValue();

                ViewAlliance view = new ViewAlliance();
                view.id = id;
                view.name = name;
                view.shortName = shortName;
                view.language = language;
                view.flag = getFlag(flag, custom_flag, custom_flag_effect);
                view.power = power;
                view.serverId = server_id;
                view.commnRankScore = score;
                view.commonRankIndex = rankIdx;
                list.add(view);
                if (id == user.getAllianceId()) {
                    currentRank = rankIdx;
                    currentScore = score;
                }
                rankIdx += 1;
            }
        } else if (request.rankType == 3) {
            List<Map> resultMap = dbTool.getList(
                    "select u.id,u.name,u.language as ulan,u.power as up,u.alliance_id,u.sys_icon,u.cus_icon,u.server_id,a.name as fn,a.short_name as sn, a.language as alan,a.flag,a.custom_flag,a.custom_flag_effect, s.score as score from (select user_id , max(score) as score from (select user_id, score1 as score from "
                            + LegendWarFlagUser.EntryTableName + " where war_id=" + war.getId() + " union all select user_id, score2 as score from " + LegendWarFlagUser.EntryTableName
                            + " where war_id=" + war.getId() + " union all select user_id, score3 as score from " + LegendWarFlagUser.EntryTableName + " where war_id=" + war.getId()
                            + " union all select user_id, score4 as score from " + LegendWarFlagUser.EntryTableName + " where war_id=" + war.getId()
                            + " ) b group by user_id order by score desc, user_id asc limit 100) s, " + LegendUserInfo.EntryTableName + " u left join " + LegendAlliInfo.EntryTableName
                            + " a on u.alliance_id=a.id where s.user_id=u.id  order by score desc, id asc limit 100;", new Object[] {});
            int rankIdx = 1;
            for (Map resultItem : resultMap) {
                long id = ((Number) resultItem.get("id")).longValue();
                long score = ((Number) resultItem.get("score")).longValue();

                ViewUserSimple view = new ViewUserSimple();
                view.id = id;
                view.name = resultItem.get("name").toString();
                view.language = ((Number) resultItem.get("ulan")).intValue();
                view.power = (int) ((Number) resultItem.get("up")).longValue();
                view.icon = ((Number) resultItem.get("sys_icon")).longValue();
                view.customIcon = ((Number) resultItem.get("cus_icon")).longValue();
                view.serverId = ((Number) resultItem.get("server_id")).intValue();
                view.commnRankScore = score;
                view.commonRankIndex = rankIdx;

                long alliance_id = ((Number) resultItem.get("alliance_id")).longValue();
                view.allianceId = alliance_id;
                if (alliance_id > 0) {
                    view.allianceFullName = resultItem.get("fn").toString();
                    view.allianceShortName = resultItem.get("sn").toString();

                    String flag = resultItem.get("flag").toString();
                    long custom_flag = ((Number) resultItem.get("custom_flag")).longValue();
                    int custom_flag_effect = ((Number) resultItem.get("custom_flag_effect")).intValue();
                    view.allianceFlag = getFlag(flag, custom_flag, custom_flag_effect);
                }

                list.add(view);

                if (id == user.getId()) {
                    currentRank = rankIdx;
                    currentScore = score;
                }
                rankIdx += 1;
            }
            if (currentRank == -1) {
                List<Map> rows = dbTool.getList("select user_id as id, max(score) as score from (" + "select user_id, score1 as score from " + LegendWarFlagUser.EntryTableName + " where war_id=" + war
                        .getId() + " union all " + "select user_id, score2 as score from " + LegendWarFlagUser.EntryTableName + " where war_id=" + war.getId() + " union all "
                        + "select user_id, score3 as score from " + LegendWarFlagUser.EntryTableName + " where war_id=" + war.getId() + " union all " + "select user_id, score4 as score from "
                        + LegendWarFlagUser.EntryTableName + " where war_id=" + war.getId() + " " + ") b group by user_id order by score desc;", new Object[] {});
                int rank = 1;
                for (Map row : rows) {
                    long id = ((Number) row.get("id")).longValue();
                    long score = ((Number) row.get("score")).longValue();
                    if (id == user.getId()) {
                        currentRank = rank;
                        currentScore = score;
                        break;
                    }
                    rank++;
                }
            }
        }
        RPCLWTotalRankBoard.Response resp = new RPCLWTotalRankBoard.Response();
        resp.currentRank = currentRank;
        resp.list = list;
        resp.currentScore = currentScore;
        return resp;
    }

}
