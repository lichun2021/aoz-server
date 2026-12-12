package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.AllianceHospitalManager;
import com.camelgames.doomsdayserver.ExpeditionStarManager;
import com.camelgames.doomsdayserver.GameEnums.AlliBattleSyncType;
import com.camelgames.doomsdayserver.GameEnums.BanChatType;
import com.camelgames.doomsdayserver.GameEnums.FighterSkillType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.OperateBattleType;
import com.camelgames.doomsdayserver.GameEnums.UserPromoteActiveTaskType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.BuildingProduction;
import com.camelgames.doomsdayserver.bean.Fighter;
import com.camelgames.doomsdayserver.bean.ForbidWarChat;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.allibattle.AlliBattleAppointment;
import com.camelgames.doomsdayserver.bean.allibattle.AlliBattleCostItem;
import com.camelgames.doomsdayserver.bean.allibattle.AlliBattleSpy;
import com.camelgames.doomsdayserver.bean.alliraid.AllianceRaid;
import com.camelgames.doomsdayserver.bean.chat.AlliBattleShareReport;
import com.camelgames.doomsdayserver.bean.chat.AllianceChat;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.cross.AlliBattleChallengerManager;
import com.camelgames.doomsdayserver.cross.AlliBattleDBToolManager;
import com.camelgames.doomsdayserver.cross.AlliBattleDataManager;
import com.camelgames.doomsdayserver.cross.AlliBattleLiveManager;
import com.camelgames.doomsdayserver.cross.AlliBattleWatcherManager;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.doomsdayserver.cross.bean.CrossAlliance;
import com.camelgames.doomsdayserver.cross.bean.CrossAllianceExt;
import com.camelgames.doomsdayserver.cross.bean.CrossUser;
import com.camelgames.doomsdayserver.cross.client.CrossServerProxy;
import com.camelgames.doomsdayserver.cross.schedule.AddAlliBattleReplayNumEvent;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.cmd.RPCCmdConnectBattleServer;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCrossWarMilitaryRankBoard;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCForbidWarChatOp;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetAlliBattleSpyReport;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCAppointmentAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCBackHomeAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCBarrageAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCancelMoveAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCChatInAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCChatInAlliBattleCommand;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossBattleServerTest;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossWarDeclare;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossWarDeclareInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossWarEnemyAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossWarInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossWarRefreshAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossWarReportInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossWarReportList;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossWarScoreRankBoard;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossWarSearchAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossWarShareReprotInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossWarTruce;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCEnterAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCGetAlliBattleReport;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCGetBestAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCGetKillEnemyRankBoard;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCGetRecommendAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCHealAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCJoinAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCMoveAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCQuitAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCSendAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCSpeedUpAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCSpeedUpAlliHospital;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCSpyAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCSyncAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCTransferAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCUnWatchAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCUpdateAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWatchAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWatcherEnterAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWatcherSyncAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWithdrawAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMail;
import com.camelgames.doomsdayserver.raid.AllianceRaidHandlerHelper;
import com.camelgames.doomsdayserver.raid.AllianceRaidService;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ForceTranslateAllianceChat;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AlliBattleItemService;
import com.camelgames.doomsdayserver.service.AlliBattleLiveService;
import com.camelgames.doomsdayserver.service.AlliBattleService;
import com.camelgames.doomsdayserver.service.AlliBattleSpyService;
import com.camelgames.doomsdayserver.service.AllianceDonateUnit;
import com.camelgames.doomsdayserver.service.ArmamentService;
import com.camelgames.doomsdayserver.service.ArmyService;
import com.camelgames.doomsdayserver.service.BanService;
import com.camelgames.doomsdayserver.service.ChatService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.FighterService;
import com.camelgames.doomsdayserver.service.ForbidWarChatService;
import com.camelgames.doomsdayserver.service.FunctionForbiddenManager;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.OperateLogService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.service.TitanService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.activity.common.UserPromoteTaskActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

@RPCAnnotation
public class CrossAlliBattleHandler {

    @RPCMethodAnnotation(noReturn = true)
    public void crossWarInfo(RequestContext context, RPCCrossWarInfo.Request request) {
        AlliBattleWatcherManager.unwatch(context.getUser().getId());
        request.allianceId = context.getUser().getAllianceId();
        routeMsg(context.getUser().getId(), request);
    }

    @RPCMethodAnnotation(noReturn = true)
    public void crossWarRefreshAlliance(RequestContext context, RPCCrossWarRefreshAlliance.Request request) {
        routeMsg(context.getUser().getId(), request);
    }

    @RPCMethodAnnotation(noReturn = true)
    public void crossWarSearchAlliance(RequestContext context, RPCCrossWarSearchAlliance.Request request) {
    	Assertion.isTrue(request.keyword.length() >= 3, RPCErrorType.ErrorAllianceNameLengthLimit, "search name error %d",request.keyword.length());
        routeMsg(context.getUser().getId(), request);
    }

    @RPCMethodAnnotation(noReturn = true)
    public void crossWarEnemyAlliance(RequestContext context, RPCCrossWarEnemyAlliance.Request request) {
        routeMsg(context.getUser().getId(), request);
    }

    @RPCMethodAnnotation(noReturn = true)
    public void crossWarTruce(RequestContext context, RPCCrossWarTruce.Request request) {
        UserInfo user = context.getUser();
        request.isAllianceLeader = AllianceService.instance.isAllianceLeader(user.getId());
        routeMsg(context.getUser().getId(), request);
    }

    @RPCMethodAnnotation(noReturn = true)
    public void crossWarDeclare(RequestContext context, RPCCrossWarDeclare.Request request) {
        UserInfo user = context.getUser();
        request.isAllianceLeader = AllianceService.instance.isAllianceLeader(user.getId());
        routeMsg(user.getId(), request);
    }

