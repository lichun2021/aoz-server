package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.RealmTaskType;
import com.camelgames.doomsdayserver.GameEnums.STWarDisplayType;
import com.camelgames.doomsdayserver.GameEnums.SpaceWarResult;
import com.camelgames.doomsdayserver.GameEnums.SpaceWarStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.MarchTimeType;
import com.camelgames.doomsdayserver.SortComparator;
import com.camelgames.doomsdayserver.bean.AutomaticKillMonster;
import com.camelgames.doomsdayserver.bean.BuildingProduction;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.SpaceWarBattleLog;
import com.camelgames.doomsdayserver.bean.SpaceWarHospital;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomMember;
import com.camelgames.doomsdayserver.buildActivity.BuildActivityService;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.STWarRewardConf;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.doomsdayserver.cross.UserRequestSidTimeoutManager;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarDataManager;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarFightService;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarService;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSTWarHospitalHeal;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSTWarHospitalReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSTWarSyncWorldUser;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSync;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarAllianceRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarErrorTip;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarHieronProtect;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarHistory;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarJoin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarJoinInternal;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarKickEnemy;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarLeave;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarLeaveInternal;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarOfficerUpdate;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarQueryEnemy;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarQueryKillScore;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarRevengeEnemy;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarSyncStatus;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarUserRank;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSTWarHistory;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSTWarStatus;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ArmyService;
import com.camelgames.doomsdayserver.service.AutomaticKMService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.EmergencyTrainingActivityService;
import com.camelgames.doomsdayserver.service.ExpeditionWarPrepareService;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.SurpriseBoxService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.UraniumWishCardActivityService;
import com.camelgames.doomsdayserver.service.UserRealmTaskService;
import com.camelgames.doomsdayserver.service.UserStatisticService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcClActivityService;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.SpaceWarActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.blackfriday.BigHitActivityService;
import com.camelgames.doomsdayserver.service.blackfriday.ConnectLineActivityService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.spacewar.RevengeWarService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarDataManager;
import com.camelgames.doomsdayserver.spacewar.SpaceWarDbToolManager;
import com.camelgames.doomsdayserver.spacewar.SpaceWarFightService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarFlagService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarOfficerManager;
import com.camelgames.doomsdayserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceAlliance;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceServerExt;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceUser;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWar;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWarAllianceScore;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWarUserScore;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.AllianceBattle;
import com.camelgames.doomsdayserver.world.AllianceBattleManager;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldMapManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.SortedSet;
import java.util.TreeSet;

@RPCAnnotation
public class SpaceWarHandler {

    @RPCMethodAnnotation
    public RPCSTWarInfo.Response spaceWarInfo(RequestContext context, RPCSTWarInfo.Request request) {
        UserInfo user = context.getUser();
        ViewSTWarStatus status = SpaceWarService.instance.getSTWarStatus();
        RPCSTWarInfo.Response resp = new RPCSTWarInfo.Response();
        if (status == null) { //理论上不应该出现这个状态，为了防止某些极端情况的报错加的
            resp.stage = STWarDisplayType.Waitting.id();
            resp.timeLeft = 14 * 24 * 3600;
        } else {
            resp.stage = status.status;
            resp.timeLeft = status.timeLeft;
        }
        SpaceWar war = SpaceWarService.instance.getCurrentAndJustFinishedWar();
        if (war != null) {
            resp.warId = war.getId();
            resp.attack = war.getAttackServerId() == ConstantConfig.server_id;
            resp.attacker = SpaceWarService.instance.createViewSTWarSimpleInfo(war, war.getAttackServerId());
            resp.defender = SpaceWarService.instance.createViewSTWarSimpleInfo(war, war.getDefendServerId());
            if (war.getStatus() == SpaceWarStatus.Fight || war.getStatus() == SpaceWarStatus.Finish) {
                JdbcDBTool dbTool = SpaceWarDbToolManager.instance.getDbTool();
                if (user.hasAlliance()) {
                    resp.alliScore = dbTool.getJdbcTemplate().queryForLong("select ifnull((select score from " + SpaceWarAllianceScore.EntryTableName + " where alliance_id=" + user.getAllianceId()
                            + " and war_id=" + war.getId() + "), 0)");
                    if (resp.alliScore.longValue() > 0) {
                        String alliRankSql = "select count(1) + 1 from " + SpaceWarAllianceScore.EntryTableName
                                + " where war_id=? and score > ? and alliance_id in (select id from " + SpaceAlliance.EntryTableName
                                + " where server_id = ? or server_id=?)";
                        resp.alliRank = dbTool.getJdbcTemplate().queryForInt(alliRankSql,
                                new Object[] { war.getId(), resp.alliScore.longValue(), war.getAttackServerId(), war.getDefendServerId() });
                    } else {
                        resp.alliRank = 0;
                    }
                } else {
                    resp.alliScore = 0l;
                    resp.alliRank = 0;
                }
                resp.userScore = dbTool.getJdbcTemplate().queryForLong("select ifnull((select score from " + SpaceWarUserScore.EntryTableName + " where war_id="
                        + war.getId() + " and user_id=" + user.getId() + "), 0)");
                if (resp.userScore.longValue() > 0) {
                    String userRankSql = "select count(1) + 1 from " + SpaceWarUserScore.EntryTableName
                            + " where war_id=? and score > ? and user_id in (select id from " + SpaceUser.EntryTableName
                            + " where server_id= ? or server_id=?)";
                    resp.userRank = dbTool.getJdbcTemplate()
                            .queryForInt(userRankSql,
                                    new Object[] { war.getId(), resp.userScore.longValue(), war.getAttackServerId(), war.getDefendServerId() });
                } else {
                    resp.userRank = 0;
                }
                SpaceWarBattleLog battleLog = SpaceWarFlagService.instance.findBattleLog(user.getId(), war.getId());
                if (battleLog == null) {
                    resp.killCount = resp.deadCount = resp.atkWin = resp.defWin = 0l;
                } else {
                    resp.killCount = battleLog.getKillCount();
                    resp.deadCount = battleLog.getDeadCount();
                    resp.atkWin = battleLog.getAtkWin();
                    resp.defWin = battleLog.getDefWin();
                }
            }
        } else {
            resp.warId = 0l;
        }
        resp.lastKing = CrossKingdomWarService.instance.isLastKing(user.getId());
        return resp;
    }