    @RPCMethodAnnotation(noReturn = true)
    public void getCrossWarReplay(RequestContext context, RPCCrossWarReportInfo.Request request) {
        AllianceRaid raid = AllianceRaidService.instance.getRaidById(request.reportId);
        if (raid == null) {
            AlliBattleShareReport report = ChatService.instance.findAlliBattleShareReport(request.reportId);
            if (report != null) {
                RPCCrossWarReportInfo.Response resp = report.toReportInfo();
                resp.sid = context.getCurrentRequest().commonRequest.sid;
                resp.success = true;
                WorldMessageManager.instance.send(context.getUser().getId(), resp);
                ScheduleEventManager.instance.submit(new AddAlliBattleReplayNumEvent(context.getUser().getId(), request.reportId));
            } else {
                // 一个userId 1分钟内只能针对一个allianceId call 一次
                // 两次操作之间必须等待5秒
                long userId = context.getUser().getId();
                Assertion.isFalse(AllianceService.instance.isReportInClickCD(userId, request.reportId), RPCErrorType.ErrorAllianceBattleReportInCD, "crossWarReport in clickcd user:%s,warId:%s",
                        userId, request.reportId);
                Assertion.isFalse(AllianceService.instance.isReportGetInCD(userId, request.reportId), RPCErrorType.ErrorAllianceBattleReportInCD, "crossWarReport incd user:%s,warId:%s", userId,
                        request.reportId);
                routeMsg(userId, request);
            }
        } else {
            AllianceRaidHandlerHelper.getAlliPveReplay(context, request);
        }
    }

    @RPCMethodAnnotation(noReturn = true)
    public void crossWarReportList(RequestContext context, RPCCrossWarReportList.Request request) {
        routeMsg(context.getUser().getId(), request);
    }

    @RPCMethodAnnotation(auth = false)
    public RPCCrossWarMilitaryRankBoard.Response crossWarMilitaryRankBoard(RequestContext context, RPCCrossWarMilitaryRankBoard.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getId());

        RPCCrossWarMilitaryRankBoard.Response response = new RPCCrossWarMilitaryRankBoard.Response();
        Set<Long> members = AllianceService.instance.getAllianceMemberIdList(user.getAllianceId());
        AllianceDonateUnit unit = new AllianceDonateUnit(user.getAllianceId());
        for (long userId : members) {
            UserInfo temp = AccountService.instance.getUserInfo(userId);
            int militaryLevel = temp != null ? temp.getMilitaryLevel() : UserInfo.DefaultMilitaryLevel;
            int militaryXp = temp != null ? temp.getMilitaryXp() : UserInfo.DefaultMilitaryXp;

            unit.update(userId, militaryLevel, militaryXp);
        }

        int index = 0;
        List<Long> allranks = unit.getRanks();
        for (long userId : allranks) {
            ViewUserSimple vus = ViewService.instance.createUserInfoViewByOthers(userId);
            if (vus != null) {
                vus.commonRankIndex = index;
                vus.militaryLevel = (int) unit.getScore(userId);
                vus.militaryXp = ViewService.instance.calcMilitartXp((int) unit.getScore(userId), unit.getScore2(userId));

                response.ranks.add(vus);
                index++;
            }
        }
        return response;
    }

    @RPCMethodAnnotation()
    public RPCCrossWarScoreRankBoard.Response crossWarScoreRankBoard(RequestContext context, RPCCrossWarScoreRankBoard.Request request) {
        UserInfo user = context.getUser();
        boolean star = request.star != null && request.star == 0;
        int starId = ExpeditionStarManager.getStarId(ConstantConfig.server_id);
        int minSvr = ExpeditionStarManager.getStarMinServer(starId);
        int maxSvr = ExpeditionStarManager.getStarMaxServer(starId);
        String top100Sql = "";
        if (star) {
            top100Sql = "select ca.*, cae.score from " + CrossAlliance.EntryTableName + " ca, " + CrossAllianceExt.EntryTableName + " cae where ca.id=cae.id and ca.server_id>=" + minSvr
                    + " and ca.server_id<=" + maxSvr + " order by cae.score desc, cae.id asc limit 100";
        } else {
            top100Sql = "select ca.*, cae.score from " + CrossAlliance.EntryTableName + " ca, " + CrossAllianceExt.EntryTableName + " cae where ca.id=cae.id order by cae.score desc, id asc limit 100";
        }

        int rank = 1;
        int selfRank = -1;
        List<ViewAlliance> views = Lists.newArrayList();
        JdbcDBTool dbTool = AlliBattleDBToolManager.instance.getReadDbTool();
        List<Map> rows = dbTool.getList(top100Sql, new Object[] {});
        for (Map resultItem : rows) {
            long allianceId = ((Number) resultItem.get("id")).longValue();
            String flag = resultItem.get("flag").toString();
            long custom_flag = ((Number) resultItem.get("custom_flag")).longValue();
            int custom_flag_effect = ((Number) resultItem.get("custom_flag_effect")).intValue();

            ViewAlliance view = new ViewAlliance();
            view.id = allianceId;
            view.shortName = resultItem.get("short_name").toString();
            view.name = resultItem.get("name").toString();
            view.flag = AllianceService.instance.getFlag(flag, custom_flag, custom_flag_effect);
            view.serverId = ((Number) resultItem.get("server_id")).intValue();
            view.crossWarRank = rank;
            view.crossWarScore = ((Number) resultItem.get("score")).intValue();
            view.globalChallengerRank = AlliBattleChallengerManager.instance.getAlliChallenger(allianceId, view.crossWarScore);
            if (user.getAllianceId() == allianceId) {
                selfRank = rank;
            }
            views.add(view);
            rank++;
        }
        if (user.hasAlliance()) {
            CrossAllianceExt ext = dbTool.get(CrossAllianceExt.class, user.getAllianceId());
            if (ext != null) {
                String selfSql = "";
                if (star) {
                    selfSql = "select count(1) from " + CrossAlliance.EntryTableName + " ca, " + CrossAllianceExt.EntryTableName + " cae where ca.id=cae.id and ca.server_id>=" + minSvr
                            + " and ca.server_id<=" + maxSvr + " and score>" + ext.getScore();
                } else {
                    selfSql = "select count(1) from " + CrossAllianceExt.EntryTableName + " where score>" + ext.getScore();
                }
                selfRank = dbTool.getJdbcTemplate().queryForInt(selfSql) + 1;
            }
        }

        RPCCrossWarScoreRankBoard.Response resp = new RPCCrossWarScoreRankBoard.Response();
        resp.ranks = views;
        if (selfRank > 0) {
            resp.selfRank = selfRank;
        }
        return resp;
    }

    @RPCMethodAnnotation(noReturn = true)
    public void backHomeAlliBattle(RequestContext context, RPCBackHomeAlliBattle.Request request) {
        AlliBattleSyncType syncType = context.getBattleFieldSyncType();
        if (syncType == AlliBattleSyncType.battle) {
            routeMsg(context.getUser().getId(), request);
        } else if (syncType == AlliBattleSyncType.raid) {
            AllianceRaidHandlerHelper.backHomeAlliBattle(context, request);
        }
    }

    @RPCMethodAnnotation(noReturn = true)
    public void cancelMoveAlliBattle(RequestContext context, RPCCancelMoveAlliBattle.Request request) {
        UserInfo user = context.getUser();
        AlliBattleSyncType syncType = context.getBattleFieldSyncType();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getId());
        if (syncType == AlliBattleSyncType.battle) {
            List<Reward> cost = AlliBattleItemService.instance.getCostItem(user, request.useMojo, request.gid, request.level, request.count);
            RewardService.getInstance().pay(user, cost);
            fillCostRequest(request, user, cost);

            routeMsg(context.getUser().getId(), request);
        } else if (syncType == AlliBattleSyncType.raid) {
            AllianceRaidHandlerHelper.cancelMoveAlliBattle(context, request);
        }
    }

    @RPCMethodAnnotation(noReturn = true)
    public void healAlliBattle(RequestContext context, RPCHealAlliBattle.Request request) {
        UserInfo user = context.getUser();
        AlliBattleSyncType syncType = context.getBattleFieldSyncType();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getId());
        if (syncType == AlliBattleSyncType.battle) {
            Map<Integer, Integer> treatment = GameUtility.convertIntListToMap(request.soldiers);

            List<BuildingProduction> prods = Lists.newArrayList();
            for (Entry<Integer, Integer> ent : treatment.entrySet()) {
                prods.add(new BuildingProduction(ent.getKey(), ent.getValue()));
            }

            // 只消耗时间
            List<Reward> cost = Lists.newArrayList();
            int useTime = AllianceHospitalManager.calcHealCost(user, prods, request.directComplete, cost);
            RewardService.getInstance().pay(user, cost);

            // 计算盟战下消耗的资源和时间, 盟战中治疗消耗比正常治疗的比率(包括资源和时间)
            fillCostRequest(request, user, cost);

            request.finishTime = Time.nowInt() + useTime;

            routeMsg(user.getId(), request);
        } else if (syncType == AlliBattleSyncType.raid) {
            AllianceRaidHandlerHelper.healAlliBattle(context, request);
        }
    }

    @RPCMethodAnnotation(noReturn = true)
    public void joinAlliBattle(RequestContext context, RPCJoinAlliBattle.Request request) {
        UserInfo user = context.getUser();
        AlliBattleSyncType syncType = context.getBattleFieldSyncType();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getId());

        SpaceWarService.instance.checkJoinSpecialWarLimit1(user);
        Assertion.isFalse(LegendWarService.instance.isUserJoinWar(user.getId()), RPCErrorType.ErrorLegendWarLimit, "user %d is join legend war", user.getId());