    @RPCMethodAnnotation
    public RPCSTWarAllianceRank.Response spaceWarAllianceRank(RequestContext context, RPCSTWarAllianceRank.Request request) {
        UserInfo user = context.getUser();
        List<ViewAlliance> ranks = Lists.newArrayList();
        int selfRank = -1;

        JdbcDBTool dbTool = SpaceWarDbToolManager.instance.getDbTool();
        long warId = request.warId;
        if (warId == 0) {
            List<Integer> wars = dbTool.getJdbcTemplate().queryForList("select id from " + SpaceWar.EntryTableName + " where attack_server_id=" + ConstantConfig.server_id + " or defend_server_id="
                    + ConstantConfig.server_id + " order by id desc", Integer.class);
            if (wars.size() > 0) {
                warId = wars.get(0);
            }
        }
        List<Map> resultMap = dbTool.getList(
                "select a.id, a.name, a.short_name, a.language, a.flag, a.custom_flag, a.custom_flag_effect, a.power, a.server_id, s.score, a.chief_id from "
                        + SpaceWarAllianceScore.EntryTableName + " s, " + SpaceAlliance.EntryTableName + " a where s.war_id=" + warId
                        + " and s.alliance_id=a.id order by s.score desc limit 100;",
                new Object[] {});

        Map<Long, String> chiefMap = Maps.newHashMap();
        for (Map resultItem : resultMap) {
            long chiefId = ((Number) resultItem.get("chief_id")).longValue();
            chiefMap.put(chiefId, "");
        }

        if (chiefMap.size() > 0) {
            List<Map> chiefResultMap = dbTool.getList(
                    "select id, name from " + SpaceUser.EntryTableName + " where id in (" + GameUtility.convertListToString(chiefMap.keySet()) + ")",
                    new Object[] {});
            for (Map resultItem : chiefResultMap) {
                long chiefId = ((Number) resultItem.get("id")).longValue();
                String chiefName = resultItem.get("name").toString();
                chiefMap.put(chiefId, chiefName);
            }
        }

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

            long chiefId = ((Number) resultItem.get("chief_id")).longValue();

            ViewAlliance view = new ViewAlliance();
            view.id = id;
            view.name = name;
            view.shortName = shortName;
            view.language = language;
            view.flag = AllianceService.instance.getFlag(flag, custom_flag, custom_flag_effect);
            view.power = power;
            view.serverId = server_id;
            view.commnRankScore = score;
            view.commonRankIndex = rankIdx;
            if (chiefMap.containsKey(chiefId) && StringUtils.isNotEmpty(chiefMap.get(chiefId))) {
                ViewUserSimple chief = new ViewUserSimple();
                chief.id = chiefId;
                chief.name = chiefMap.get(chiefId);
                view.chiefInfo = chief;
            }
            ranks.add(view);

            if (id == user.getAllianceId()) {
                view.commonRankIndex = rankIdx;
                selfRank = rankIdx;
            }
            rankIdx += 1;
        }
        if (selfRank == -1 && warId > 0) {
            selfRank = dbTool.getJdbcTemplate().queryForInt("select case when (select ifnull((select score from " + SpaceWarAllianceScore.EntryTableName + " where alliance_id=" + user.getAllianceId()
                    + " and war_id=" + warId + "), -1)) <0 then 0 else (select count(1)+1 from " + SpaceWarAllianceScore.EntryTableName + " where war_id=" + warId
                    + " and score > (select ifnull((select score from " + SpaceWarAllianceScore.EntryTableName + " where alliance_id=" + user.getAllianceId() + " and war_id=" + warId
                    + "), 0))) end;");
        }
        RPCSTWarAllianceRank.Response resp = new RPCSTWarAllianceRank.Response();
        resp.ranks = ranks;
        resp.selfRank = selfRank;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCSTWarUserRank.Response spaceWarUserRank(RequestContext context, RPCSTWarUserRank.Request request) {
        UserInfo user = context.getUser();
        List<ViewUserSimple> ranks = Lists.newArrayList();
        int selfRank = -1;

        JdbcDBTool dbTool = SpaceWarDbToolManager.instance.getDbTool();
        long warId = request.warId;
        if (warId == 0) {
            List<Integer> wars = dbTool.getJdbcTemplate().queryForList("select id from " + SpaceWar.EntryTableName + " where attack_server_id=" + ConstantConfig.server_id + " or defend_server_id="
                    + ConstantConfig.server_id + " order by id desc", Integer.class);
            if (wars.size() > 0) {
                warId = wars.get(0);
            }
        }
        List<Map> resultMap = dbTool.getList(
                "select u.id,u.name,u.language as ulan,u.power as up,u.alliance_id,u.sys_icon,u.cus_icon,u.server_id,s.score,a.name as fn,a.short_name as sn,a.language as alan,a.flag,a.custom_flag,a.custom_flag_effect from "
                        + SpaceWarUserScore.EntryTableName + " s, " + SpaceUser.EntryTableName + " u left join  " + SpaceAlliance.EntryTableName + " a on  u.alliance_id=a.id  where s.war_id=" + warId
                        + " and s.user_id=u.id  order by s.score desc limit 100;", new Object[] {});
        int rankIdx = 1;
        for (Map resultItem : resultMap) {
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
            view.commonRankIndex = rankIdx;

            long alliance_id = ((Number) resultItem.get("alliance_id")).longValue();
            view.allianceId = alliance_id;
            if (alliance_id > 0) {
                view.allianceFullName = resultItem.get("fn").toString();
                view.allianceShortName = resultItem.get("sn").toString();

                String flag = resultItem.get("flag").toString();
                long custom_flag = ((Number) resultItem.get("custom_flag")).longValue();
                int custom_flag_effect = ((Number) resultItem.get("custom_flag_effect")).intValue();
                view.allianceFlag = AllianceService.instance.getFlag(flag, custom_flag, custom_flag_effect);
            }

            ranks.add(view);

            if (id == user.getId()) {
                selfRank = rankIdx;
            }
            rankIdx += 1;
        }
        if (selfRank == -1 && warId > 0) {
            selfRank = dbTool.getJdbcTemplate().queryForInt("select case when (select ifnull((select score from " + SpaceWarUserScore.EntryTableName + " where user_id=" + user.getId() + " and war_id="
                    + warId + "), -1)) <0 then 0 else (select count(1)+1 from " + SpaceWarUserScore.EntryTableName + " where war_id=" + warId + " and score > (select ifnull((select score from "
                    + SpaceWarUserScore.EntryTableName + " where user_id=" + user.getId() + " and war_id=" + warId + "), 0))) end;");
        }
        RPCSTWarUserRank.Response resp = new RPCSTWarUserRank.Response();
        resp.ranks = ranks;
        resp.selfRank = selfRank;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCSTWarHistory.Response spaceWarHistory(RequestContext context, RPCSTWarHistory.Request request) {
        SpaceServerExt ext = SpaceWarDataManager.instance.findServerExt(ConstantConfig.server_id);

        List<ViewSTWarHistory> list = Lists.newArrayList();
        SortedSet<Long> warIds = new TreeSet<Long>(SortComparator.desc(Long.class));
        warIds.addAll(SpaceWarDataManager.instance.getWarMap().keySet());
        for (long warId : warIds) {
            if (list.size() > 10)
                break;
            SpaceWar war = SpaceWarDataManager.instance.getWarMap().get(warId);
            if (war.getStatus() != SpaceWarStatus.Finish)
                continue;

            ViewSTWarHistory view = new ViewSTWarHistory();
            view.warId = war.getId();
            view.startTime = (int) (war.getStartTime() / Time.Second);
            if (ConstantConfig.server_id == war.getAttackServerId()) {
                view.win = war.getResult() == SpaceWarResult.AtkWin;
            } else {
                view.win = war.getResult() == SpaceWarResult.DefWin;
            }
            view.kingdom1 = SpaceWarDataManager.instance.getKingdomStr(war.getAttackServerId());
            view.score1 = war.getAttackScore();
            view.kingdom2 = SpaceWarDataManager.instance.getKingdomStr(war.getDefendServerId());
            view.score2 = war.getDefendScore();
            list.add(view);
        }

        RPCSTWarHistory.Response resp = new RPCSTWarHistory.Response();
        resp.winCount = ext.getWinCount();
        resp.winRate = ext.getWinRate();
        resp.list = list;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCSTWarReward.Response spaceWarReward(RequestContext context, RPCSTWarReward.Request request) {
        RPCSTWarReward.Response resp = new RPCSTWarReward.Response();
        for (STWarRewardConf conf : ConfigManager.getInstance().getStWarAlliReward()) {
            resp.alliRewards.add(conf.toView());
        }
        for (STWarRewardConf conf : ConfigManager.getInstance().getStWarUserReward()) {
            resp.userRewards.add(conf.toView());
        }
        resp.winReward = GlobalConf.instance.getStWarWinReward();
        resp.loseReward = GlobalConf.instance.getStWarLoseReward();
        return resp;
    }

    @RPCMethodAnnotation(noReturn = true)
    public void join(RequestContext context, RPCSTWarJoin.Request request) {
        UserInfo user = context.getUser();
        MapNodeManager.getInstance().lockUser(user.getId());
        SpaceWarService.instance.checkJoinSpecialWarLimit2(user);
        Assertion.isFalse(LegendWarService.instance.isUserJoinWar(user.getId()), RPCErrorType.ErrorLegendWarLimit, "user %d is join legend war", user.getId());
        Assertion.isFalse(SurvivalWarService.instance.isUserJoinWar(user.getId()), RPCErrorType.ErrorLegendWarLimit, "user %d is join survial war", user.getId());
        //        Assertion.isFalse(ExpeditionWarService.instance.isUserJoinWar(user.getId()), RPCErrorType.ErrorLegendWarLimit, "user %d is join expedition war",
        //                user.getId());
        AutomaticKillMonster akm = AutomaticKMService.instance.getAutomaticKillMonster(user.getId());
        if (akm != null) {
            Assertion.isTrue(akm.getAutoState() != 1, RPCErrorType.ErrorDataError, "user %d autoState == 1", user.getId());
        }
        long nodeId = MapNode.toId(request.x, request.y);
        SpaceWar war = SpaceWarService.instance.getCurrentWar();
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "space war not exists, user id %d", user.getId());
        Assertion.isTrue(war.isFight(), RPCErrorType.ErrorSTWarNotStart, "space war %d is not in war time", war.getId());
        Assertion.isTrue(user.getJumpedCityNodeId() != nodeId, RPCErrorType.ErrorDataError, "user %d already jumped to space war, oldNode:%d, newNode:%d", user.getId(), user.getJumpedCityNodeId(),
                nodeId);
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        Assertion.isTrue(GlobalConf.instance.getStWarCityLevel() <= cityLevel, RPCErrorType.ErrorDataError, "user %d city level limit", user.getId());

        Assertion.isFalse(WorldUserManager.getInstance().hasBattleTroop(user.getId()), RPCErrorType.ErrorDataError, "user %d has troop in battle, not allowed to recall", user.getId());

        MapNode city = MapNodeManager.getInstance().getMapNodeRead(user.getCityNodeId());
        for (Entry<Long, Long> ent : city.getDefendTroops().entrySet()) {
            TroopService.instance.sendBackMarch(ent.getValue(), ent.getKey(), MarchTimeType.Calc);
        }
        TroopService.instance.safeRemoveTroops(user.getId());

        SpaceWarService.instance.updateSpaceAlliUserData(user);

        Assertion.isFalse(user.isJumpedCrossWar(), RPCErrorType.ErrorDataError, "user %d is jumped to other svr", user.getId());

        RPCSTWarJoinInternal.Request jumpReq = new RPCSTWarJoinInternal.Request();
        jumpReq.commonRequest.sid = request.commonRequest.sid;
        jumpReq.warId = war.getId();
        jumpReq.x = request.x;
        jumpReq.y = request.y;
        CrossKingdomWarService.instance.routeToSvr(context, war.getOtherSvr(), jumpReq);
    }

    @RPCMethodAnnotation(auth = false)
    public RPCSTWarJoinInternal.Response joinInternal(RequestContext context, RPCSTWarJoinInternal.Request request) {
        long newNodeId = MapNode.toId(request.x, request.y);
        UserInfo user = AccountService.instance.getUserInfo(request.userId);
        WorldUserManager.getInstance().setOnline(user.getId(), context.getIoSession(), false);

        SpaceWar war = SpaceWarService.instance.getCurrentWar();
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "space war not exists, user id %d", user.getId());
        Assertion.isTrue(war.getStatus() == SpaceWarStatus.Fight, RPCErrorType.ErrorDataError, "space war %d is not in war time", war.getId());
        Assertion.isTrue(war.isFight(), RPCErrorType.ErrorDataError, "space war %d is not in war time", war.getId());
        List<TroopInfo> troops = TroopService.instance.getTroopInfoList(request.userId);
        Assertion.isTrue(troops == null || troops.size() == 0, RPCErrorType.ErrorDataError, "space war user %d has troop outside, can not join other server", user.getId());
        Assertion.isTrue(WorldMapManager.instance.isCityRectClear(newNodeId), RPCErrorType.ErrorDataError, "space kingdom war %d ,user %d new city node (%d, %d) not clear", war.getId(), user.getId(),
                request.x, request.y);
        Assertion.isFalse(user.isJumpedCrossWar(), RPCErrorType.ErrorDataError, "user %d is jumped to other svr", user.getId());
        SpaceWarService.instance.joinWar(user, war, request.x, request.y);
        CityService.instance.refreshUserEffects(user);

        RPCSTWarJoinInternal.Response resp = new RPCSTWarJoinInternal.Response();
        resp.innerReq = request;
        resp.allianceBattles = AllianceBattleManager.getInstance().createAllianceBattleViewList(user);
        return resp;
    }