//        Assertion.isFalse(ExpeditionWarService.instance.isUserJoinWar(user.getId()), RPCErrorType.ErrorLegendWarLimit, "user %d is join expedition war", user.getId());

        if (syncType == AlliBattleSyncType.battle) {
            AllianceMember member = AllianceService.instance.getAllianceMember(user.getAllianceId(), user.getId());
            Assertion.isTrue(Time.nowInt() - member.getJoinTime() >= GlobalConf.instance.getAllianceMemberJoinAlliBattleTimeLimit(), RPCErrorType.ErrorAllianceBattleJoinTimeLimit,
                    " user %d not alliance time limit", user.getId());

            request.soldiers = GameUtility.convertMapToIntList(ArmyService.instance.getUserArmySoldiers(user.getId()));
            List<Integer> techs = BattleService.instance.getBattleEffects(user.getId(), true, true);
            techs.addAll(BattleService.instance.getPVPOnlyEffects(user.getId()));
            request.techs = techs;
            request.cityLevel = CityService.instance.getCityLevel(user.getId());
            request.titanBattleInfo = TitanService.instance.getTitanBattleInfo(user.getId());
            request.titanSkinBattleInfo = TitanService.instance.getTitanSkinBattleInfo(user.getId());
            request.armamentBattleInfo = ArmamentService.instance.getSkillBattleInfo(user.getId());
            request.fighterTech = FighterService.instance.getAllFighterSkillEffect(user.getId(),FighterSkillType.passive);
            request.fighterBattleInfo = FighterService.instance.getAllFighterSkillEffect(user.getId(), FighterSkillType.active);
            request.fighterAdvanceLevels = FighterService.instance.getAllFighterAdvanceLevel(user.getId());
            request.fighterSkinGid = FighterService.instance.getAllFighterSkinGid(user.getId());
            routeMsg(user.getId(), request);
            UserPromoteTaskActivityManager.instance.addUserPromoteTaskActivityScore(context.getUser(), UserPromoteActiveTaskType.alliancewar, 1);
            OperateLogService.instance.logBattle(user.getId(), OperateBattleType.EliteWar);
        } else if (syncType == AlliBattleSyncType.raid) {

            AllianceRaidHandlerHelper.joinAlliBattle(context, request);
            UserPromoteTaskActivityManager.instance.addUserPromoteTaskActivityScore(context.getUser(), UserPromoteActiveTaskType.AllianceRaid, 1);
            OperateLogService.instance.logBattle(user.getId(), OperateBattleType.EliteAdvanture);
        }
    }

    @RPCMethodAnnotation(noReturn = true)
    public void moveAlliBattle(RequestContext context, RPCMoveAlliBattle.Request request) {
        UserInfo user = context.getUser();
        AlliBattleSyncType syncType = context.getBattleFieldSyncType();
        if (syncType == AlliBattleSyncType.battle) {
            routeMsg(user.getId(), request);
        } else if (syncType == AlliBattleSyncType.raid) {
            AllianceRaidHandlerHelper.moveAlliBattle(context, request);
        }
    }

    @RPCMethodAnnotation(noReturn = true)
    public void sendAlliBattle(RequestContext context, RPCSendAlliBattle.Request request) {
        UserInfo user = context.getUser();
        Long fighterId = request.fighterId;
        if (fighterId != null) {
             Fighter fighter = FighterService.instance.getUserFighterById(user.getId(), fighterId);
             if (fighter != null) {
                 request.fighterNumber = fighter.getNumber();
             }
        }
        AlliBattleSyncType syncType = context.getBattleFieldSyncType();
        if (syncType == AlliBattleSyncType.battle) {
            request.troopSoliderLimit = TroopService.instance.getTroopSoliderCountLimit(user, true);
            routeMsg(user.getId(), request);
        } else if (syncType == AlliBattleSyncType.raid) {
            AllianceRaidHandlerHelper.sendAlliBattle(context, request);
        }
    }

    @RPCMethodAnnotation(noReturn = true)
    public void speedUpAlliBattle(RequestContext context, RPCSpeedUpAlliBattle.Request request) {
        UserInfo user = context.getUser();
        AlliBattleSyncType syncType = context.getBattleFieldSyncType();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getId());
        LoggerService.trace("speedupAlliBattle type:{}", syncType);
        if (syncType == AlliBattleSyncType.battle) {
            List<Reward> cost = AlliBattleItemService.instance.getCostItem(user, request.useMojo, request.gid, request.level, request.count);
            RewardService.getInstance().pay(user, cost);
            fillCostRequest(request, user, cost);
            routeMsg(context.getUser().getId(), request);
        } else if (syncType == AlliBattleSyncType.raid) {
            AllianceRaidHandlerHelper.speedUpAlliBattle(context, request);
        }
    }

    @RPCMethodAnnotation(noReturn = true)
    public void spyAlliBattle(RequestContext context, RPCSpyAlliBattle.Request request) {
        UserInfo user = context.getUser();
        AlliBattleSyncType syncType = context.getBattleFieldSyncType();
       if (syncType == AlliBattleSyncType.battle) {
            Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getId());

            List<Reward> cost = AlliBattleItemService.instance.getCostItem(user, request.useMojo, GlobalType.itemSpyEye.id(), 0, 1);
            RewardService.getInstance().pay(user, cost);
            fillCostRequest(request, user, cost);

            routeMsg(context.getUser().getId(), request);
        } else if (syncType == AlliBattleSyncType.raid) {
            AllianceRaidHandlerHelper.spyAlliBattle(context, request);
        }
    }

    @RPCMethodAnnotation(noReturn = true)
    public void syncAlliBattle(RequestContext context, RPCSyncAlliBattle.Request request) {
        UserInfo user = context.getUser();
        AlliBattleSyncType syncType = AllianceRaidService.instance.getWarType(request.warId);
        if (syncType == AlliBattleSyncType.raid) {
            AllianceRaidHandlerHelper.syncAlliBattle(context, request);
        } else {
            routeMsg(user.getId(), request);
        }
    }

    @RPCMethodAnnotation(noReturn = true)
    public void unWatchAlliBattle(RequestContext context, RPCUnWatchAlliBattle.Request request) {
        AlliBattleSyncType syncType = context.getBattleFieldSyncType();
        if (syncType == AlliBattleSyncType.raid) {
            AllianceRaidHandlerHelper.unWatchAlliBattle(context, request);
        } else {
            routeMsg(context.getUser().getId(), request);
        }
    }

    @RPCMethodAnnotation(noReturn = true)
    public void updateAlliBattle(RequestContext context, RPCUpdateAlliBattle.Request request) {
        AlliBattleSyncType syncType = context.getBattleFieldSyncType();
        if (syncType == AlliBattleSyncType.battle) {
            routeMsg(context.getUser().getId(), request);
        } else if (syncType == AlliBattleSyncType.raid) {
            AllianceRaidHandlerHelper.updateAlliBattle(context, request);
        }
    }

    @RPCMethodAnnotation(noReturn = true)
    public void watchAlliBattle(RequestContext context, RPCWatchAlliBattle.Request request) {
        AlliBattleSyncType syncType = context.getBattleFieldSyncType();
        if (syncType == AlliBattleSyncType.battle) {
            routeMsg(context.getUser().getId(), request);
        } else if (syncType == AlliBattleSyncType.raid) {
            AllianceRaidHandlerHelper.watchAlliBattle(context, request);
        }
    }

    @RPCMethodAnnotation(noReturn = true)
    public void quitAlliBattle(RequestContext context, RPCQuitAlliBattle.Request request) {
        UserInfo userInfo = context.getUser();
        AlliBattleSyncType syncType = context.getBattleFieldSyncType();
        if (syncType == AlliBattleSyncType.battle) {
            UserInfoExt userExtr = AccountExtService.instance.findUserInfoExt(userInfo.getId());
            userExtr.resetBattleField();
            AccountExtService.instance.update(userExtr);

            AlliBattleWatcherManager.unwatch(userInfo.getId());

            WorldUser user = WorldUserManager.getInstance().getUserWrite(userInfo.getId());
            if (user != null) {
                AlliBattleDataManager.instance.setAlliBattleOffline(user.getId());
            }
            routeMsg(userInfo.getId(), request);
        } else if (syncType == AlliBattleSyncType.raid) {
            AllianceRaidHandlerHelper.quitAlliBattle(context, request);
        }
    }

    @RPCMethodAnnotation(noReturn = true)
    public void withdrawAlliBattle(RequestContext context, RPCWithdrawAlliBattle.Request request) {
        UserInfo user = context.getUser();
        AlliBattleSyncType syncType = context.getBattleFieldSyncType();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getId());
        if (syncType == AlliBattleSyncType.battle) {
            List<Reward> cost = AlliBattleItemService.instance.getCostItem(user, request.useMojo, GlobalType.itemWithdrawalCard.id(), 0, 1);
            RewardService.getInstance().pay(user, cost);
            fillCostRequest(request, user, cost);

            routeMsg(context.getUser().getId(), request);
        } else if (syncType == AlliBattleSyncType.raid) {
            AllianceRaidHandlerHelper.withdrawAlliBattle(context, request);
        }
    }

    @RPCMethodAnnotation(noReturn = true)
    public void connectBattleServer(RequestContext context, RPCCmdConnectBattleServer.Request request) {
        RPCCrossBattleServerTest.Request crossRequest = new RPCCrossBattleServerTest.Request();

        crossRequest.toServerId = request.battleServerId;
        crossRequest.userId = context.getUser().getId();
        crossRequest.fromServerId = ConstantConfig.server_id;
        crossRequest.commonRequest.sid = RPCAction.cmdConnectBattleServer.id();
        crossRequest.msg = "hello this is a test msg";

        CrossServerProxy.instance.sendMessage(crossRequest);
    }

    public static Set<Integer> action_noneed_sync = new HashSet<Integer>();
    public static Set<Integer> action_noneed_sync_min_battle_server = Sets.newHashSet();
    public static Set<Integer> action_watch_allibattle = Sets.newHashSet();
    static {
        action_noneed_sync.add(RPCAction.crossWarReportInfo.id());
        action_noneed_sync.add(RPCAction.syncAlliBattle.id());
        action_noneed_sync.add(RPCAction.enterAlliBattle.id());
        action_noneed_sync.add(RPCAction.watcherEnterAlliBattle.id());
        action_noneed_sync.add(RPCAction.watcherSyncAlliBattle.id());
        action_noneed_sync.add(RPCAction.barrageAlliBattle.id());

        action_watch_allibattle.add(RPCAction.watcherEnterAlliBattle.id());
        action_watch_allibattle.add(RPCAction.watcherSyncAlliBattle.id());
        action_watch_allibattle.add(RPCAction.barrageAlliBattle.id());

        List<RPCAction> acts = Lists.newArrayList(RPCAction.crossWarDeclare, RPCAction.crossWarInfo, RPCAction.crossWarRefreshAlliance, RPCAction.crossWarSearchAlliance,
                RPCAction.crossWarEnemyAlliance, RPCAction.crossWarTruce, RPCAction.crossWarReportList, RPCAction.crossWarScoreRankBoard, RPCAction.getAlliBattleReport, RPCAction.crossWarDeclareInfo,
                RPCAction.getKillEnemyRankBoard, RPCAction.crossWarShareReport);

        for (RPCAction act : acts) {
            action_noneed_sync.add(act.id());
            action_noneed_sync_min_battle_server.add(act.id());
        }
    }

    public void routeMsg(long userId, AlliBattleRequestMessage request) {
        request.sendTimestamp = Time.nowLong();
        WorldUser worldUser = WorldUserManager.getInstance().getUserWrite(userId);
        int battleServerId = 0;
        if (action_watch_allibattle.contains(request.getAction())) {
            Long requestWarId = 0l;
            RPCAction act = IdEnum.get(RPCAction.class, request.getAction());
            switch (act) {
            case watcherEnterAlliBattle:
                requestWarId = ((RPCWatcherEnterAlliBattle.Request) request).warId;
                break;
            case watcherSyncAlliBattle:
                requestWarId = ((RPCWatcherSyncAlliBattle.Request) request).warId;
                break;
            case barrageAlliBattle:
                requestWarId = ((RPCBarrageAlliBattle.Request) request).warId;
                break;
            }
            AlliBattle war = AlliBattleLiveManager.instance.findRecommentWar(requestWarId);
            if (war == null) {
                war = AlliBattleLiveManager.instance.findAppointmentWar(requestWarId);
            }
            if (war == null) {
                LoggerService.debug("user {} watcher allibattle {} not found in live", userId, requestWarId);
            } else {
                battleServerId = war.getBattleServerId();
            }
        } else if (action_noneed_sync_min_battle_server.contains(request.getAction())) {
            battleServerId = AlliBattleDataManager.instance.getNormalCrossServerId();
        } else if (request.getAction() == RPCAction.crossWarReportInfo.id()) {
            RPCCrossWarReportInfo.Request reportRequest = (RPCCrossWarReportInfo.Request) request;
            battleServerId = AlliBattleDataManager.instance.getNormalCrossServerId();
            reportRequest.allianceId = worldUser.getAllianceId();// 增加联盟id,没有资格参加盟战的用户也可以看盟战录像
        } else {
            battleServerId = AlliBattleDataManager.instance.getCurrentBattleServerId(userId);
        }

        int sid = request.commonRequest.sid;
        if (battleServerId <= 0) {
            // 当全部盟战都处于结束状态就会出现battleServerId为0的情况
            LoggerService.debug("routeMsg error battleServer:{},userId:{},sid:{},request:{}", battleServerId, userId, sid, request);
            if (request.getAction() == RPCAction.syncAlliBattle.id()) {
                // 战斗结束后10秒钟内返回 data error
                boolean syncIn10Sec = AlliBattleDataManager.instance.isSyncAlliBattleAfter10Sec(worldUser.getAllianceId());
                if (syncIn10Sec) {
                    LoggerService.debug("routeMsg error battleServer:{},userId:{},sid:{},request:{} sync after battle in 10 seconds", battleServerId, userId, sid, request);
                    WorldMessageManager.instance.send(userId, AlliBattleService.instance.getTcpForwardErrorResponse(sid, request.getAction(), Time.nowLong(), RPCErrorType.ErrorDataError));
                } else {
                    WorldMessageManager.instance.send(userId, AlliBattleService.instance.getTcpForwardErrorResponse(sid, request.getAction(), Time.nowLong(),
                            RPCErrorType.ErrorAllianceBattleAlreadyEnd));
                }
            } else {
                WorldMessageManager.instance.send(userId, AlliBattleService.instance.getTcpForwardErrorResponse(sid, request.getAction(), Time.nowLong(), RPCErrorType.ErrorDataError));
            }
        } else {
            boolean valid = true;

            if (!action_watch_allibattle.contains(request.getAction())) {
                CrossUser cu = AlliBattleDataManager.instance.findCrossUser(userId);
                if (cu == null) {
                    valid = false;
                } else {
                    if (cu.getAllianceId() == AllianceInfo.NO_ALLIANCE) {
                        valid = false;
                    }
                    CrossAlliance ca = AlliBattleDataManager.instance.findCrossAlliance(cu.getAllianceId());
                    if (ca == null || ca.isDismiss()) {
                        valid = false;
                    }
                }

            }
            if (!valid && RPCAction.crossWarReportInfo.id() == request.getAction()) {
                valid = true;
            }
            if (!valid) {
                RPCErrorType err = RPCErrorType.ErrorAllianceBattlePowerLimit;
//                if (request.getAction() == RPCAction.crossWarInfo.id()) { // 特殊处理
//                    err = RPCErrorType.ErrorDataError;
//                }
                LoggerService.debug("routeMsg error battleServer:{},userId:{},sid:{},request:{} inactive cross_user not exist", battleServerId, userId, sid, request);
                WorldMessageManager.instance.send(userId, AlliBattleService.instance.getTcpForwardErrorResponse(sid, request.getAction(), Time.nowLong(), err));
            } else {
                if (!CrossServerProxy.instance.isActive(battleServerId)) {
                    LoggerService.debug("routeMsg error battleServer:{},userId:{},sid:{},request:{} inactive", battleServerId, userId, sid, request);
                    WorldMessageManager.instance.send(userId, AlliBattleService.instance.getTcpForwardErrorResponse(sid, request.getAction(), Time.nowLong(),
                            RPCErrorType.ErrorAllianceBattleServerMaintain));
                } else {
                    long userLastSyncAlliBattleTime = AlliBattleDataManager.instance.getLastSyncAlliBattleTime(userId);
                    long battleServerConnectTime = CrossServerProxy.instance.getAlliBattleServerConnectTime(battleServerId);
                    boolean needSync = userLastSyncAlliBattleTime < battleServerConnectTime;
                    // 如果最近一次syncAlliBattle前 战斗服连接重连,那么用户必须重新做一次syncAlliBattle
                    if (!action_noneed_sync.contains(request.getAction()) && needSync) {
                        LoggerService.debug("routeMsg error action:{},userId:{},lastSyncAlliBattleTime:{},battleServerConnectTime:{}", request.getAction(), userId, userLastSyncAlliBattleTime,
                                battleServerConnectTime);
                        WorldMessageManager.instance.send(userId, AlliBattleService.instance.getTcpForwardErrorResponse(sid, request.getAction(), Time.nowLong(), RPCErrorType.ErrorDataError));
                        // 这次尝试发一次sync?
                        AlliBattleDataManager.instance.proxySyncAlliBattle(userId, battleServerId);
                    } else {
                        request.fromServerId = ConstantConfig.server_id;
                        request.userId = userId;
                        request.toServerId = battleServerId;

                        // 通过routeMsg 转发的request需要做记录,当战斗服的返回数据后,一并发送给客户端
                        boolean sendSuccess = CrossServerProxy.instance.sendMessage(request);
                        if (!sendSuccess) {
                            WorldMessageManager.instance.send(userId, AlliBattleService.instance.getTcpForwardErrorResponse(sid, request.getAction(), Time.nowLong(),
                                    RPCErrorType.ErrorAllianceBattleServerMaintain));
                        }
                    }
                }
            }
        }
    }

    @RPCMethodAnnotation(noReturn = true)
    public void speedUpAlliHospital(RequestContext context, RPCSpeedUpAlliHospital.Request request) {
        UserInfo user = context.getUser();
        AlliBattleSyncType syncType = context.getBattleFieldSyncType();
        if (syncType == AlliBattleSyncType.battle) {
            request.currentMojo = user.getMojoAndFreeMojo();
            ItemInfo item = ItemService.instance.getItem(user.getId(), request.gid, request.level);
            request.currentCount = item == null ? 0 : item.getCount();
            routeMsg(user.getId(), request);
        } else if (syncType == AlliBattleSyncType.raid) {
            AllianceRaidHandlerHelper.speedUpAlliHospital(context, request);
        }
    }

    @RPCMethodAnnotation
    public RPCChatInAlliBattle.Response chatInAlliBattle(RequestContext context, RPCChatInAlliBattle.Request request) {
        RPCChatInAlliBattle.Response resp = new RPCChatInAlliBattle.Response();
        if (Strings.isNullOrEmpty(request.message)) {
            return resp;
        }
        UserInfo user = context.getUser();
        FunctionForbiddenManager.instance.check(user.getId(), FunctionForbiddenManager.BATTLE_CHAT);
        AlliBattleSyncType syncType = context.getBattleFieldSyncType();
        Assertion.isFalse(BanService.instance.isSystemBanChat(user, BanChatType.AllianceChat), RPCErrorType.ErrorBanUserChat, "user %d is a ban user", user.getId());

        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getId());
        
        ForbidWarChatService.instance.checkForbid(user, context.getBattleFieldWarId(), context.getBattleFieldSyncType().id());
        
        String newStr = request.message;
        Assertion.isTrue(newStr.length() <= 10000, RPCErrorType.ErrorDataError, "alliance chat content length bigger than %d char", 10000);
        AllianceChat chatMsg = ChatService.instance.addAlliBattleMessage(user, newStr, request.atUserId, request.gif);
        if (SystemConfigService.instance.isForceTranslateCN() && user.getLanguage() != GameLanguage.zh_CN) {
            RequestContext.addOutLinkEvent(new ForceTranslateAllianceChat(chatMsg));
        } else {
            ChatService.instance.pushAllianceChatToAlliance(chatMsg, true);
        }
        ChatService.instance.addGifLog(user.getId(), request.gif);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCChatInAlliBattleCommand.Response chatInAlliBattleCommand(RequestContext context, RPCChatInAlliBattleCommand.Request request) {
        RPCChatInAlliBattleCommand.Response resp = new RPCChatInAlliBattleCommand.Response();
        if (Strings.isNullOrEmpty(request.message)) {
            return resp;
        }
        UserInfo user = context.getUser();
        AlliBattleSyncType syncType = context.getBattleFieldSyncType();
        Assertion.isFalse(BanService.instance.isSystemBanChat(user, BanChatType.AllianceChat), RPCErrorType.ErrorBanUserChat, "user %d is a ban user", user.getId());

        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getId());

        ForbidWarChatService.instance.checkForbid(user, context.getBattleFieldWarId(), context.getBattleFieldSyncType().id());
        
        String newStr = request.message;
        Assertion.isTrue(newStr.length() <= 10000, RPCErrorType.ErrorDataError, "alliance chat content length bigger than %d char", 10000);
        AllianceChat chatMsg = ChatService.instance.addAlliBattleCommandMessage(user, newStr, request.commandType);
        ChatService.instance.pushAllianceChatToAlliance(chatMsg);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCGetAlliBattleSpyReport.Response getAlliBattleSpyReport(RequestContext context, RPCGetAlliBattleSpyReport.Request request) {
        AlliBattleSpy spy = AlliBattleSpyService.instance.findById(request.id);
        Assertion.notNull(spy, RPCErrorType.ErrorMailDoesNotExists, "");

        ViewMail mail = AlliBattleSpyService.instance.createSpyMail(spy);
        Assertion.notNull(mail, RPCErrorType.ErrorMailDoesNotExists, "");

        RPCGetAlliBattleSpyReport.Response response = new RPCGetAlliBattleSpyReport.Response();
        response.mail = mail;
        return response;
    }

    @RPCMethodAnnotation(noReturn = true)
    public void getAlliBattleReport(RequestContext context, RPCGetAlliBattleReport.Request request) {
        AlliBattleSyncType syncType = context.getBattleFieldSyncType();
        if (syncType == AlliBattleSyncType.battle) {
            routeMsg(context.getUser().getId(), request);
        } else if (syncType == AlliBattleSyncType.raid) {
            AllianceRaidHandlerHelper.getAlliBattleReport(context, request);
        }
    }

    @RPCMethodAnnotation(noReturn = true)
    public void crossWarDeclareInfo(RequestContext context, RPCCrossWarDeclareInfo.Request request) {
        routeMsg(context.getUser().getId(), request);
    }

    @RPCMethodAnnotation(noReturn = true)
    public void transferAlliBattle(RequestContext context, RPCTransferAlliBattle.Request request) {
        AlliBattleSyncType syncType = context.getBattleFieldSyncType();
        if (syncType == AlliBattleSyncType.battle) {
            routeMsg(context.getUser().getId(), request);
        } else {
            AllianceRaidHandlerHelper.transferAlliBattle(context, request);
        }
    }

    private void fillCostRequest(AlliBattleRequestMessage request, UserInfo user, List<Reward> cost) {
        AlliBattleCostItem costItem = AlliBattleItemService.instance.addCostItemLog(user, cost, request.getClass().getSimpleName());
        if (costItem != null) {
            request.costRecordId = costItem.getId();
            request.costItems = costItem.getCostItem();
        }
    }

    @RPCMethodAnnotation(noReturn = true)
    public void enterAlliBattle(RequestContext context, RPCEnterAlliBattle.Request request) {
        AlliBattleSyncType syncType = AllianceRaidService.instance.getWarType(request.warId);
        if (syncType == AlliBattleSyncType.raid) {
            AllianceRaidHandlerHelper.enterAlliBattle(context, request);
        } else {
            routeMsg(context.getUser().getId(), request);
        }
    }

    @RPCMethodAnnotation(noReturn = true)
    public void getKillEnemyRankBoard(RequestContext context, RPCGetKillEnemyRankBoard.Request request) {
        AllianceRaid raid = AllianceRaidService.instance.getRaidById(request.warId);
        if (raid == null) {
            routeMsg(context.getUser().getId(), request);
        } else {
            AllianceRaidHandlerHelper.getKillEnemyRankBoard(context, request);
        }
    }

    @RPCMethodAnnotation(noReturn = true)
    public void crossWarShareReport(RequestContext context, RPCCrossWarShareReprotInfo.Request request) {
        request.allianceId = context.getUser().getAllianceId();
        routeMsg(context.getUser().getId(), request);
    }

    @RPCMethodAnnotation
    public RPCGetRecommendAlliBattle.Response getRecommendAlliBattle(RequestContext context, RPCGetRecommendAlliBattle.Request request) {
        UserInfo user = context.getUser();
        RPCGetRecommendAlliBattle.Response resp = new RPCGetRecommendAlliBattle.Response();
        if (request.appointment != null && request.appointment == 1) {
            resp.lives = AlliBattleLiveManager.instance.queryAppointment(user.getId());
        } else {
            resp.lives = AlliBattleLiveManager.instance.queryRecommend(user.getId());
        }
        return resp;
    }

    @RPCMethodAnnotation
    public void appointmentAlliBattle(RequestContext context, RPCAppointmentAlliBattle.Request request) {
        UserInfo user = context.getUser();
        if (request.appointment != null && request.appointment) {
            AlliBattle war = AlliBattleLiveManager.instance.findRecommentWar(request.warId);
            if (war == null) {
                LoggerService.debug("user " + user.getId() + " appointment alli_battle " + request.warId + " is null");
                return;
            }
            AlliBattleAppointment app = AlliBattleLiveService.instance.find(user.getId(), war.getId());
            if (app != null) {
                return;
            }
            CrossAlliance atk = AlliBattleDataManager.instance.findCrossAlliance(war.getAttackAllianceId());
            CrossAlliance def = AlliBattleDataManager.instance.findCrossAlliance(war.getDefendAllianceId());
            if (atk == null || def == null) {
                return;
            }
            app = new AlliBattleAppointment();
            app.setUserId(user.getId());
            app.setWarId(war.getId());
            app.setStartTime(war.getDeclareTime());
            app.setAtk(atk.alliStr());
            app.setDef(def.alliStr());
            AlliBattleLiveService.instance.create(app);
            AlliBattleLiveManager.instance.addAppointmentWar(war);
        } else {
            AlliBattleAppointment app = AlliBattleLiveService.instance.find(user.getId(), request.warId);
            if (app != null) {
                AlliBattleLiveService.instance.delete(app);
            }
        }
    }

    @RPCMethodAnnotation(noReturn = true)
    public void barrageAlliBattle(RequestContext context, RPCBarrageAlliBattle.Request request) {
        UserInfo user = context.getUser();
        AlliBattleWatcherManager.checkBarrage(user.getId());
        routeMsg(user.getId(), request);
    }

    @RPCMethodAnnotation
    public RPCGetBestAlliBattle.Response getBestAlliBattle(RequestContext context, RPCGetBestAlliBattle.Request request) {
        RPCGetBestAlliBattle.Response resp = new RPCGetBestAlliBattle.Response();
        resp.lives = AlliBattleLiveManager.instance.queryBest();
        return resp;
    }

    @RPCMethodAnnotation(noReturn = true)
    public void watcherEnterAlliBattle(RequestContext context, RPCWatcherEnterAlliBattle.Request request) {
        routeMsg(context.getUser().getId(), request);
    }

    @RPCMethodAnnotation(noReturn = true)
    public void watcherSyncAlliBattle(RequestContext context, RPCWatcherSyncAlliBattle.Request request) {
        routeMsg(context.getUser().getId(), request);
    }
    
    @RPCMethodAnnotation
    public RPCForbidWarChatOp.Response forbidWarChatOp(RequestContext context, RPCForbidWarChatOp.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d has no alliance", user.getId());
        Assertion.notNull(request.opType, RPCErrorType.ErrorDataError, "user %d param error", user.getId());
        Assertion.notNull(request.warId, RPCErrorType.ErrorDataError, "user %d param error", user.getId());
        Assertion.notNull(request.warType, RPCErrorType.ErrorDataError, "user %d param error", user.getId());

        ForbidWarChat forbid = ForbidWarChatService.instance.findForbid(user.getAllianceId(), request.warId, request.warType);
        if (request.opType == 1 || request.opType == 2) {
            Assertion.isTrue(AllianceService.instance.isAllianceLeader(user.getId()), RPCErrorType.ErrorDataError, "user %d not alli leader", user.getId());
            if (forbid == null) {
                forbid = new ForbidWarChat();
                forbid.setAllianceId(user.getAllianceId());
                forbid.setWarId(request.warId);
                forbid.setWarType(request.warType);
                forbid.setWarStatus(0);
                ForbidWarChatService.instance.createForbid(forbid);
            }
            if (request.opType == 1) {
                forbid.setWarStatus(1);
            }
            if (request.opType == 2) {
                forbid.setWarStatus(0);
            }
            ForbidWarChatService.instance.updateForbid(forbid);
        }

        RPCForbidWarChatOp.Response resp = new RPCForbidWarChatOp.Response();
        resp.status = 0;
        if (forbid != null && forbid.getWarStatus() > 0) {
            resp.status = 1;
        }
        return resp;
    }

}