    @RPCMethodAnnotation(noReturn = true)
    public void leaveWar(RequestContext context, RPCSTWarLeave.Request request) {
        UserInfo user = context.getUser();
        SpaceWar war = SpaceWarService.instance.getCurrentWar();
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "space war not exists, user id %d", user.getId());
        Assertion.isTrue(SpaceWarService.instance.inSpaceWarFightTime(), RPCErrorType.ErrorDataError, "space war not exists, user id %d", user.getId());

        RPCSTWarLeaveInternal.Request jumpReq = new RPCSTWarLeaveInternal.Request();
        jumpReq.commonRequest.sid = request.commonRequest.sid;
        CrossKingdomWarService.instance.routeToSvr(context, war.getOtherSvr(), jumpReq);
    }

    private void routeErrorTip(final int toServerId, final long userId, final int sid, final int error) {
        RPCSTWarErrorTip.Request request = new RPCSTWarErrorTip.Request();
        request.error = RPCErrorType.ErrorMoveCityWithBattleTroopLimit.id();
        request.userId = userId;
        request.errorSid = sid;
        request.toServerId = toServerId;
        request.fromServerId = ConstantConfig.server_id;

        boolean success = GSService.instance.sendCrossRequest(request);
        if (!success) {
            LoggerService.debug("routeMsg stwar error toserver:{},userId:{},sid:{},request:{} ", toServerId, userId, sid, request);
        }
    }

    @RPCMethodAnnotation(auth = false)
    public RPCSTWarLeaveInternal.Response leaveWarInOther(RequestContext context, RPCSTWarLeaveInternal.Request request) {
        RPCSTWarLeaveInternal.Response resp = new RPCSTWarLeaveInternal.Response();
        WorldUser user = WorldUserManager.getInstance().getUserRead(request.userId);
        if (WorldUserManager.getInstance().hasBattleTroop(user.getId())) {
            routeErrorTip(request.fromServerId, request.userId, request.commonRequest.sid, RPCErrorType.ErrorMoveCityWithBattleTroopLimit.id());
            throw RPCExceptions.error(RPCErrorType.ErrorMoveCityWithBattleTroopLimit, "user %d is in battle", request.userId);
        } else {
            List<TroopInfo> troops = TroopService.instance.getTroopInfoList(user.getId());
            if (troops.size() > 0) {
                routeErrorTip(request.fromServerId, request.userId, request.commonRequest.sid, RPCErrorType.ErrorBattleTroopLimit.id());
            }
            Assertion.isTrue(troops.size() == 0, RPCErrorType.ErrorBattleTroopLimit, "user %d has troop out city, not allowed to leave", user.getId());
            AllianceBattle allianceBattle = AllianceBattleManager.getInstance().getAllianceBattle(user.getAllianceId());
            if (allianceBattle != null) {
                resp.allianceBattles = Lists.newArrayList(allianceBattle.getAllTroopIds().keySet());
            }
            CrossKingdomWarFightService.instance.leaveWar(Lists.newArrayList(request.userId));
        }

        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public void kickEnemy(RequestContext context, RPCSTWarKickEnemy.Request request) {
        for (long userId : request.kickUserIds) {
            UserInfo user = AccountService.instance.getUserInfo(userId);
            WorldUserManager.getInstance().refreshUser(userId);
            CrossKingdomWarService.instance.backToLocalServer(user);
            CommonResponse.updateUserSimpleView(userId);
            CommonResponse.get(user.getId()).getMessage().getUpdate().userInfo = ViewService.instance.createUserInfoView(user.getId());
            CommonResponse.get(user.getId()).getMessage().getUpdate().x = MapNode.idToX(user.getCityNodeId());
            CommonResponse.get(user.getId()).getMessage().getUpdate().y = MapNode.idToY(user.getCityNodeId());
            LoggerService.debug("back to local server user {} in attackersBackToLocalServer", user.getId());
        }
    }

    @RPCMethodAnnotation(auth = false)
    public void STWarOfficeUpdate(RequestContext context, RPCSTWarOfficerUpdate.Request request) {
        SpaceWarOfficerManager.instance.loadOtherSvrMembers();
        for (long userId : request.officers) {
            if (userId != KingdomMember.DefaultUser) {
                UserInfo user = AccountService.instance.getUserInfo(userId);
                CityService.instance.refreshUserEffects(user);
            }
        }
    }

    @RPCMethodAnnotation(auth = false)
    public void STWarSyncStatus(RequestContext context, RPCSTWarSyncStatus.Request request) {
        SpaceWar war = SpaceWarDataManager.instance.getWarMap().get(request.warId);
        if (war == null)
            return;
        war.setStatus(IdEnum.get(SpaceWarStatus.class, request.status));

        SpaceWarActivityManager.instance.updateAct();
        SpaceWarFightService.instance.updateView();
    }

    @RPCMethodAnnotation(auth = false)
    public void STWarErrorTip(RequestContext context, RPCSTWarErrorTip.Request request) {
        RPCSync.Response sync = new RPCSync.Response();
        sync.sid = request.errorSid;
        sync.success = false;
        sync.error = request.error;
        UserRequestSidTimeoutManager.instance.removeByUserAndSid(request.userId, request.errorSid);
        WorldMessageManager.instance.send(request.userId, sync);
    }

    //    @RPCMethodAnnotation(auth = false)
    //    public void stTestStartMarch(RequestContext context, RPCSTTestStartMarch.Request request) {
    //        UserInfo fromUser = AccountService.instance.getUserInfo(request.userId);
    //        Army army = ArmyService.instance.getUserArmy(request.userId);
    //
    //        UserInfo toUser = AccountService.instance.getUserInfo(request.toUserId);
    //
    //        TroopInfo defTroop1 = new TroopInfo(army.getSoldierMap());
    //        defTroop1.setUserId(fromUser.getId());
    //        TroopService.instance.create(defTroop1);
    //        TroopService.instance.startMarch(defTroop1, fromUser.getCityNodeId(), toUser.getCityNodeId(), MarchType.reinforce, null, MarchTimeType.Calc);
    //    }
    //
    //    @RPCMethodAnnotation(auth = false)
    //    public void stTestSpeedMarch(RequestContext context, RPCSTTestSpeedMarch.Request request) {
    //        UserInfo user = AccountService.instance.getUserInfo(request.userId);
    //        List<TroopInfo> troops = TroopService.instance.getTroopInfoList(user.getId());
    //        if (troops.isEmpty())
    //            return;
    //        long troopId = troops.get(0).getId();
    //
    //        ItemService.instance.useItem(user, true, GlobalType.itemMarchSpeepUp.id(), 0, String.valueOf(troopId));
    //    }

    @RPCMethodAnnotation(noReturn = true)
    public void stWarRevengeEnemy(RequestContext context, RPCSTWarRevengeEnemy.Request request) {
        Assertion.isTrue(false, "function not open!");
        UserInfo user = context.getUser();
        ViewSTWarStatus st = SpaceWarService.instance.getSTWarStatus();
        request.lastKing = CrossKingdomWarService.instance.isLastKing(user.getId());
        request.revengeStatus = st.status == STWarDisplayType.Revenge.id();
        request.toServerId = CrossKingdomWarDataManager.instance.getMinRaceServerId();
        request.fromServerId = ConstantConfig.server_id;
        SpaceWarService.instance.routeToRaceSvr(user.getId(), request, "space_war_server");
    }

    @RPCMethodAnnotation
    public RPCSTWarQueryEnemy.Response stWarQueryEnemy(RequestContext context, RPCSTWarQueryEnemy.Request request) {
        ViewSTWarStatus status = SpaceWarService.instance.getSTWarStatus();

        RPCSTWarQueryEnemy.Response resp = new RPCSTWarQueryEnemy.Response();
        resp.timeLeft = status.status == STWarDisplayType.Revenge.id() ? status.timeLeft : 0;
        resp.list = RevengeWarService.instance.queryRevengeEnemyList();
        resp.power = SpaceWarDataManager.instance.getTop100();
        return resp;
    }

    @RPCMethodAnnotation
    public RPCSTWarQueryKillScore.Response STWarQueryKillScore(RequestContext context, RPCSTWarQueryKillScore.Request request) {
        RPCSTWarQueryKillScore.Response resp = new RPCSTWarQueryKillScore.Response();
        for (Entry<Integer, Integer> ent : ConfigManager.getInstance().getStWarKillScore().entrySet()) {
            resp.list.add(ent.getKey() + 1);
            resp.list.add(ent.getValue());
        }
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public void hieronProtect(RequestContext context, RPCSTWarHieronProtect.Request request) {
        LoggerService.debug("STWar hieronProtect remote message!users={}", request.protectUserIds);
        for (long userId : request.protectUserIds) {
            UserInfo user = AccountService.instance.getUserInfo(userId);
            MapNodeManager.getInstance().syncCityNodeView(user);
        }
    }

    @RPCMethodAnnotation(noReturn = true)
    public void syncWorldUser(RequestContext context, RPCSTWarSyncWorldUser.Request request) {
        UserInfo user = context.getUser();
        if (user.isJumpedCrossWar()) {
            WorldUser worldUser = WorldUserManager.getInstance().getUserWrite(user.getId());
            if (request.cityLevel != null) {
                worldUser.setCityLevel(request.cityLevel);
            }
            if (request.effectList != null) {
                worldUser.setTechEffects(GameUtility.convertIntListToMap(request.effectList));
            }
            worldUser.update();
            LoggerService.debug("remote sync world user ! user={} ,cityLevel={}, effectMap={}", user.getId(), worldUser.getCityLevel(),
                    JsonUtils.toString(worldUser.getTechEffects()));
        }
    }

    @RPCMethodAnnotation
    public RPCSTWarHospitalReward.Response hospitalReward(RequestContext context, RPCSTWarHospitalReward.Request request) {
        UserInfo user = context.getUser();
        SpaceWarHospital hospital = SpaceWarService.instance.getSWHospital(user.getId());
        if (hospital == null) {
            // 跨天未登录的情况下，时空活动已开始，初始化活动数据
            SpaceWar war = SpaceWarService.instance.getCurrentWar();
            if (war != null && war.isFight()) {
                hospital = SpaceWarService.instance.refreshSWHospital(war, user.getId());
            }
        }
        Assertion.notNull(hospital, RPCErrorType.ErrorDataError, "user %d hospital null", user.getId());
        Assertion.isTrue(hospital.isValid() && !hospital.isRewarded(), RPCErrorType.ErrorDataError,
                "user %d hospital invalid", user.getId());
        RewardService.getInstance().giveRewards(user, GlobalConf.instance.getSpaceWarHospitalReward());
        hospital.setRewarded(true);
        SpaceWarService.instance.updateHospital(hospital);
        RPCSTWarHospitalReward.Response resp = new RPCSTWarHospitalReward.Response();
        resp.rewards = GlobalConf.instance.getSpaceWarHospitalReward();
        return resp;
    }

    @RPCMethodAnnotation
    public RPCSTWarHospitalHeal.Response hospitalHeal(RequestContext context, RPCSTWarHospitalHeal.Request request) {
        UserInfo user = context.getUser();
        MapNodeManager.getInstance().lockUser(user.getId());
        SpaceWarHospital hospital = SpaceWarService.instance.getSWHospital(user.getId());
        Assertion.notNull(hospital, RPCErrorType.ErrorDataError, "user %d hospital null", user.getId());
        Assertion.isTrue(hospital.isValid(), RPCErrorType.ErrorDataError, "user %d hospital invalid", user.getId());
        boolean useMojo = request.useMojo;
        boolean directComplete = request.directComplete;
        ItemService.instance.useItems(user, request.resItems);

        List<BuildingProduction> newProdList = Lists.newArrayList();
        for (int i = 0; i < request.productionsList.size(); i += 2) {
            newProdList.add(new BuildingProduction(request.productionsList.get(i), request.productionsList.get(i + 1)));
        }

        Map<Integer, Integer> deadMap = hospital.getDeadMap();
        Map<Integer, Integer> cureMap = new HashMap<Integer, Integer>();
        List<Reward> hospitalItem = Lists.newArrayList();
        for (BuildingProduction bp : newProdList) {
            Integer totalWounded = deadMap.get(bp.getProductionType());
            if (totalWounded == null || totalWounded < bp.getProductionCount()) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }
            Assertion.isTrue(!cureMap.containsKey(bp.getProductionType()), "soldier duplicated!user=%d, soldiers=%s",
                    user.getId(), JsonUtils.toString(request.productionsList));
            cureMap.put(bp.getProductionType(), bp.getProductionCount());
            WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(bp.getProductionType());
            hospitalItem.add(new Reward(GlobalType.spaceWarHospitalItem.id(), conf.getPopulation() * bp.getProductionCount() *
                    GlobalConf.instance.getSpaceWarHospitalCost().get(Math.min(conf.getLevel(), GlobalConf.instance.getSpaceWarHospitalCost().size() - 1))));
        }
        List<Reward> cost = WarriorConfManager.getInstance().calcHospitalCost(newProdList, (1 - GlobalConf.instance.getCureConsumPercent() / ConstantConfig.base_percent_value));

        int useTime = WarriorConfManager.getInstance().calcFinishTime(newProdList);
        useTime = (int) (useTime / (1 + CityService.instance.getUserEffectValue(user, TechEffectType.cureSpeed) / ConstantConfig.base_percent_value));
        int timeTask = useTime;
        if (directComplete) {
            cost.add(new Reward(GlobalType.mojo.getId(), RewardService.getInstance().getMojoByTime(user, useTime)));
            LoggerService.debug("RPCSTWarHospitalHeal directComplete produce  time {} cost {}", useTime, RewardUtil.to(cost));
            RewardService.getInstance().payBuyNotEnoughResource(user, cost);
        } else {
            List<ItemInfo> cureSpeedUpItem = ItemService.instance.getItems(user.getId(), GlobalType.itemCureSpeedUp.id());
            List<ItemInfo> speedUpItem = ItemService.instance.getItems(user.getId(), GlobalType.itemSpeedUp.id());
            Map<Integer, Integer> cureLevelCount = getLevelCount(cureSpeedUpItem);
            Map<Integer, Integer> levelCount = getLevelCount(speedUpItem);

            List<Reward> timeCost = Lists.newArrayList();
            // 从大时常开始匹配使用道具
            useTime = getUseTime(useTime, GlobalType.itemCureSpeedUp.id(), cureLevelCount, timeCost);
            useTime = getUseTime(useTime, GlobalType.itemSpeedUp.id(), levelCount, timeCost);
            // 补齐最后一个, 从时间小的往上找
            if (useTime > 0) {
                useTime = fixTime(useTime, GlobalType.itemCureSpeedUp.id(), cureLevelCount, timeCost);
                useTime = fixTime(useTime, GlobalType.itemSpeedUp.id(), levelCount, timeCost);
            }
            LoggerService.debug("STWarHospital hospitalHeal user {} timeCost {}", user.getId(), timeCost.toString());
            cost.addAll(timeCost);
            if (useMojo) {
                if (useTime > 0) {
                    cost.add(new Reward(GlobalType.mojo.getId(), RewardService.getInstance().getMojoByTime(user, useTime)));
                }
                RewardService.getInstance().payBuyNotEnoughResource(user, cost);
            } else {
                Assertion.isTrue(useTime == 0, RPCErrorType.ErrorDataError, "RPCSTWarHospitalHeal user %d speed item not enough",
                        user.getId());
                RewardService.getInstance().pay(user, cost);
            }
        }
        RewardService.getInstance().pay(user, hospitalItem);
        LoggerService.debug("STWarHospital hospitalHeal user {} time {}", user.getId(), timeTask);
        UserRealmTaskService.instance.recordLog(user.getId(), RealmTaskType.SpeedUp, timeTask / 60);
        EmergencyTrainingActivityService.instance.recordTask(user.getId(), GameEnums.EmergencyTrainingTaskType.healingSpeedUp, timeTask / 60);
        AllianceBountyActivityManager.instance.recordBounty(user.getId(), GameEnums.allianceBountyTaskType.healingSpeedUp.id(), timeTask / 60);
        //黑五加速
        ConnectLineActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.SPEED_UP.id(), timeTask / 60);
        BigHitActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.SPEED_UP.id(), timeTask / 60);
        //新手活动合集
        AcClActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.SPEED_UP.id(), timeTask / 60);
        BuildActivityService.instance.recordTask(user.getId(), TaskTypeEnum.SPEED_UP, timeTask / 60);
        ActivityService.instance.recordAnniCakeTask(user.getId(), TaskTypeEnum.SPEED_UP, timeTask / 60);
        UraniumWishCardActivityService.instance.recordTask(user.getId(), TaskTypeEnum.SPEED_UP, timeTask / 60);
        SurpriseBoxService.getInstance().recordTaskProgress(user.getId(), TaskTypeEnum.SPEED_UP, timeTask / 60);
        ExpeditionWarPrepareService.instance.recordPrepareTask(user.getId(), TaskTypeEnum.SPEED_UP, timeTask / 60);

        ArmyService.instance.addSoldiers(user, cureMap, "spacewar_hospital");
        hospital.healDeadMap(cureMap);
        SpaceWarService.instance.updateHospital(hospital);
        RPCSTWarHospitalHeal.Response resp = new RPCSTWarHospitalHeal.Response();
        resp.hospital = ViewService.instance.createSpaceWarHospitalView(user.getId());
        UserStatisticService.instance.refreshPower(user);
        return resp;
    }

    private Map<Integer, Integer> getLevelCount(List<ItemInfo> items) {
        Map<Integer, Integer> map = Maps.newHashMap();
        for (ItemInfo item : items) {
            map.put(item.getLevel(), item.getCount());
        }
        return map;
    }

    private int fixTime(int useTime, int gid, Map<Integer, Integer> levelCount, List<Reward> timeCost) {
        List<Integer> levels = Lists.newArrayList(levelCount.keySet());
        levels.sort(Comparator.naturalOrder());
        for (int level : levels) {
            if (useTime == 0) break;
            int itemTime = ItemConfManager.getInstance().getItemLevelConf(gid, level).getEffectValue1();
            if (levelCount.get(level) > 0 && itemTime >= useTime) {
                timeCost.add(new Reward(gid, level, 1));
                useTime = Math.max(0, useTime - itemTime);
                levelCount.put(level, levelCount.get(level) - 1);
            }
        }
        return useTime;
    }

    private int getUseTime(int useTime, int gid, Map<Integer, Integer> levelCount, List<Reward> timeCost) {
        List<Integer> levels = Lists.newArrayList(levelCount.keySet());
        levels.sort(Comparator.reverseOrder());
        for (int level : levels) {
            if (useTime == 0) break;
            int itemTime = ItemConfManager.getInstance().getItemLevelConf(gid, level).getEffectValue1();
            if (itemTime > useTime) {
                continue;
            }
            int count = Math.min(useTime / itemTime, levelCount.get(level));
            if (count > 0) {
                timeCost.add(new Reward(gid, level, count));
                useTime = Math.max(0, useTime - itemTime * count);
                levelCount.put(level, levelCount.get(level) - count);
            }
        }
        return useTime;
    }

}
