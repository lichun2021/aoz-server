package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.CrossOptimizeManager;
import com.camelgames.doomsdayserver.GameEnums.AllianceLogCategory;
import com.camelgames.doomsdayserver.GameEnums.AllianceOfficer;
import com.camelgames.doomsdayserver.GameEnums.AllianceRelationType;
import com.camelgames.doomsdayserver.GameEnums.AllianceRequestOperationType;
import com.camelgames.doomsdayserver.GameEnums.AllianceTaskType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.StoreType;
import com.camelgames.doomsdayserver.GameEnums.UserPromoteActiveTaskType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.DailyTaskType;
import com.camelgames.doomsdayserver.bean.AllianceBuildingInfo;
import com.camelgames.doomsdayserver.bean.AllianceCarnivalBuilding;
import com.camelgames.doomsdayserver.bean.AllianceFlagRank;
import com.camelgames.doomsdayserver.bean.AllianceGroup;
import com.camelgames.doomsdayserver.bean.AllianceHelpRequest;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceLogItem;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.AllianceMemberRequest;
import com.camelgames.doomsdayserver.bean.AllianceMission;
import com.camelgames.doomsdayserver.bean.AllianceMissionUser;
import com.camelgames.doomsdayserver.bean.AllianceRelation;
import com.camelgames.doomsdayserver.bean.AllianceRelationRequest;
import com.camelgames.doomsdayserver.bean.AllianceReparation;
import com.camelgames.doomsdayserver.bean.AllianceStageTask;
import com.camelgames.doomsdayserver.bean.AllianceTaxLog;
import com.camelgames.doomsdayserver.bean.AllianceTech;
import com.camelgames.doomsdayserver.bean.ResourceNodeInfo;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserDailyTaskLog;
import com.camelgames.doomsdayserver.bean.UserDonateInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.UserPrayerDonateLog;
import com.camelgames.doomsdayserver.bean.WorshipUser;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomInfo;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomPackageLog;
import com.camelgames.doomsdayserver.bean.mail.AllianceInviteMail;
import com.camelgames.doomsdayserver.bean.vicecitywar.ViceCityPackageLog;
import com.camelgames.doomsdayserver.configs.AllianceMissionConf;
import com.camelgames.doomsdayserver.configs.AllianceMissionRatioConf;
import com.camelgames.doomsdayserver.configs.AlliancePopularityEffectConf;
import com.camelgames.doomsdayserver.configs.AllianceStageTaskConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.FarmPointConf.FarmPointLevelConf;
import com.camelgames.doomsdayserver.configs.FarmPointConfManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.MapBuildingConf;
import com.camelgames.doomsdayserver.configs.MapBuildingConfManager;
import com.camelgames.doomsdayserver.configs.MapFixNodeConf;
import com.camelgames.doomsdayserver.configs.MapFixNodeConf.MapFixNodeConfPos;
import com.camelgames.doomsdayserver.configs.WorshipConfManager;
import com.camelgames.doomsdayserver.cross.AlliBattleChallengerManager;
import com.camelgames.doomsdayserver.cross.AlliBattleDBToolManager;
import com.camelgames.doomsdayserver.cross.AlliBattleDataManager;
import com.camelgames.doomsdayserver.cross.bean.CrossAllianceExt;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarService;
import com.camelgames.doomsdayserver.crossmine.CrossMineLocalService;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarService;
import com.camelgames.doomsdayserver.grouppurchasing.GroupPurchasingService;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAddAllianceMessageLog;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceAppointmentOfficer;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceInvite;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceInviteList;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceLiftOfficer;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceQuickJoin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceRelationshipOperation;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceRequestOperation;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceSkillActivate;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceSkillDonate;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBuyAllianceStoreItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCChangeAllianceMemberRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCheckAllianceName;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCreateAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDismissAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDonate;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetAllianceBuilding;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetAllianceBuildings;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetAllianceCarnivalDefendTroops;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetAllianceCityInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetAllianceDefendTroops;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetAllianceDepotInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetAllianceHelpRequestList;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetAllianceHieronStatus;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetAllianceInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetAllianceLogs;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetAllianceMemberList;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetAlliancePopularityList;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetAllianceRequestList;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetAllianceSkillData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetAllianceStoreItems;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetAllianceSuperResource;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetAllianceTaxLog;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetAllianceTechData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetAllianceTerritory;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetAtUsers;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetBuildAllianceFlagInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetRelationship;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetReparationNodeList;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetSmallMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetSuperMineStatus;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGiveAllianceDepotResource;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCHelpAllianceHelpRequest;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCKickAllianceMember;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryAlliMission;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryAlliTask;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryAllianceStageTask;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryMapProtableGate;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQuitAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCResetDonateCD;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRewardAlliMission;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRewardAllianceStageTask;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSearchAllianceList;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendAllianceHelpRequest;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSetAllianceFlag;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSetAllianceFlagEffect;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSetAllianceFlagIconBox;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSetAllianceLanguage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSetAllianceRecommendSkill;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSetAllianceRecommendTech;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSetRelationship;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCTransferChief;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpdateAllianceInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWorshipAllianceFlag;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliMission;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBuilding;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceFlagRank;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceLog;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceRelationRequest;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewBuffBuildingEffect;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewBuffBuildingNodeSimple;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewHelpRequest;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewReparationNode;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewResourceNodeSimple;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewStageTask;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTaxLog;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTroop;
import com.camelgames.doomsdayserver.raid.AllianceRaidService;
import com.camelgames.doomsdayserver.raid.manager.AllianceRaidUserManager;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.AllianceHelpEvent;
import com.camelgames.doomsdayserver.schedule.RefreshCrossMineAllianceEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AllianceGroupService;
import com.camelgames.doomsdayserver.service.AllianceStageTaskService;
import com.camelgames.doomsdayserver.service.AllianceTaxLogService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.FarmService;
import com.camelgames.doomsdayserver.service.FunctionForbiddenManager;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.MessageAuditService;
import com.camelgames.doomsdayserver.service.PopularityManager;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.SSOService;
import com.camelgames.doomsdayserver.service.TreasureService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.UserDailyTaskService;
import com.camelgames.doomsdayserver.service.UserDonateLogService;
import com.camelgames.doomsdayserver.service.UserPrayerDonateLogService;
import com.camelgames.doomsdayserver.service.UserProtectService;
import com.camelgames.doomsdayserver.service.UserRealmExciteService;
import com.camelgames.doomsdayserver.service.ValveManager;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.WorshipService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.AllianceRechargeActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.AllianceTreasureActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.UserPromoteTaskActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceBossService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.doomsdayserver.service.alliance.AllianceHelpService;
import com.camelgames.doomsdayserver.service.alliance.AllianceLogger;
import com.camelgames.doomsdayserver.service.alliance.AllianceMissionService;
import com.camelgames.doomsdayserver.service.alliance.AllianceRelationRequestService;
import com.camelgames.doomsdayserver.service.alliance.AllianceRelationService;
import com.camelgames.doomsdayserver.service.alliance.AllianceRequestService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.alliance.AllianceSkillService;
import com.camelgames.doomsdayserver.service.alliance.AllianceTechService;
import com.camelgames.doomsdayserver.service.citywar.ViceCityWarService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomWarService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalService;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.AllianceBattleManager;
import com.camelgames.doomsdayserver.world.AllianceMapNode;
import com.camelgames.doomsdayserver.world.BadWordManager;
import com.camelgames.doomsdayserver.world.BuffBuildingNode;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.doomsdayserver.world.ResourceNode;
import com.camelgames.doomsdayserver.world.TerritoryManager;
import com.camelgames.doomsdayserver.world.TreasureNode;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceLockManager;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldMapManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewServerInfo;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.MathUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.stream.Collectors;

@RPCAnnotation
public class AllianceHandler {
    @RPCMethodAnnotation(auth = true)
    public RPCGetAllianceTerritory.Response getAllianceTerritory(RequestContext context, RPCGetAllianceTerritory.Request request) {
        long allianceId = request.allianceId;
        RPCGetAllianceTerritory.Response respMsg = new RPCGetAllianceTerritory.Response();
        long[] nodeIds = TerritoryManager.instance.getAllianceTerritories(allianceId, true);
        for (long nodeId : nodeIds) {
            respMsg.nodes.add(MapNode.idToX(nodeId));
            respMsg.nodes.add(MapNode.idToY(nodeId));
        }
        return respMsg;
    }

    @RPCMethodAnnotation(auth = true)
    public void createAlliance(RequestContext context, RPCCreateAlliance.Request request) {
        UserInfo user = context.getUser();
        FunctionForbiddenManager.instance.check(user.getId(), FunctionForbiddenManager.CREATE_ALLIANCE);
        Assertion.isFalse(LegendWarService.instance.isUserJoinWar(user.getId()), RPCErrorType.ErrorLegendWarLimit, "user %d is join legend war", user.getId());
        Assertion.isFalse(SurvivalWarService.instance.isUserJoinWar(user.getId()), RPCErrorType.ErrorLegendWarLimit, "user %d is join survial war", user.getId());
        String fullName = GameUtility.removeChar(request.name);
        String shortName = GameUtility.removeChar(request.shortName);
        AllianceService.instance.checkAllianceFullName(user.getId(), fullName);
        AllianceService.instance.checkAllianceShortName(user.getId(), shortName);
        BadWordManager.instance.checkInvalidName(user.getId(), request.announcement);
        if (MessageAuditService.instance.needManualAudit() && MessageAuditService.instance.needAudit(user.getRegisterChannel(), user.getLoginChannel(), request.announcement)) {
            boolean pass = MessageAuditService.instance.checkContent(user.getId(), "allianceAnnouncement", request.announcement);
            Assertion.isTrue(pass, RPCErrorType.ErrorSignatureInvalid, "zlb blocked alliance announcement "+request.announcement);
        }
        AllianceService.instance.createAlliance(user, fullName, shortName, request.announcement, request.allianceFlag);
    }

    @RPCMethodAnnotation
    public RPCSearchAllianceList.Response searchAllianceList(RequestContext context, RPCSearchAllianceList.Request request) {
        UserInfo user = context.getUser();

        List<ViewAlliance> list = Lists.newArrayList();
        List<Long> ids = WorldAllianceManager.getInstance().searchAllianceByKeyword(request.keyword, user.getId(), request.openPanel);
        for (long id : ids) {
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(id);
            ViewAlliance allianceView = ViewService.instance.createAllianceSimpleView(alliance);
            allianceView.requestStatus = AllianceRequestService.instance.getAllianceRequestStatus(user.getId(), alliance.getId());
            list.add(allianceView);
        }

        RPCSearchAllianceList.Response response = new RPCSearchAllianceList.Response();
        response.alliances = list;
        return response;
    }

    @RPCMethodAnnotation
    public RPCCheckAllianceName.Response checkAllianceName(RequestContext context, RPCCheckAllianceName.Request request) {
        UserInfo user = context.getUser();
        RPCCheckAllianceName.Response response = new RPCCheckAllianceName.Response();

        if (request.name != null) {
            BadWordManager.instance.checkInvalidName(user.getId(), request.name);
            response.nameOk = AllianceService.instance.checkAllianceNameExists(request.name) && AllianceService.instance.checkAllianceNameValid(request.name);
        }

        if (request.shortName != null) {
            BadWordManager.instance.checkInvalidName(user.getId(), request.shortName);
            response.shortNameOk = AllianceService.instance.checkAllianceShortNameExists(request.shortName) & AllianceService.instance.checkAllianceShortNameValid(request.shortName);
        }
        return response;
    }
    
    @RPCMethodAnnotation
    public RPCUpdateAllianceInfo.Response updateAllianceInfo(RequestContext context, RPCUpdateAllianceInfo.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d must join an alliance", user.getId());
        AllianceMember member = AllianceService.instance.getAllianceMember(user.getAllianceId(), user.getId());
        AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(user);
        RPCUpdateAllianceInfo.Response response = new RPCUpdateAllianceInfo.Response();
        
        if (request.language != null) {
            Assertion.isTrue(member.getRank() == ConstantConfig.alliance_member_rank5, RPCErrorType.ErrorDataError, "user %d rank not enough in alliance %d", user.getId(), allianceInfo.getId());
            allianceInfo.setLanguage(IdEnum.get(GameLanguage.class, request.language));
        }
        if (request.announcement != null) {
            FunctionForbiddenManager.instance.check(user.getId(), FunctionForbiddenManager.ALLIANCE_ANNOUNCEMENT);
            Assertion.isTrue(member.getRank() >= ConstantConfig.alliance_member_rank4, RPCErrorType.ErrorDataError, "user %d rank not enough in alliance %d", user.getId(), allianceInfo.getId());
            Assertion.isTrue(request.announcement.length() <= 1000, RPCErrorType.ErrorDataError, "user %d announce too long", user.getId());
            Assertion.isTrue(Time.nowInt() >= allianceInfo.getAnnouncementNextTime(), RPCErrorType.ErrorDataError, "user %d announce time error", user.getId());
            String announcement = BadWordManager.instance.removeInvalidWords(user.getId(), request.announcement);
            allianceInfo.setAnnouncement(announcement);
        }

        boolean needCostMojo = false;
        boolean needUpdateCrossMine = false;
        if (request.name != null && !request.name.equals(allianceInfo.getName())) {
            FunctionForbiddenManager.instance.check(user.getId(), FunctionForbiddenManager.ALLIANCE_NAME);
            String fullName = GameUtility.removeChar(request.name);
            BadWordManager.instance.checkInvalidName(user.getId(), fullName);

            Assertion.isTrue(member.getRank() == ConstantConfig.alliance_member_rank5, RPCErrorType.ErrorDataError, "user %d rank not enough in alliance %d", user.getId(), allianceInfo.getId());
            AllianceService.instance.checkAllianceFullName(user.getId(), fullName);
            needCostMojo = true;
            allianceInfo.setName(fullName);
            needUpdateCrossMine = true;
            CrossKingdomWarService.instance.checkAllianceOpLimitInWarTime(user.getAllianceId());
            SpaceWarService.instance.checkAllianceOpLimitInWarTime(user.getAllianceId());
            SuperCarnivalService.instance.checkAllianceOpLimitInWarTime(user.getAllianceId());
        }
        if (request.shortName != null && !request.shortName.equals(allianceInfo.getShortName())) {
            FunctionForbiddenManager.instance.check(user.getId(), FunctionForbiddenManager.ALLIANCE_SHORT_NAME);
            String shortName = GameUtility.removeChar(request.shortName);
            BadWordManager.instance.checkInvalidName(user.getId(), shortName);
            Assertion.isTrue(member.getRank() == ConstantConfig.alliance_member_rank5, RPCErrorType.ErrorDataError, "user %d rank not enough in alliance %d", user.getId(), allianceInfo.getId());

            AllianceService.instance.checkAllianceShortName(user.getId(), shortName);
            allianceInfo.setShortName(shortName);

            needCostMojo = true;
            needUpdateCrossMine = true;
            CrossKingdomWarService.instance.checkAllianceOpLimitInWarTime(user.getAllianceId());
            SpaceWarService.instance.checkAllianceOpLimitInWarTime(user.getAllianceId());
        }
        if (needUpdateCrossMine && CrossMineLocalService.instance.needUpdateAlliance(allianceInfo.getId())) {
            ScheduleEventManager.instance.submit(new RefreshCrossMineAllianceEvent(allianceInfo.getId()));
        }
        if (request.needVerify != null) {
            Assertion.isTrue(member.getRank() >= ConstantConfig.alliance_member_rank4, RPCErrorType.ErrorDataError, "user %d rank not enough in alliance %d", user.getId(), allianceInfo.getId());
            allianceInfo.setNeedVerify(request.needVerify);
        }
        if (request.minPower != null) {
            Assertion.isTrue(member.getRank() >= ConstantConfig.alliance_member_rank4, RPCErrorType.ErrorDataError, "user %d rank not enough in alliance %d", user.getId(), allianceInfo.getId());
            allianceInfo.setMinPower(request.minPower);
        }
        if (request.minUserLevel != null) {
            Assertion.isTrue(member.getRank() >= ConstantConfig.alliance_member_rank4, RPCErrorType.ErrorDataError, "user %d rank not enough in alliance %d", user.getId(), allianceInfo.getId());
            allianceInfo.setMinUserLevel(request.minUserLevel);
        }
        if (request.minCityLevel != null) {
            Assertion.isTrue(member.getRank() >= ConstantConfig.alliance_member_rank4, RPCErrorType.ErrorDataError, "user %d rank not enough in alliance %d", user.getId(), allianceInfo.getId());
            allianceInfo.setMinCityLevel(request.minCityLevel);
        }
        if (MessageAuditService.instance.needManualAudit() && MessageAuditService.instance.needAudit(user.getRegisterChannel(), user.getLoginChannel(), request.announcement)) {
            if (!MessageAuditService.instance.checkContent(user.getId(), "allianceAnnouncement", request.announcement)) {
                MessageAuditService.instance.addAllianceInfoAudit(user, request, true); // blocked
                response.status = false;
                return response;
            }      
            else {
                MessageAuditService.instance.addAllianceInfoAudit(user, request, false);// pass
            }         
        }
        AllianceService.instance.update(allianceInfo);
        if (needCostMojo) {
            RewardService.getInstance().pay(user, GlobalType.mojo.id(), GlobalConf.instance.getChangeAllianceNameCost());
            Mails.sendAllianceChangeName(user.getAllianceId());
        }
        KingdomWarService.instance.tryBroadcastWarStatus(allianceInfo.getId());
        response.status = true;
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGetAllianceInfo.Response getAllianceInfo(RequestContext context, RPCGetAllianceInfo.Request request) {
        int allianceServerId = GameStorageManager.getInstance().getAllianceServerId(request.allianceId);
        if (allianceServerId != ConstantConfig.server_id) {
            RPCGetAllianceInfo.Response response = GSService.instance.tryForwardRequest(allianceServerId, request, RPCGetAllianceInfo.Response.class);
            return response;
        } else {
            RPCGetAllianceInfo.Response response = null;
            long allianceId = request.allianceId;
            Assertion.isTrue(allianceId != AllianceInfo.NO_ALLIANCE, RPCErrorType.ErrorDataError, "");
            WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
            if (worldAlliance == null || !worldAlliance.isLocalAlliance()) {
                ViewServerInfo serverInfo = SSOService.instance.findAllianceServer(allianceId);
                Assertion.isTrue(serverInfo.serverId != ConstantConfig.server_id, RPCErrorType.ErrorDataError, "alliance %d not exists", allianceId);
                response = GSService.instance.tryForwardRequest(serverInfo.serverId, request, RPCGetAllianceInfo.Response.class);
            } else {
                response = new RPCGetAllianceInfo.Response();
                ViewAlliance allianceView = ViewService.instance.createAllianceSimpleView(worldAlliance);
                CrossAllianceExt ext = AlliBattleDBToolManager.instance.findAllianceExt(worldAlliance.getId());
                if (ext != null) {
                    allianceView.globalChallengerRank = AlliBattleChallengerManager.instance.getAlliChallenger(worldAlliance.getId(), ext.getScore());
                }
                if (context.getUser() != null) {
                    allianceView.requestStatus = AllianceRequestService.instance.getAllianceRequestStatus(context.getUser().getId(), allianceId);
                    UserInfo user = context.getUser();
                    if (user.getAllianceId() == worldAlliance.getId()) {
                        AllianceMember member = AllianceService.instance.getAllianceMember(user.getAllianceId(), user.getId());
                        if (member != null) {
                            response.newAgenda = member.getLastViewAgendaTime() < worldAlliance.getLastAgendaTime();
                            response.joinAllianceTimeInt = member.getJoinTime();
                        }
                        
                        response.onlineUser = 0;
                        Set<Long> memberIds = AllianceService.instance.getAllianceMemberIdList(worldAlliance.getId());
                        for (long memberId : memberIds) {
                            WorldUser wu = WorldUserManager.getInstance().getUserRead(memberId);
                            if (wu != null) {
                                int onlineTime = Math.max(0, (int) (Time.nowLong() / 1000 - wu.getLastSyncTime()));
                                if (onlineTime < 60) {
                                    response.onlineUser += 1;
                                }
                            }
                        }
                    }

                    CommonResponse.getUpdate(user.getId()).allianceRechargeOpen = AllianceRechargeActivityManager.instance.activityOpenState(user.getAllianceId());
                }
                response.alliance = allianceView;
                
                
            }

            if (context.getUser() != null && response != null && response.alliance != null && StringUtils.isEmpty(response.alliance.announcement)) {
                String newAnno = BadWordManager.instance.removeInvalidWords(context.getUser().getId(), response.alliance.announcement);
                response.alliance.announcement = newAnno;

            }

            if(context.getUser() != null && response != null) {
                AllianceBuildingInfo building = AllianceBuildingService.instance.getAllianceBuilding(context.getUser().getAllianceId(), GlobalType.mapAllianceHieron);

                if (building == null || building.isDemolished()) {
                    response.alliHieronStatus = 0;
                } else {
                    response.alliHieronStatus = 1;
                }
            }


            return response;
        }
    }
    
    @RPCMethodAnnotation
    public void allianceQuickJoin(RequestContext context, RPCAllianceQuickJoin.Request request) {
        UserInfo user = context.getUser();
        List<Long> allianceIds = WorldAllianceManager.getInstance().getRecentCacheList(user.getId(), "");
        if (allianceIds == null) {
            allianceIds = WorldAllianceManager.getInstance().searchAllianceByKeyword("", user.getId(), true);
            LoggerService.debug("allianceQuickJoin user="+user.getId()+" allianceIds="+allianceIds.toString());
        }
        List<Long> candidates = new ArrayList<>();
        int quickJoinSize = 3;
        for (int i = 0; i < quickJoinSize && i < allianceIds.size(); i++) {
            long allianceId = allianceIds.get(i);
            WorldAlliance targetAlliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
            if (targetAlliance == null || targetAlliance.isNeedVerify()) {
                LoggerService.debug("allianceQuickJoin user="+user.getId()+" skip alliance="+allianceId);
                continue;
            }
            candidates.add(allianceId);
            LoggerService.debug("allianceQuickJoin user="+user.getId()+" add alliance="+allianceId);
        }
        
        Assertion.isTrue(!candidates.isEmpty(), RPCErrorType.ErrorQuickJoinAllianceNotExists, "quick join candidates is empty.");
        
        int idx = MathUtils.randomInt(candidates.size());
        long allianceId = candidates.get(idx);
        WorldAlliance targetAlliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
        Assertion.notNull(targetAlliance, RPCErrorType.ErrorQuickJoinAllianceNotExists, "alliance %d not exists", allianceId);
        Assertion.isTrue(!targetAlliance.isNeedVerify(), RPCErrorType.ErrorQuickJoinAllianceNotExists, "alliance %d need verify", allianceId);

        WorldUser wu = WorldUserManager.getInstance().getUserRead(user.getId());
        Assertion.isTrue(wu.getPower() >= targetAlliance.getMinPower(), RPCErrorType.ErrorAllianceApplyLimit, "alliance %d min power %d, user %d power %d", targetAlliance.getId(),
            targetAlliance.getMinPower(), user.getId(), wu.getPower());

        int cityLevel = CityService.instance.getCityLevel(user.getId());
        Assertion.isTrue(cityLevel + 1 >= targetAlliance.getMinCityLevel(), RPCErrorType.ErrorAllianceApplyLimit, "alliance %d min city level %d , user %d city level %d", targetAlliance
            .getId(), targetAlliance.getMinCityLevel(), user.getId(), cityLevel);
        
        if (WorldAllianceManager.getInstance().hasAlliance(allianceId) && WorldUserManager.getInstance().isLocalUser(user.getId())) {
            WorldAllianceLockManager.getInstance().lockAlliance(allianceId);
            AllianceService.instance.joinAlliance(user.getId(), allianceId, null);
        }
    }
    
    @RPCMethodAnnotation
    public void doAllianceRequestOperation(RequestContext context, RPCAllianceRequestOperation.Request request) {
        UserInfo user = context.getUser();
        Assertion.isFalse(LegendWarService.instance.isUserJoinWar(user.getId()), RPCErrorType.ErrorLegendWarLimit, "user %d is join legend war", user.getId());
        Assertion.isFalse(SurvivalWarService.instance.isUserJoinWar(user.getId()), RPCErrorType.ErrorLegendWarLimit, "user %d is join survial war", user.getId());
       
        if (request.inviteMailId == null) {
            if (request.type == AllianceRequestOperationType.join || request.type == AllianceRequestOperationType.apply) {
                // 判断是否满足对方联盟的招募限制,先判断战力，再判断城堡
                AllianceInfo targetAlliance = AllianceService.instance.getAllianceInfo(request.allianceId);
                Assertion.notNull(targetAlliance, RPCErrorType.ErrorDataError, "alliance %d not exists", request.allianceId);

                WorldUser wu = WorldUserManager.getInstance().getUserRead(user.getId());
                Assertion.isTrue(wu.getPower() >= targetAlliance.getMinPower(), RPCErrorType.ErrorAllianceApplyLimit, "alliance %d min power %d, user %d power %d", targetAlliance.getId(),
                        targetAlliance.getMinPower(), user.getId(), wu.getPower());

                int cityLevel = CityService.instance.getCityLevel(user.getId());
                Assertion.isTrue(cityLevel + 1 >= targetAlliance.getMinCityLevel(), RPCErrorType.ErrorAllianceApplyLimit, "alliance %d min city level %d , user %d city level %d", targetAlliance
                        .getId(), targetAlliance.getMinCityLevel(), user.getId(), cityLevel);
                
                if(request.type == AllianceRequestOperationType.join) {
            		Assertion.isFalse(targetAlliance.isNeedVerify(), RPCErrorType.ErrorDataError, "user %d not invited cant join",
                            user.getId());
            	}
            }
        }else {
            AllianceInviteMail mail = MailService.instance.findById(AllianceInviteMail.class, user.getId(), request.inviteMailId);
            Assertion.notNull(mail, RPCErrorType.ErrorMailDoesNotExists, "user %d invite mail %d is null", user.getId(), request.inviteMailId);
            Assertion.isTrue(mail.getAllianceId() == request.allianceId, RPCErrorType.ErrorDataError, "user %d was invited to allianceId %d , error allianceId %d.", user.getId(), mail.getAllianceId(), request.allianceId);
            Assertion.isTrue(mail.getSendTime() + GlobalConf.instance.getAllianceInviteMailExpireCD() >= Time.nowInt(), RPCErrorType.ErrorAllianceInviteMailExpired, "user %d invite mail %d is expire",
                    user.getId(), request.inviteMailId);
        }
        switch (request.type) {
        case join:
            if (WorldAllianceManager.getInstance().hasAlliance(request.allianceId) && WorldUserManager.getInstance().isLocalUser(user.getId())) {
                WorldAllianceLockManager.getInstance().lockAlliance(request.allianceId);
                AllianceService.instance.joinAlliance(user.getId(), request.allianceId, null);
            }
            break;
        case apply:
            if (WorldAllianceManager.getInstance().hasAlliance(request.allianceId) && WorldUserManager.getInstance().isLocalUser(user.getId())) {
                WorldAllianceLockManager.getInstance().lockAlliance(request.allianceId);
                AllianceRequestService.instance.apply(user.getId(), request.allianceId);
            }
            break;
        case rejectAll:
            if (AllianceService.instance.isAllianceManager(user.getId())) {
                AllianceRequestService.instance.rejectAll(user.getAllianceId());
            } else {
                throw RPCExceptions.unknow();
            }
            break;
        case rejectApply:
            if (AllianceService.instance.isAllianceManager(user.getId())) {
                AllianceMemberRequest memberRequest = AllianceRequestService.instance.getAllianceMemberRequest(user.getAllianceId(), request.userId);
                AllianceRequestService.instance.rejectApply(memberRequest);
            } else {
                throw RPCExceptions.unknow();
            }
            break;
        case allowApply:
            if (AllianceService.instance.isAllianceManager(user.getId())) {
                if (WorldAllianceManager.getInstance().hasAlliance(user.getAllianceId()) && WorldUserManager.getInstance().isLocalUser(request.userId)) {
                    WorldAllianceLockManager.getInstance().lockAlliance(request.allianceId);
                    AllianceRequestService.instance.allowApply(user.getAllianceId(), request.userId, user.getName());
                }
            } else {
                throw RPCExceptions.unknow();
            }
            break;
        }
    }

    @RPCMethodAnnotation
    public RPCGetAllianceRequestList.Response getAllianceRequestList(RequestContext context, RPCGetAllianceRequestList.Request request) {
        if (!AllianceService.instance.isAllianceManager(context.getUser().getId())) {
            throw RPCExceptions.unknow();
        }
        List<AllianceMemberRequest> requests = AllianceRequestService.instance.getAllianceMemberRequestList(context.getUser().getAllianceId());
        RPCGetAllianceRequestList.Response response = new RPCGetAllianceRequestList.Response();
        response.requests = new ArrayList<ViewUserSimple>();
        for (AllianceMemberRequest requestItem : requests) {
            if (!WorldUserManager.getInstance().isLocalUser(requestItem.getUserId())) {
                continue;
            }
            WorldUser requestUser = WorldUserManager.getInstance().getUserRead(requestItem.getUserId());
            if (requestUser == null)
                continue;
            if (requestUser.hasAlliance()) {
                AllianceRequestService.instance.delete(requestItem);
                continue;
            }
            ViewUserSimple vus = ViewService.instance.createSimpleUserInfoView(requestItem.getUserId());
            if (vus != null)
                response.requests.add(vus);
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCGetAllianceMemberList.Response getAllianceMemberList(RequestContext context, RPCGetAllianceMemberList.Request request) {
        Assertion.isTrue(request.allianceId != AllianceInfo.NO_ALLIANCE, RPCErrorType.ErrorDataError, "");

        WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(request.allianceId);
        if (alliance == null || !alliance.isLocalAlliance()) {
            ViewServerInfo serverInfo = SSOService.instance.findAllianceServer(request.allianceId);
            Assertion.isTrue(serverInfo.serverId != ConstantConfig.server_id, RPCErrorType.ErrorDataError, "alliance %d not exists", request.allianceId);
            return GSService.instance.tryForwardRequest(serverInfo.serverId, request, RPCGetAllianceMemberList.Response.class);
        } else {
            List<Integer> ranks = Lists.newArrayList();
            Map<Integer, Integer> map = AllianceService.instance.getAllianceMemberMaxCountMap(request.allianceId);
            ranks.add(map.get(ConstantConfig.alliance_member_rank4));
            ranks.add(map.get(ConstantConfig.alliance_member_rank3));
            ranks.add(map.get(ConstantConfig.alliance_member_rank2));

            RPCGetAllianceMemberList.Response response = new RPCGetAllianceMemberList.Response();
            response.members = AllianceService.instance.getAllianeMemberViewList(context.getUser(),request.allianceId);
            response.ranks = ranks;
            
            int cityLevel = -1;
            AllianceBuildingInfo mainCity = AllianceBuildingService.instance.getAllianceBuilding(alliance.getId(), GlobalType.mapAllianceCity);
            cityLevel = mainCity == null ? 0:mainCity.getLevel();
            response.allianceTechExpandLevel = cityLevel;// AllianceTechService.instance.getAllianceTechLevel(request.allianceId, GlobalType.allianceTechExpand.id());
            return response;
        }
    }

    @RPCMethodAnnotation
    public void changeAllianceMemberRank(RequestContext context, RPCChangeAllianceMemberRank.Request request) {
        UserInfo userInfo = context.getUser();
        Assertion.isTrue(userInfo.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not join an alliance", userInfo.getId());

        AllianceMember member = AllianceService.instance.getAllianceMember(userInfo.getAllianceId(), userInfo.getId());
        Assertion.isTrue(member.getRank() > request.rank, RPCErrorType.ErrorDataError, "user %d rank %d is less than %d", userInfo.getId(), member.getRank(), request.rank);

        AllianceMember targetMember = AllianceService.instance.getAllianceMember(userInfo.getAllianceId(), request.userId);

        Assertion.notNull(targetMember, RPCErrorType.ErrorDataError, "target user %d is not alliance %d member ", request.userId, userInfo.getAllianceId());
        Assertion.isTrue(targetMember.getRank() < member.getRank(), RPCErrorType.ErrorDataError, "target user %d  rank %d   is less than user %d rank %d", targetMember.getUserId(), targetMember
                .getRank(), member.getUserId(), member.getRank());
        Assertion.isTrue(targetMember.getRank() != request.rank, RPCErrorType.ErrorDataError, "target user %d rank %d is equals to rank %d", targetMember.getUserId(), targetMember.getRank(),
                request.rank);

        WorldAllianceManager.getInstance().getAllianceLogger(userInfo.getAllianceId()).addChangeRankEvent(userInfo.getId(), request.userId, request.rank, request.rank > targetMember.getRank());
        if (request.rank != ConstantConfig.alliance_member_rank1) {
            if (AllianceService.instance.isAllianceMemberFull(userInfo.getAllianceId(), request.rank)) {
                throw RPCExceptions.error(RPCErrorType.ErrorAllianceMaxNum);
            }
        }
        AllianceService.instance.setRank(request.userId, request.rank, "changeAllianceMemberRank");
    }

    @RPCMethodAnnotation
    public void transferChief(RequestContext context, RPCTransferChief.Request request) {
        UserInfo userInfo = context.getUser();
        Assertion.isTrue(AllianceService.instance.isAllianceChief(userInfo.getId()), RPCErrorType.ErrorDataError, "user %d is not chief", userInfo.getId());

        CrossKingdomWarService.instance.checkAllianceOpLimitInWarTime(userInfo.getAllianceId());
        SpaceWarService.instance.checkAllianceOpLimitInWarTime(userInfo.getAllianceId());
        SuperCarnivalService.instance.checkAllianceOpLimitInWarTime(userInfo.getAllianceId());
        
        UserInfo targetUserInfo = AccountService.instance.getUserInfo(request.userId);
        Assertion.isTrue(userInfo.getAllianceId() == targetUserInfo.getAllianceId(), RPCErrorType.ErrorDataError, "user %d and user %d not in the same alliance", userInfo.getId(), targetUserInfo
                .getId());

        AllianceService.instance.setRank(request.userId, ConstantConfig.alliance_member_rank5, "transferChief");
        AllianceService.instance.setRank(userInfo.getId(), ConstantConfig.alliance_member_rank1, "transferChief");
        WorldAllianceManager.getInstance().refreshAlliance(userInfo.getAllianceId());
        RankingManager.instance.refreshAllAllianceRanks(userInfo.getAllianceId());
        WorldAllianceManager.getInstance().getAllianceLogger(userInfo.getAllianceId()).addChangeChiefEvent(request.userId);

        KingdomService.instance.pushSetKingMsg(Lists.newArrayList(userInfo.getId(), targetUserInfo.getId()));
    }

    @RPCMethodAnnotation
    public void kickMember(RequestContext context, RPCKickAllianceMember.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getId());
        long allianceId = user.getAllianceId();

        CrossKingdomWarService.instance.checkAllianceOpLimitInWarTime(user.getAllianceId());
        SpaceWarService.instance.checkAllianceOpLimitInWarTime(user.getAllianceId());
        SuperCarnivalService.instance.checkAllianceOpLimitInWarTime(user.getAllianceId());

        UserInfo kickedWorldUser = AccountService.instance.getUserInfo(request.userId);
        Assertion.isFalse(WorldUserManager.getInstance().hasBattleTroop(user.getId(), kickedWorldUser.getId()), RPCErrorType.ErrorAllianceMemberInBattle, "user %d is in battle, can't kick him out",
                kickedWorldUser.getId());

        Assertion.isFalse(AlliBattleDataManager.instance.isJoinWar(kickedWorldUser.getId()), RPCErrorType.ErrorLegendWarLimit, "user %d is join alliance battle", kickedWorldUser.getId());
        Assertion.isFalse(AllianceRaidUserManager.instance.isJoinRaid(kickedWorldUser.getId()), RPCErrorType.ErrorLegendWarLimit, "user %d is join alliance arid", kickedWorldUser
                .getId());

        AllianceBattleManager.getInstance().withdrawUserRelatedAllianceBattleTroop(kickedWorldUser.getId());
        
        Assertion.isFalse(LegendWarService.instance.isUserJoinWar(user.getId()), RPCErrorType.ErrorLegendWarLimit, "user %d is join legend war", user.getId());
        Assertion.isFalse(LegendWarService.instance.isUserJoinWar(kickedWorldUser.getId()), RPCErrorType.ErrorLegendWarLimit, "user %d is join legend war", kickedWorldUser.getId());
        Assertion.isFalse(SurvivalWarService.instance.isUserJoinWar(kickedWorldUser.getId()), RPCErrorType.ErrorLegendWarLimit, "user %d is join survial war", user.getId());

        Assertion.isFalse(ExpeditionWarService.instance.isUserJoinWar(user.getId()), RPCErrorType.ErrorLegendWarLimit, "user %d is join expedition war", user.getId());
        Assertion.isFalse(ExpeditionWarService.instance.isUserJoinWar(kickedWorldUser.getId()), RPCErrorType.ErrorLegendWarLimit, "user %d is join expedition war", kickedWorldUser.getId());
        
        Assertion.isFalse(SurvivalWarService.instance.isUserJoinWar(user.getId()), RPCErrorType.ErrorLegendWarLimit, "user %d is join survival war", user.getId());
        Assertion.isFalse(SurvivalWarService.instance.isUserJoinWar(kickedWorldUser.getId()), RPCErrorType.ErrorLegendWarLimit, "user %d is join survival war", kickedWorldUser.getId());

        AllianceMember member = AllianceService.instance.getAllianceMember(allianceId, user.getId());
        AllianceMember targetMember = AllianceService.instance.getAllianceMember(allianceId, request.userId);
        Assertion.notNull(member, RPCErrorType.ErrorDataError, "user %d is not an alliance member", user.getId());
        Assertion.notNull(targetMember, RPCErrorType.ErrorDataError, "target user %d is not an alliance member", request.userId);
        Assertion.isTrue(targetMember.getRank() < member.getRank(), RPCErrorType.ErrorDataError, "user %d rank is less than target user %d", user.getId(), request.userId);
        
        AllianceService.instance.leaveAlliance(targetMember);
        WorldAllianceManager.getInstance().getAllianceLogger(allianceId).addKickMemberEvent(member.getUserId(), targetMember.getUserId());

        WorldAllianceManager.getInstance().refreshAlliance(allianceId);
        RankingManager.instance.refreshAllAllianceRanks(allianceId);

        Mails.sendKickoutMail(kickedWorldUser.getId(), allianceId, user.getId(), member.getRank());

        // 清理联盟关系
        CommonResponse.getMessage(kickedWorldUser.getId()).getDelete().allianceRelations = AllianceRelationService.instance.getTargetAllianceList(allianceId);

        UserDonateLogService.instance.leaveAlliance(allianceId, kickedWorldUser.getId());
        AllianceGroupService.instance.leaveAlliance(allianceId, kickedWorldUser.getId());
        UserPrayerDonateLogService.instance.leaveAlliance(allianceId, kickedWorldUser.getId());
        AllianceTreasureActivityManager.instance.updateBoundStatusWhenQuitAlliance(kickedWorldUser.getId());
    }

    @RPCMethodAnnotation
    public void quitAlliance(RequestContext context, RPCQuitAlliance.Request request) {
        UserInfo user = context.getUser();

        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getId());

        long allianceId = user.getAllianceId();
        Assertion.isFalse(AllianceService.instance.isAllianceChief(user.getId()), RPCErrorType.ErrorDataError, "chief %d shouldn't leave alliance %d", user.getId(), allianceId);

        CrossKingdomWarService.instance.checkAllianceOpLimitInWarTime(user.getAllianceId());
        SpaceWarService.instance.checkAllianceOpLimitInWarTime(user.getAllianceId());
        SuperCarnivalService.instance.checkAllianceOpLimitInWarTime(user.getAllianceId());
        
        Assertion.isFalse(WorldUserManager.getInstance().hasBattleTroop(user.getId()), RPCErrorType.ErrorCanNotLevelAllianceInBattle, "user %d has battle troop, can't leave alliance", user.getId());

        AllianceBattleManager.getInstance().withdrawUserRelatedAllianceBattleTroop(user.getId());

        Assertion.isFalse(AlliBattleDataManager.instance.isJoinWar(user.getId()), RPCErrorType.ErrorAllianceBattleLeaveAlliance, "user %d is join alliance battle", user.getId());
        Assertion.isFalse(AllianceRaidUserManager.instance.isJoinRaid(user.getId()), RPCErrorType.ErrorAllianceBattleLeaveAlliance, "user %d is join alliance raid", user.getId());
        Assertion.isFalse(LegendWarService.instance.isUserJoinWar(user.getId()), RPCErrorType.ErrorLegendWarLimit, "user %d is join legend war", user.getId());
        Assertion.isFalse(ExpeditionWarService.instance.isUserJoinWar(user.getId()), RPCErrorType.ErrorLegendWarLimit, "user %d is join expedition war", user.getId());
        Assertion.isFalse(SurvivalWarService.instance.isUserJoinWar(user.getId()), RPCErrorType.ErrorLegendWarLimit, "user %d is join expedition war", user.getId());
        AllianceMember member = AllianceService.instance.getAllianceMember(allianceId, user.getId());
        AllianceService.instance.leaveAlliance(member);
        WorldAllianceManager.getInstance().getAllianceLogger(allianceId).addMemberQuitEvent(user.getId());

        WorldAllianceManager.getInstance().refreshAlliance(allianceId);
        RankingManager.instance.refreshAllAllianceRanks(allianceId);

        // 清理联盟关系
        CommonResponse.getMessage(user.getId()).getDelete().allianceRelations = AllianceRelationService.instance.getTargetAllianceList(allianceId);


        UserDonateLogService.instance.leaveAlliance(allianceId, user.getId());
        UserPrayerDonateLogService.instance.leaveAlliance(allianceId, user.getId());
        AllianceGroupService.instance.leaveAlliance(allianceId, user.getId());
        AllianceTreasureActivityManager.instance.updateBoundStatusWhenQuitAlliance(user.getId());
        AllianceBountyActivityManager.instance.updateMissionStatusWhenQuitAlliance(user.getId(), allianceId);
    }

    @RPCMethodAnnotation
    public void dismissAlliance(RequestContext context, RPCDismissAlliance.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getId());
        Assertion.isTrue(
                !AllianceTreasureActivityManager.instance.isDuringActivity(),
                RPCErrorType.ErrorDismissAllianceDuringActivity,
                "cannot dismiss alliance during the alliance treasure activity"); // 联盟寻宝活动期间，不能解散联盟
        Assertion.isTrue(
                !AllianceBountyActivityManager.instance.isDuringActivity(),
                RPCErrorType.ErrorDismissAllianceDuringAllianceBounty,
                "cannot dismiss alliance during the alliance bounty activity"); // 联盟赏金活动期间，不能解散联盟

        Assertion.isTrue(ThreeKingdomService.instance.isCanDismiss(user.getAllianceId()), RPCErrorType.ErrorDismissAllianceDuringTkWar, "tk in progress ,can not dismiss alliance");
        Assertion.isTrue(!GroupPurchasingService.instance.isValid(), RPCErrorType.ErrorDismissAllianceDuringGroupPurchasing, "cannot dismiss alliance during the group purchasing activity");
        long allianceId = user.getAllianceId();
        Assertion.isFalse(AlliBattleDataManager.instance.isJoinWar(user.getId()), RPCErrorType.ErrorAllianceBattleLeaveAlliance, "user %d is join alliance battle", user.getId());
        Assertion.isFalse(AllianceRaidUserManager.instance.isJoinRaid(user.getId()), RPCErrorType.ErrorAllianceBattleLeaveAlliance, "user %d is join alliance raid", user.getId());

        AllianceRaidService.instance.checkDismissAlliance(allianceId);

        CrossKingdomWarService.instance.checkAllianceOpLimitInWarTime(user.getAllianceId());
        SpaceWarService.instance.checkAllianceOpLimitInWarTime(user.getAllianceId());
        SuperCarnivalService.instance.checkAllianceOpLimitInWarTime(user.getAllianceId());
        Assertion.isTrue(AllianceService.instance.isAllianceChief(user.getId()), RPCErrorType.ErrorDataError, "user %d is not chief, can't dismiss alliance", user.getId());
        Assertion.isFalse(AllianceBossService.instance.allianceBossCanView(user.getAllianceId()), RPCErrorType.ErrorAllianceBossFlagInBattle, "user:%d,allianceId:%d", user.getId(), user
                .getAllianceId());

        Assertion.isFalse(LegendWarService.instance.isUserJoinWar(user.getId()), RPCErrorType.ErrorLegendWarLimit, "user %d is join legend war", user.getId());
        Assertion.isFalse(ExpeditionWarService.instance.isUserJoinWar(user.getId()), RPCErrorType.ErrorLegendWarLimit, "user %d is join expedition war", user.getId());
        Assertion.isFalse(SurvivalWarService.instance.isUserJoinWar(user.getId()), RPCErrorType.ErrorLegendWarLimit, "user %d is join survial war", user.getId());
        // 清理联盟关系
        Set<Long> members = AllianceService.instance.getAllianceMemberIdList(allianceId);
        List<Long> targetAllianceList = AllianceRelationService.instance.getTargetAllianceList(allianceId);
        for (long uid : members) {
            CommonResponse.getMessage(uid).getDelete().allianceRelations = targetAllianceList;
        }

        // 解散联盟
        AllianceService.instance.dismissAlliance(user.getAllianceId());
        AllianceService.instance.addAllianceMemLog(user.getId(), allianceId, "dismiss_alli");
    }

    @RPCMethodAnnotation
    public RPCGetSmallMapData.Response getSmallMapData(RequestContext context, RPCGetSmallMapData.Request request) {
        UserInfo userInfo = context.getUser();
        RPCGetSmallMapData.Response response = new RPCGetSmallMapData.Response();
        //response.superMineData = MapNodeManager.getInstance().getSuperMineNodes();
        //response.buffBuildingData = MapNodeManager.getInstance().getBuffBuildingNodes();        
        if (userInfo.hasAlliance()) {
            if (userInfo.isJumpedCrossWar()) {
            List<AllianceMember> members = AllianceService.instance.getAllianceMembers(userInfo.getAllianceId());
            List<Integer> userData = new ArrayList<Integer>();
                AllianceMember allianceChief = AllianceService.instance.getAllianceChief(userInfo.getAllianceId());
                UserInfo chief = AccountService.instance.getUserInfo(allianceChief.getUserId());
                if (chief.isJumpedCrossWar()) {
                    userData.add(MapNode.idToX(chief.getJumpedCityNodeId()));
                    userData.add(MapNode.idToY(chief.getJumpedCityNodeId()));
                } else {
                    userData.add(-1);
                    userData.add(-1);
                }
                for (AllianceMember member : members) {
                    UserInfo user = AccountService.instance.getUserInfo(member.getUserId());
                    if (user.isJumpedCrossWar() && user.getId() != userInfo.getId() && chief.getId() != user.getId()) {
                        userData.add(MapNode.idToX(user.getJumpedCityNodeId()));
                        userData.add(MapNode.idToY(user.getJumpedCityNodeId()));
                    }
                }
                response.userData = userData;
            } else {
                List<AllianceMember> members = AllianceService.instance.getAllianceMembers(userInfo.getAllianceId());
                List<Integer> userData = new ArrayList<Integer>();

            AllianceMember allianceChief = AllianceService.instance.getAllianceChief(userInfo.getAllianceId());
                UserInfo chief = AccountService.instance.getUserInfo(allianceChief.getUserId());
                if (chief.isJumpedCrossWar()) {
                userData.add(-1);
                userData.add(-1);
            } else {
            userData.add(MapNode.idToX(chief.getCityNodeId()));
            userData.add(MapNode.idToY(chief.getCityNodeId()));
            }
            for (AllianceMember member : members) {
                    UserInfo user = AccountService.instance.getUserInfo(member.getUserId());
                    if (user.isJumpedCrossWar())
                        continue;
                if (user.getId() != userInfo.getId() && chief.getId() != user.getId()) {
                    userData.add(MapNode.idToX(user.getCityNodeId()));
                    userData.add(MapNode.idToY(user.getCityNodeId()));
                }
            }
                response.userData = userData;
            }
        }

        if (userInfo.hasAlliance() && !userInfo.isJumpedCrossWar()) {
            List<Integer> buildingData = new ArrayList<Integer>();
            List<AllianceBuildingInfo> buildings = AllianceBuildingService.instance.getAllianceBuildings(userInfo.getAllianceId());
            for (AllianceBuildingInfo building : buildings) {
                if (!building.isDemolished()) {
                    buildingData.add(building.getGid());
                    buildingData.add(building.getLevel());
                    buildingData.add(MapNode.idToX(building.getNodeId()));
                    buildingData.add(MapNode.idToY(building.getNodeId()));
                }
            }
            response.buildingData = buildingData;
            }

        // 固定点位信息
        List<Integer> npcData = new ArrayList<Integer>();
        Map<Integer, MapFixNodeConf> confs = ConfigManager.getInstance().getMapFixNodeConfigs();
        for (MapFixNodeConf conf : confs.values()) {
            int gid = conf.getGid();
            for (MapFixNodeConfPos pos : conf.getPosConfs()) {
                npcData.add(gid);
                npcData.add(0);
                npcData.add(pos.getX());
                npcData.add(pos.getY());
            }
        }
        response.npcData = npcData;
        response.serverId = ConstantConfig.server_id;

        return response;
    }

    @RPCMethodAnnotation
    public RPCGetAllianceHelpRequestList.Response getHelpRequestList(RequestContext context, RPCGetAllianceHelpRequestList.Request request) {
        UserInfo userInfo = context.getUser();

        boolean helped = AllianceHelpEvent.isHelp(userInfo.getId());

        List<ViewHelpRequest> selfRequestViews = new ArrayList<ViewHelpRequest>();
        List<ViewHelpRequest> otherRequestViews = Lists.newArrayList();
        WorldUser user = WorldUserManager.getInstance().getUserRead(userInfo.getId());
        List<AllianceHelpRequest> requestList = AllianceHelpService.instance.getAllianceHelpList(user);
        for (AllianceHelpRequest helpRequest : requestList) {
            if (!WorldUserManager.getInstance().isLocalUser(helpRequest.getUserId())) {
                continue;
            }
            if (helpRequest.getHelpedCount() == helpRequest.getTotalCount())
                continue;
            if (helpRequest.getUserId() == userInfo.getId()) {
                selfRequestViews.add(ViewService.instance.createHelpRequestView(helpRequest));
            } else {
                if (!helped) {
                    otherRequestViews.add(ViewService.instance.createHelpRequestView(helpRequest));
                }
            }
        }

        RPCGetAllianceHelpRequestList.Response response = new RPCGetAllianceHelpRequestList.Response();
        response.requests = Lists.newArrayList();
        response.requests.addAll(selfRequestViews);
        response.requests.addAll(otherRequestViews);
        return response;
    }

    @RPCMethodAnnotation
    public void sendHelpRequest(RequestContext context, RPCSendAllianceHelpRequest.Request request) {
        AllianceHelpService.instance.requestHelp(context.getUser(), request.buildingId);
    }

    @RPCMethodAnnotation
    public void helpRequest(RequestContext context, RPCHelpAllianceHelpRequest.Request request) {
        if (ValveManager.instance.isDonateAsync()) {
            AllianceHelpEvent.waitHelp(context.getUser());
        } else {
            UserInfo user = context.getUser();
            WorldAllianceLockManager.getInstance().lockAlliance(user.getAllianceId());
            AllianceHelpService.instance.helpAllRequest(user);
        }
    }

    @RPCMethodAnnotation
    public RPCGetAllianceLogs.Response getAllianceLogs(RequestContext context, RPCGetAllianceLogs.Request request) {
        UserInfo user = context.getUser();
        if (request.category == AllianceLogCategory.battle || request.category == AllianceLogCategory.event) {
            Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d doesn't join an alliance", user.getId());
        }

        AllianceLogger logger = WorldAllianceManager.getInstance().getAllianceLogger(user.getAllianceId());
        RPCGetAllianceLogs.Response response = new RPCGetAllianceLogs.Response();
        // // 查询Alliance创建信息
        // AllianceLogItem createLogItem =
        // AllianceService.instance.findById(AllianceLogItem.class,
        // logger.getCreateEvent());
        // if (createLogItem != null)
        // response.create = createLogItem.toView();

        response.logs = Lists.newArrayList();
        List<AllianceLogItem> logList = logger.getLogItems(request.category, request.startId == null ? 0 : request.startId);
        for (AllianceLogItem item : logList) {
            ViewAllianceLog log = item.toView();
            if (log != null)
                response.logs.add(log);
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCGetAllianceBuildings.Response getAllianceBuildings(RequestContext context, RPCGetAllianceBuildings.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d must join an alliance", user.getId());

        RPCGetAllianceBuildings.Response response = new RPCGetAllianceBuildings.Response();

        List<AllianceBuildingInfo> buildings = AllianceBuildingService.instance.getAllianceBuildings(user.getAllianceId());
        int flagCount = 0;
        for (AllianceBuildingInfo buildingInfo : buildings) {
            if (buildingInfo.getGid() == GlobalType.mapAllianceFlag.getId()) {
                flagCount++;
            } else {
                response.buildings.add(new ViewAllianceBuilding(buildingInfo));
            }
            if (buildingInfo.isBurnTo0() || buildingInfo.isHpLow()) {
                response.burnTo0Buildings.add(new ViewAllianceBuilding(buildingInfo));
            }
        }
        List<AllianceFlagRank> ranks = AllianceBuildingService.instance.getAllianceFlagRanks(user.getAllianceId());
        for (AllianceFlagRank rank : ranks) {
            if (!WorldUserManager.getInstance().isLocalUser(rank.getUserId())) {
                continue;
            }
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(rank.getUserId());
            if (worldUser == null)
                continue;
            ViewAllianceFlagRank flagView = new ViewAllianceFlagRank();
            flagView.user = ViewService.instance.createSimplestUserInfoView(rank.getUserId());
            if (worldUser.hasAlliance()) {
                WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(worldUser.getAllianceId());
                flagView.user.allianceFlag = worldAlliance.getAllianceCustomFlagStr();
            }

            flagView.count = rank.getCount();
            response.flags.add(flagView);
        }
        response.territoryCount = TerritoryManager.instance.getAllianceTerritories(user.getAllianceId(), false).length;
        response.flagCount = flagCount;

        MapNode cityNode = MapNodeManager.getInstance().getMapNodeRead(user.getCityNodeId());
        int superResourceTotalNum = 0;
        int superResourceRecoverNum = 0;
        int superResourceFullNum = 0;
        int superResourceCanFarmNum = 0;
        Multimap<GlobalType, ViewResourceNodeSimple> multimap = ArrayListMultimap.create();
        Set<Long> superResourceMap = TerritoryManager.instance.getAllResourceNodeInAllianceTerritory(user.getAllianceId());
        List<ViewResourceNodeSimple> recoverSuperResources = Lists.newArrayList();
        for (long nodeId : superResourceMap) {
            MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(nodeId);
            if (mapNode != null && mapNode.isSuperResourceNode()) {
                ResourceNode superNode = (ResourceNode) mapNode;
                superResourceTotalNum++;

                if (superNode.isRecovering()) {
                    superResourceRecoverNum++;
                    ViewResourceNodeSimple view = new ViewResourceNodeSimple();
                    view.id = superNode.getId();
                    view.x = superNode.x();
                    view.y = superNode.y();
                    view.type = superNode.getTypeId();
                    view.sortValue = GlobalType.getSuperResourceSortValue(superNode.getTypeId());
                    view.level = superNode.getLevel();
                    ResourceNodeInfo nodeInfo = FarmService.instance.getResourceNodeInfoByNodeId(view.id);
                    view.recoverTime = Math.max(0, nodeInfo.getRecoverTime() - Time.nowInt());
                    recoverSuperResources.add(view);
                } else {
                    FarmPointLevelConf conf = FarmPointConfManager.getInstance().getFarmPointLvConfByGid(superNode.getGid(), superNode.getLevel());
                    if (conf.getLimitUser() == superNode.getDefendTroops().size()) {
                        superResourceFullNum++;
                    } else {
                        superResourceCanFarmNum++;

                        ViewResourceNodeSimple view = new ViewResourceNodeSimple();
                        view.id = superNode.getId();
                        view.x = superNode.x();
                        view.y = superNode.y();
                        view.type = superNode.getTypeId();
                        view.sortValue = GlobalType.getSuperResourceSortValue(superNode.getTypeId());
                        view.curUserNum = superNode.getDefendTroops().size();
                        view.maxUserNum = conf.getLimitUser();
                        view.level = superNode.getLevel();
                        view.leftCount = FarmService.instance.getLeftResource(superNode);
                        view.distince = (int) (MapNode.distance(cityNode, superNode));
                        multimap.put(superNode.getType(), view);
                    }
                }
            }
        }

        if (superResourceTotalNum > 0) {
            List<ViewResourceNodeSimple> superResourceList = Lists.newArrayList();
            response.superResourceTotalNum = superResourceTotalNum;
            response.superResourceRecoverNum = superResourceRecoverNum;
            response.superResourceFullNum = superResourceFullNum;
            response.superResourceCanFarmNum = superResourceCanFarmNum;
            List<GlobalType> typeOrders = Lists.newArrayList(GlobalType.mapAdvanceFoodMine, GlobalType.mapAdvanceOilMine, GlobalType.mapAdvanceIronMine, GlobalType.mapAdvanceRareEarthMine);
            for (GlobalType nodeType : typeOrders) {
                List<ViewResourceNodeSimple> list = Lists.newArrayList(multimap.get(nodeType));
                Collections.sort(list, new Comparator<ViewResourceNodeSimple>() {
                    @Override
                    public int compare(ViewResourceNodeSimple o1, ViewResourceNodeSimple o2) {
                        if (o1.leftCount.equals(o2.leftCount)) {
                            if (o1.distince.equals(o2.distince)) {
                                if (o1.id == o2.id)
                                    return 0;
                                return o1.id > o2.id ? -1 : 1;
                            }
                            return o1.distince < o2.distince ? -1 : 1;
                        }
                        return o1.leftCount > o2.leftCount ? -1 : 1;
                    }
                });
                superResourceList.addAll(list);
            }
            response.superResourceList = superResourceList;
            response.recoverSuperResourceList = recoverSuperResources;
        }
        
        Set<Long> buffBuildings = TerritoryManager.instance.getAllBuffBuildingInAllianceTerritory(user.getAllianceId());
        //buff建筑限制条件
        Map<Integer, List<Long>> sortedBuffBuidingsMap = TerritoryManager.instance.getSortedAllianceBuffBuildMapInAllianceTerritory(user.getAllianceId());
        int eachTypeBuffBuildingLimit = GlobalConf.instance.getBuffBuildingsNumberLimit();
        Set<Integer> outOfNumberLimitEffect = new HashSet<Integer>();
        if(buffBuildings.size() >0){
        	int buffBuildingTotalNum = 0;
        	List<ViewBuffBuildingNodeSimple> viewBuffBuildingNodeSimples = Lists.newArrayList();
        	Map<Integer, Integer> totalEffectMap = Maps.newHashMap();
        	for(long nodeId : buffBuildings){
        		MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(nodeId);
        		if(mapNode != null && mapNode.isBuffBuildingNode()){
        		    List<Long> buffBuildingList = sortedBuffBuidingsMap.get(mapNode.getGid());
        			BuffBuildingNode buffBuildingNode = (BuffBuildingNode) mapNode;
        			buffBuildingTotalNum++;
        			
        			ViewBuffBuildingNodeSimple view = new ViewBuffBuildingNodeSimple();
        			view.id = buffBuildingNode.getId();
        			view.x = buffBuildingNode.x();
        			view.y = buffBuildingNode.y();
        			view.type = buffBuildingNode.getTypeId();
        			view.level = buffBuildingNode.getLevel();
        			if(buffBuildingList.indexOf(mapNode.getId()) >= eachTypeBuffBuildingLimit){
        			    view.isCountLimit = true; 
        			}
        			
        			MapBuildingConf mapBuildingConf = MapBuildingConfManager.getInstance().getMapBuildingConf(buffBuildingNode.getTypeId(), buffBuildingNode.getLevel());
        			Map<Integer, Integer> effectMap = GameUtility.convertIntListToMap(mapBuildingConf.getBuffEffectList());
        			view.buffBuildingEffectList = Lists.newArrayList();
        			for(Entry<Integer, Integer> entry : effectMap.entrySet()){
        				ViewBuffBuildingEffect vEffect = new ViewBuffBuildingEffect();
        				vEffect.type = entry.getKey();
        				vEffect.value = entry.getValue();
        				view.buffBuildingEffectList.add(vEffect);
        				if(view.isCountLimit){
        				    outOfNumberLimitEffect.add(entry.getKey());
        				    vEffect.isCountLimit = true;
        				}
        				
        				if(!totalEffectMap.containsKey(entry.getKey()) && !view.isCountLimit){
        					totalEffectMap.put(entry.getKey(), entry.getValue());
        				}else {
        				    if(!view.isCountLimit){
        				        totalEffectMap.put(entry.getKey(), totalEffectMap.get(entry.getKey()) + entry.getValue());    
        				    }
						}
        			}
        			viewBuffBuildingNodeSimples.add(view);
        		}
        	}
        	
        	response.buffBuildingList = viewBuffBuildingNodeSimples;
        	response.buffBuildingTotalEffectList = Lists.newArrayList();
        	response.buffBuildingTotalCount = buffBuildingTotalNum;
        	for(Entry<Integer, Integer> entry : totalEffectMap.entrySet()){
        		ViewBuffBuildingEffect vEffect = new ViewBuffBuildingEffect();
        		vEffect.type = entry.getKey();
        		vEffect.value = entry.getValue();
        		if(outOfNumberLimitEffect.contains(entry.getKey())){
        		    vEffect.isCountLimit = true;
        		}
        		response.buffBuildingTotalEffectList.add(vEffect);
        	}
        }

        List<Long> treasures = TreasureService.instance.findAllNodesByAllianceId(user.getAllianceId());
        if (treasures.size() > 0) {
            int treasuresResourceTotalNum = 0;
            int treasuresResourceFullNum = 0;
            int treasuresResourceCanFarmNum = 0;
            List<ViewResourceNodeSimple> list = Lists.newArrayList();
            for (long nodeId : treasures) {
                MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(nodeId);
                if (mapNode != null && mapNode.isTreasureNode()) {
                    TreasureNode treasureNode = (TreasureNode) mapNode;
                    treasuresResourceTotalNum++;
                    FarmPointLevelConf conf = FarmPointConfManager.getInstance().getFarmPointLvConfByGid(treasureNode.getGid(), treasureNode.getLevel());
                    if (conf.getLimitUser() == treasureNode.getDefendTroops().size()) {
                        treasuresResourceFullNum++;
                    } else {
                        treasuresResourceCanFarmNum++;

                        ViewResourceNodeSimple view = new ViewResourceNodeSimple();
                        view.id = treasureNode.getId();
                        view.x = treasureNode.x();
                        view.y = treasureNode.y();
                        view.type = treasureNode.getTypeId();
                        view.sortValue = GlobalType.getSuperResourceSortValue(treasureNode.getTypeId());
                        view.curUserNum = treasureNode.getDefendTroops().size();
                        view.maxUserNum = conf.getLimitUser();
                        view.level = treasureNode.getLevel();
                        view.leftCount = TreasureService.instance.getLeftResource(treasureNode);
                        view.distince = (int) (MapNode.distance(cityNode, treasureNode));
                        view.expireTime = treasureNode.getLeftTime();
                        list.add(view);
                    }
                }
            }
            Collections.sort(list, new Comparator<ViewResourceNodeSimple>() {
                @Override
                public int compare(ViewResourceNodeSimple o1, ViewResourceNodeSimple o2) {
                    if (o1.leftCount.equals(o2.leftCount)) {
                        if (o1.distince.equals(o2.distince)) {
                            if (o1.id == o2.id)
                                return 0;
                            return o1.id > o2.id ? -1 : 1;
                        }
                        return o1.distince < o2.distince ? -1 : 1;
                    }
                    return o1.leftCount > o2.leftCount ? -1 : 1;
                }
            });
            response.treasuresResourceFullNum = treasuresResourceFullNum;
            response.treasuresResourceTotalNum = treasuresResourceTotalNum;
            response.treasureCanFarmNum = treasuresResourceCanFarmNum;
            response.treasureList = list;
        }

        return response;
    }
    
    @RPCMethodAnnotation
    public RPCGetAllianceSuperResource.Response getAllianceSuperResource(RequestContext context, RPCGetAllianceSuperResource.Request request){
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d must join an alliance", user.getId());

        RPCGetAllianceSuperResource.Response response = new RPCGetAllianceSuperResource.Response();

        List<AllianceBuildingInfo> buildings = AllianceBuildingService.instance.getAllianceBuildings(user.getAllianceId());
        for (AllianceBuildingInfo buildingInfo : buildings) {
            if(GlobalType.isSuperResourceNode(buildingInfo.getGid())){
                response.buildings.add(new ViewAllianceBuilding(buildingInfo));
            }
        }
        
        MapNode cityNode = MapNodeManager.getInstance().getMapNodeRead(user.getCityNodeId());
        int superResourceTotalNum = 0;
        int superResourceRecoverNum = 0;
        int superResourceFullNum = 0;
        int superResourceCanFarmNum = 0;
        Multimap<GlobalType, ViewResourceNodeSimple> multimap = ArrayListMultimap.create();
        Set<Long> superResourceMap = TerritoryManager.instance.getAllResourceNodeInAllianceTerritory(user.getAllianceId());
        List<ViewResourceNodeSimple> recoverSuperResources = Lists.newArrayList();
        for (long nodeId : superResourceMap) {
            MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(nodeId);
            if (mapNode != null && mapNode.isSuperResourceNode()) {
                ResourceNode superNode = (ResourceNode) mapNode;
                superResourceTotalNum++;

                if (superNode.isRecovering()) {
                    superResourceRecoverNum++;
                    ViewResourceNodeSimple view = new ViewResourceNodeSimple();
                    view.id = superNode.getId();
                    view.x = superNode.x();
                    view.y = superNode.y();
                    view.type = superNode.getTypeId();
                    view.sortValue = GlobalType.getSuperResourceSortValue(superNode.getTypeId());
                    view.level = superNode.getLevel();
                    ResourceNodeInfo nodeInfo = FarmService.instance.getResourceNodeInfoByNodeId(view.id);
                    view.recoverTime = Math.max(0, nodeInfo.getRecoverTime() - Time.nowInt());
                    recoverSuperResources.add(view);
                } else {
                    FarmPointLevelConf conf = FarmPointConfManager.getInstance().getFarmPointLvConfByGid(superNode.getGid(), superNode.getLevel());
                    if (conf.getLimitUser() == superNode.getDefendTroops().size()) {
                        superResourceFullNum++;
                    } else {
                        superResourceCanFarmNum++;

                        ViewResourceNodeSimple view = new ViewResourceNodeSimple();
                        view.id = superNode.getId();
                        view.x = superNode.x();
                        view.y = superNode.y();
                        view.type = superNode.getTypeId();
                        view.sortValue = GlobalType.getSuperResourceSortValue(superNode.getTypeId());
                        view.curUserNum = superNode.getDefendTroops().size();
                        view.maxUserNum = conf.getLimitUser();
                        view.level = superNode.getLevel();
                        view.leftCount = FarmService.instance.getLeftResource(superNode);
                        view.distince = (int) (MapNode.distance(cityNode, superNode));
                        multimap.put(superNode.getType(), view);
                    }
                }
            }
        }

        if (superResourceTotalNum > 0) {
            List<ViewResourceNodeSimple> superResourceList = Lists.newArrayList();
            response.superResourceTotalNum = superResourceTotalNum;
            response.superResourceRecoverNum = superResourceRecoverNum;
            response.superResourceFullNum = superResourceFullNum;
            response.superResourceCanFarmNum = superResourceCanFarmNum;
            List<GlobalType> typeOrders = Lists.newArrayList(GlobalType.mapAdvanceFoodMine, GlobalType.mapAdvanceOilMine, GlobalType.mapAdvanceIronMine, GlobalType.mapAdvanceRareEarthMine);
            for (GlobalType nodeType : typeOrders) {
                List<ViewResourceNodeSimple> list = Lists.newArrayList(multimap.get(nodeType));
                Collections.sort(list, new Comparator<ViewResourceNodeSimple>() {
                    @Override
                    public int compare(ViewResourceNodeSimple o1, ViewResourceNodeSimple o2) {
                        if (o1.leftCount.equals(o2.leftCount)) {
                            if (o1.distince.equals(o2.distince)) {
                                if (o1.id == o2.id)
                                    return 0;
                                return o1.id > o2.id ? -1 : 1;
                            }
                            return o1.distince < o2.distince ? -1 : 1;
                        }
                        return o1.leftCount > o2.leftCount ? -1 : 1;
                    }
                });
                superResourceList.addAll(list);
            }
            response.superResourceList = superResourceList;
            response.recoverSuperResourceList = recoverSuperResources;
        }
        
        return response; 
    }

    @RPCMethodAnnotation
    public RPCGetAllianceBuilding.Response getAllianceBuilding(RequestContext context, RPCGetAllianceBuilding.Request request) {
        AllianceBuildingInfo buildingInfo = AllianceBuildingService.instance.getAllianceBuilding(context.getUser().getAllianceId(), AllianceMapNode.getBuildingIdByViewId(request.buildingId));
        Assertion.notNull(buildingInfo, RPCErrorType.ErrorDataError, "alliance building %d not exists");
        RPCGetAllianceBuilding.Response response = new RPCGetAllianceBuilding.Response();
        response.building = new ViewAllianceBuilding(buildingInfo);
        return response;
    }

    @RPCMethodAnnotation
    public RPCGetAllianceCityInfo.Response getAllianceCityInfo(RequestContext context, RPCGetAllianceCityInfo.Request request) {
        RPCGetAllianceCityInfo.Response response = new RPCGetAllianceCityInfo.Response();

        UserInfo user = context.getUser();
        if (user.hasAlliance()) {
            AllianceBuildingInfo build = AllianceBuildingService.instance.getAllianceBuilding(user.getAllianceId(), GlobalType.mapAllianceCity);
            if (build != null && !build.isDemolished()) {
                response.buildingId = build.getId();
                response.x = MapNode.idToX(build.getNodeId());
                response.y = MapNode.idToY(build.getNodeId());
            }
            WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
            if (worldAlliance != null && worldAlliance.getAllianceFlagSkin() > 0) {
                response.flagEffect = worldAlliance.getAllianceFlagSkin();
            }
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCGetAllianceDefendTroops.Response getAllianceDefendTroops(RequestContext context, RPCGetAllianceDefendTroops.Request request) {
        long buildId = AllianceMapNode.getBuildingIdByViewId(request.buildingId);
        AllianceBuildingInfo build = AllianceBuildingService.instance.getAllianceBuilding(context.getUser().getAllianceId(), buildId);
        Assertion.notNull(build, "Alliance Building %d doesn't exists", buildId);

        List<ViewTroop> vts = Lists.newArrayList();

        MapNode node = MapNodeManager.getInstance().getMapNodeRead(build.getNodeId());
        for (TroopInfo troop : TroopService.instance.getDefendTroopList(node.getId())) {
            vts.add(ViewService.instance.createTroopView(troop));
        }

        RPCGetAllianceDefendTroops.Response msg = new RPCGetAllianceDefendTroops.Response();
        msg.troops.addAll(vts);
        if (node.getType() != GlobalType.mapAllianceStronghold && node.getType() != GlobalType.mapAlliancePortalGate && node.getType() != GlobalType.mapAlliancePortalTower && node
                .getType() != GlobalType.mapAlliAltar) {
            msg.maxReinforceNum = TroopService.instance.getReforcementSoliderMaxCount(node, null);
        }
        return msg;
    }
    
    @RPCMethodAnnotation
    public RPCGetAllianceCarnivalDefendTroops.Response getAllianceCarnivalDefendTroops(RequestContext context, RPCGetAllianceCarnivalDefendTroops.Request request) {
        
        AllianceCarnivalBuilding carnivalBuilding = AllianceBuildingService.instance.getAllianceCarnivalBuilding(request.allianceId);
        Assertion.notNull(carnivalBuilding, "Alliance carnival Building %d doesn't exists", request.allianceId);

        List<ViewTroop> vts = Lists.newArrayList();

        MapNode node = MapNodeManager.getInstance().getMapNodeRead(carnivalBuilding.getNodeId());
        LoggerService.debug("getAllianceCarnivalDefendTroops gid:{},x:{},y:{},troopCount:{}",node.getGid(),MapNode.idToX(node.getId()),MapNode.idToY(node.getId()),TroopService.instance.getDefendTroopList(node.getId()).size());
        for (TroopInfo troop : TroopService.instance.getDefendTroopList(node.getId())) {
            vts.add(ViewService.instance.createTroopView(troop));
        }

        RPCGetAllianceCarnivalDefendTroops.Response msg = new RPCGetAllianceCarnivalDefendTroops.Response();
        msg.troops.addAll(vts);
        if (node.getType() != GlobalType.mapAllianceStronghold && node.getType() != GlobalType.mapAlliancePortalGate && node.getType() != GlobalType.mapAlliancePortalTower && node
                .getType() != GlobalType.mapAlliAltar) {
            msg.maxReinforceNum = TroopService.instance.getReforcementSoliderMaxCount(node, null);
        }
        return msg;
    }


    @RPCMethodAnnotation
    public void allianceInvite(RequestContext context, RPCAllianceInvite.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), "user %d not join an alliance!", user.getId());
        Assertion.isTrue(user.getId() != request.userId, "user %d not allow to invite himself!", user.getId());
        int rank = AllianceService.instance.getAllianceMemberRank(user.getAllianceId(), user.getId());
        Assertion.isTrue(rank >= ConstantConfig.alliance_member_rank3, "need rank4 to invite, user %d", user.getId());
        Assertion.isFalse(AllianceService.instance.isAllianceMemberFull(user.getAllianceId()), RPCErrorType.ErrorAllianceMaxNum, "alliance %d is full", user.getAllianceId());
        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(user.getAllianceId());

        UserInfo receiver = AccountService.instance.getUserInfo(request.userId);
        Assertion.notNull(receiver, RPCErrorType.ErrorDataError, "user %d not exists", request.userId);
        Assertion.isFalse(receiver.hasAlliance(), RPCErrorType.ErrorUserAlreadyHasAlliance, "user %d has joined an alliance , already", request.userId);

        AllianceService.instance.checkAlliUserSameSvr(receiver.getId(), alliance.getId());

        int count = 0;
        WorldAlliance selfAlliance = WorldAllianceManager.getInstance().getAllianceWrite(user.getAllianceId());
        if(selfAlliance != null){
            count = selfAlliance.getCurDayInviteCount();
            if(!Time.isSameDay(Time.nowLong(), selfAlliance.getLastInviteTime())){
                count = 0;
            }
        }
        Assertion.isTrue(count < GlobalConf.instance.getInvitationlimit(), RPCErrorType.InviteCountLimitPerDay,"invite_count_limit_per_day");
        WorldAllianceManager.getInstance().refreshInviteCount(selfAlliance, count);
        
        try {
            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
            int num = dbTool.getJdbcTemplate().queryForInt("select count(1) from " + AllianceInviteMail.EntryTableName + " where receiver=" + receiver.getId() + " and alliance_id=" + alliance
                    .getId());
            if (num > 0)
                return;
        } catch (Exception exp) {
            
        }
        Mails.sendAllianceInviteMail(user.getId(), receiver.getId(), alliance.getId());
    }

    @RPCMethodAnnotation
    public RPCAllianceInviteList.Response allianceInviteList(RequestContext context, RPCAllianceInviteList.Request request) {
        KingdomInfo kingdomInfo = KingdomService.instance.findCurrentKingdomInfo();
        Map<Long, KingdomPackageLog> kingdomPackageMap = Maps.newHashMap();
        if (kingdomInfo != null) {
            Set<KingdomPackageLog> logs = KingdomService.instance.findKingdomPackageLogs(kingdomInfo);
            for (KingdomPackageLog log : logs) {
                kingdomPackageMap.put(log.getUserId(), log);
            }
        }

        UserInfo user = context.getUser();
        List<Long> userIds = WorldAllianceManager.getInstance().searchInviteUserByKeyWorld(request.keyWords, user.getId(), request.openPanel);
        
        Map<Long, ViceCityPackageLog> viceCityPackageLogMap = Maps.newHashMap();
        Set<ViceCityPackageLog> logs = ViceCityWarService.instance.findAllViceCityPackageLogs();
        for (ViceCityPackageLog log : logs) {
            viceCityPackageLogMap.put(log.getUserId(), log);
        }  

        RPCAllianceInviteList.Response response = new RPCAllianceInviteList.Response();
        List<ViewUserSimple> users = Lists.newArrayList();
        for (long uid : userIds) {
            if (WorldUserManager.getInstance().isLocalUser(uid)) {
                ViewUserSimple vus = ViewService.instance.createUserInfoView(uid);
                if (vus != null) {
                    if (kingdomPackageMap.containsKey(uid)) {
                        vus.kingdomGiftPackage = kingdomPackageMap.get(uid).getGid();
                        vus.kingdomGiftPackageTime = kingdomPackageMap.get(uid).getUseTime();
                    }
                    if (viceCityPackageLogMap.containsKey(uid)) {
                        vus.viceCityGiftPackage = viceCityPackageLogMap.get(uid).getGid();
                        vus.viceCityGiftPackageTime = viceCityPackageLogMap.get(uid).getUseTime();
                    }
                    users.add(vus);
                }
            }
        }
        response.users = users;
        return response;
    }

    @RPCMethodAnnotation
    public void addAllianceMessageLog(RequestContext context, RPCAddAllianceMessageLog.Request request) {
        UserInfo userInfo = context.getUser();
        Assertion.isTrue(userInfo.hasAlliance(), "User %d has no alliance!", userInfo.getId());
        AllianceLogger logger = WorldAllianceManager.getInstance().getAllianceLogger(userInfo.getAllianceId());
        logger.addMessage(userInfo.getId(), request.text);
    }

    @RPCMethodAnnotation
    public void setAllianceFlag(RequestContext context, RPCSetAllianceFlag.Request request) {
        UserInfo user = context.getUser();
        Assertion.isFalse(AllianceBossService.instance.allianceBossCanView(user.getAllianceId()), "userId:%d,allianceId:%d", user.getId(), user.getAllianceId());

        RewardService.getInstance().pay(user, GlobalType.mojo.id(), GlobalConf.instance.getSetFlagcost());
        AllianceService.instance.setAllianceFlag(user, request.flag);

        if (request.needSync != null && request.needSync) {
            long viewportId = WorldUserManager.getInstance().getUserRead(user.getId()).getViewportNodeId();
            if (viewportId == -1)
                return;
            MapNode node = MapNodeManager.getInstance().getMapNodeRead(viewportId);
            Set<Long> watcherIds = Sets.newHashSet(WorldMapManager.instance.findWatchersWithNode(node));
            watcherIds.add(user.getId());
            CrossOptimizeManager.sendSyncMapDataViewPortMessage(watcherIds, viewportId);
        }
    }

    @RPCMethodAnnotation
    public RPCGetAllianceTechData.Response getAllianceTechData(RequestContext context, RPCGetAllianceTechData.Request request) {
        UserInfo userInfo = context.getUser();
        Assertion.isTrue(userInfo.hasAlliance(), RPCErrorType.ErrorDataError, "User %d has no alliance!", userInfo.getId());
        RPCGetAllianceTechData.Response response = new RPCGetAllianceTechData.Response();
        response.techData = AllianceTechService.instance.buildViewAllianceTechData(userInfo.getAllianceId(), userInfo.getId());
        response.score = AllianceService.instance.getAllianceInfo(userInfo.getAllianceId()).getScoreLong();
        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(userInfo.getAllianceId());
        response.recommendTech = alliance.getRecommendTech();
        return response;
    }

    @RPCMethodAnnotation
    public RPCResetDonateCD.Response resetDonateCD(RequestContext context, RPCResetDonateCD.Request request) {
        UserInfo user = context.getUser();

        UserDonateInfo donateInfo = AllianceService.instance.getUserDonate(user.getId());
        if (request.resetMojoCd) {
            donateInfo.setMojoTimes(GlobalConf.instance.getAllianceDonateTimes());
            donateInfo.setMojoRefreshTime(Time.nowInt());
        } else {
            donateInfo.setResTimes(GlobalConf.instance.getAllianceDonateTimes());
            donateInfo.setResRefreshTime(Time.nowInt());
        }

        AllianceService.instance.update(donateInfo);

        RewardService.getInstance().pay(user, GlobalType.mojo.id(), GlobalConf.instance.getAllianceDonateResetMojo());

        RPCResetDonateCD.Response response = new RPCResetDonateCD.Response();
        response.donateInfo = AllianceTechService.instance.buildViewDonateData(user.getId());
        return response;
    }

    @RPCMethodAnnotation
    public RPCDonate.Response donate(RequestContext context, RPCDonate.Request request) {
        if (request.count == null) {
            request.count = 1;
        }
        UserInfo userInfo = context.getUser();
        Assertion.isTrue(userInfo.hasAlliance(), RPCErrorType.ErrorDataError, "User %d has no alliance!", userInfo.getId());
        if (!ValveManager.instance.isDonateAsync()) {
            WorldAllianceLockManager.getInstance().lockAlliance(userInfo.getAllianceId());
        }
        int initDonateCD = AllianceService.instance.getJoinAllianceTime(userInfo.getId()) + GlobalConf.instance.getInitAllianceDonateCD();
        Assertion.isTrue(initDonateCD <= Time.nowInt(), RPCErrorType.ErrorDataError, " alliance init donate cd limit, %d is greater than  %d", initDonateCD, Time.nowInt());

        if (request.useMojo) {
            int cityLevel = CityService.instance.getCityLevel(userInfo.getId());
            Assertion.isTrue(cityLevel >= GlobalConf.instance.getMinDonateMojoLevel(), RPCErrorType.ErrorDonateMojoLevelError, "user %d donate with mojo , city level %d", userInfo.getId(), cityLevel);
        }
        RPCDonate.Response response = new RPCDonate.Response();
        if (ValveManager.instance.isDonateAsync()) {
            AllianceTechService.instance.donateAsync(userInfo.getAllianceId(), userInfo.getId(), request.gid, request.useMojo, request.count);
            response.donateAsync = true;
        } else {
            AllianceTechService.instance.donate(userInfo.getAllianceId(), userInfo.getId(), request.gid, request.useMojo, request.count);
            response.donateInfo = AllianceTechService.instance.buildViewDonateData(userInfo.getId());
            AllianceTech tech = AllianceTechService.instance.getAllianceTech(userInfo.getAllianceId(), request.gid);
            response.xp = tech.getXp();
            response.level = tech.getLevel();
            response.score = AllianceService.instance.getAllianceInfo(userInfo.getAllianceId()).getScoreLong();
            AllianceInfo alliance = AllianceService.instance.getAllianceInfo(userInfo.getAllianceId());
            response.recommendTech = alliance.getRecommendTech();
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCBuyAllianceStoreItem.Response buyAllianceStoreItem(RequestContext context, RPCBuyAllianceStoreItem.Request request) {
        StoreType st = IdEnum.get(StoreType.class, request.storeType);

        UserInfo user = context.getUser();
        ItemService.instance.buyStoreItem(user, st, request.gid, request.level, request.count);

        RPCBuyAllianceStoreItem.Response response = new RPCBuyAllianceStoreItem.Response();
        response.score = AllianceService.instance.getAllianceInfo(user).getScoreLong();
        return response;
    }

    @RPCMethodAnnotation
    public RPCGetAllianceStoreItems.Response getAllianceStoreItems(RequestContext context, RPCGetAllianceStoreItems.Request request) {
        UserInfo user = context.getUser();

        RPCGetAllianceStoreItems.Response response = new RPCGetAllianceStoreItems.Response();
        response.items = ItemService.instance.getStoreItems(user, StoreType.AllianceStore);
        response.items2 = ItemService.instance.getStoreItems(user, StoreType.AllianceStoreItem);
        response.score = AllianceService.instance.getAllianceInfo(user.getAllianceId()).getScoreLong();
        return response;
    }

    @RPCMethodAnnotation
    public void setRelationship(RequestContext context, RPCSetRelationship.Request request) {
        UserInfo user = context.getUser();

        WorldAlliance selfAlliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
        Assertion.notNull(selfAlliance, RPCErrorType.ErrorDataError, "user %d not joined an alliance", user.getId());

        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(user.getAllianceId());
        if (!Time.isSameDay(Time.nowLong(), alliance.getLastChangeRelationTime())) {
            alliance.setLastChangeRelationTime(Time.nowLong());
            alliance.setChangeRelationTimes(0);
        }
        Assertion.isTrue(alliance.getChangeRelationTimes() < GlobalConf.instance.getMaxChangeRelationTimes(), RPCErrorType.ErrorChangeAllianceRelationTimesLimit, "");

        WorldAlliance targetAlliance = WorldAllianceManager.getInstance().getAllianceRead(request.targetAllianceId);
        Assertion.notNull(targetAlliance, RPCErrorType.ErrorDataError, "target alliance %d not exists!", request.targetAllianceId);

        Assertion.isTrue(AllianceService.instance.isAllianceLeader(user.getId()), RPCErrorType.ErrorDataError, "user %d rank level not enough", user.getId());

        CrossKingdomWarService.instance.checkAllianceOpLimitInWarTime(user.getAllianceId());
        CrossKingdomWarService.instance.checkAllianceOpLimitInWarTime(targetAlliance.getId());

        SpaceWarService.instance.checkAllianceOpLimitInWarTime(user.getAllianceId());
        SpaceWarService.instance.checkAllianceOpLimitInWarTime(targetAlliance.getId());
        
        SuperCarnivalService.instance.checkAllianceOpLimitInWarTime(user.getAllianceId());
        SuperCarnivalService.instance.checkAllianceOpLimitInWarTime(targetAlliance.getId());
        
        LegendWarService.instance.checkAlliSameSvr(user.getAllianceId(), targetAlliance.getId());

        AllianceRelation relation = AllianceRelationService.instance.findRelationship(selfAlliance.getId(), targetAlliance.getId());

        AllianceRelationType type = IdEnum.get(AllianceRelationType.class, request.relation);
        Assertion.isTrue(type != AllianceRelationType.family, RPCErrorType.ErrorDataError, "not allowed family");

        if (relation != null && relation.getRelation() == type) {
            return;
        }

        if (type == AllianceRelationType.neutral) { // 解除
            Assertion.notNull(relation, RPCErrorType.ErrorDataError, "Alliance relation between two alliance %d , %d not exists", selfAlliance.getId(), targetAlliance.getId());
            if (relation.getRelation() == AllianceRelationType.family) {
                AllianceRelation anotherRelation = AllianceRelationService.instance.findRelationship(targetAlliance.getId(), selfAlliance.getId());
                if (anotherRelation != null)
                    AllianceRelationService.instance.delete(anotherRelation);
            }

            AllianceRelationService.instance.delete(relation);

            Mails.sendNeutralRelationMail(relation.getAllianceId(), relation.getTargetAllianceId(), relation.getRelation());
        } else { // 设置状态
            if (relation == null) {
                relation = new AllianceRelation();
                relation.setAllianceId(user.getAllianceId());
                relation.setRelation(type);
                relation.setTargetAllianceId(request.targetAllianceId);
                AllianceRelationService.instance.create(relation);
            } else {
                if (relation.getRelation() == AllianceRelationType.family) {
                    AllianceRelation anotherRelation = AllianceRelationService.instance.findRelationship(targetAlliance.getId(), selfAlliance.getId());
                    if (anotherRelation != null)
                        AllianceRelationService.instance.delete(anotherRelation);
                }
                relation.setRelation(type);
                AllianceRelationService.instance.update(relation);
            }

            if (type == AllianceRelationType.enemy) {
                AllianceRelation anotherRelation = AllianceRelationService.instance.findRelationship(targetAlliance.getId(), selfAlliance.getId());
                if (anotherRelation != null) {
                    AllianceRelationService.instance.delete(anotherRelation);
                }

                AllianceRelation r2 = new AllianceRelation();
                r2.setAllianceId(targetAlliance.getId());
                r2.setRelation(type);
                r2.setTargetAllianceId(selfAlliance.getId());
                AllianceRelationService.instance.create(r2);
            }

            Mails.sendRelationMail(relation.getAllianceId(), relation.getTargetAllianceId(), type);
        }

        alliance.addChangeRelationTime();
        AllianceService.instance.update(alliance);

        AllianceRelationRequestService.instance.deleteAllianceRelationRequest(relation.getAllianceId(), relation.getTargetAllianceId());

        List<Long> updateAllianceLists = Lists.newArrayList(selfAlliance.getId(), targetAlliance.getId());
        AllianceRelationService.instance.pushAllianceRelationList(updateAllianceLists);
        AllianceRelationService.instance.syncMapData(updateAllianceLists);

        WorldAllianceManager.getInstance().getAllianceLogger(selfAlliance.getId()).addSetRelationship(user, targetAlliance.getId(), type.id());
    }

    @RPCMethodAnnotation
    public RPCGetRelationship.Response getRelationship(RequestContext context, RPCGetRelationship.Request request) {
        UserInfo user = context.getUser();
        Assertion.notNull(user.hasAlliance(), "user %d not joined an alliance", user.getId());

        RPCGetRelationship.Response response = new RPCGetRelationship.Response();

        List<AllianceRelation> relations = AllianceRelationService.instance.findByOwnerId(user.getAllianceId());
        for (AllianceRelation relation : relations) {
            WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(relation.getTargetAllianceId());
            if (worldAlliance != null) {
                ViewAlliance allianceView = ViewService.instance.createAllianceSimpleView(worldAlliance);
                response.alliances.add(allianceView);
            } else {
                AllianceRelationService.instance.delete(relation);
            }
        }

        // 自己联盟的申请列表, 最近的5条记录
        List<AllianceRelationRequest> requestRelations = AllianceRelationRequestService.instance.findApplyList(user.getAllianceId());
        Collections.sort(requestRelations, new Comparator<AllianceRelationRequest>() {
            @Override
            public int compare(AllianceRelationRequest o1, AllianceRelationRequest o2) {
                if (o1.getId() == o2.getId())
                    return 0;
                return o2.getId() > o1.getId() ? 1 : -1;
            }
        });
        for (AllianceRelationRequest temp : requestRelations) {
            ViewAllianceRelationRequest view = ViewService.instance.createAllianceRelationRequest(temp);
            if (view != null) {
                response.applyList.add(view);
            }
        }

        // 自己联盟的审核列表
        List<AllianceRelationRequest> applyRelations = AllianceRelationRequestService.instance.findAuditList(user.getAllianceId());
        for (AllianceRelationRequest temp : applyRelations) {
            ViewAllianceRelationRequest view = ViewService.instance.createAllianceRelationRequest(temp);
            if (view != null)
                response.requestList.add(view);
        }
        return response;
    }

    @RPCMethodAnnotation
    public void setAllianceLanguage(RequestContext context, RPCSetAllianceLanguage.Request request) {
        UserInfo user = context.getUser();

        Assertion.isTrue(user.hasAlliance(), "user %d not join an alliance", user.getId());
        Assertion.isTrue(AllianceService.instance.isAllianceChief(user.getId()), "only alliance chief can change alliance language");

        GameLanguage language = IdEnum.get(GameLanguage.class, request.language);
        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(user.getAllianceId());
        alliance.setLanguage(language);
        AllianceService.instance.update(alliance);

        RPCSetAllianceLanguage.Response response = ViewService.instance.createSetAllianceLanguageMessage(language);

        List<Long> notifyUsers = Lists.newArrayList();
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(user.getAllianceId());
        for (AllianceMember member : members) {
            notifyUsers.add(member.getUserId());
        }
        WorldMessageManager.instance.send(notifyUsers, response);
    }

    @RPCMethodAnnotation
    public RPCGetAllianceDepotInfo.Response getAllianceDepotInfo(RequestContext context, RPCGetAllianceDepotInfo.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), "user %d not join an alliance", user.getId());

        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(user.getAllianceId());

        RPCGetAllianceDepotInfo.Response response = new RPCGetAllianceDepotInfo.Response();
        response.territory = TerritoryManager.instance.getAllianceTerritories(user.getAllianceId(), false).length;
        response.taxRate = AllianceService.instance.getTaxRatePercent(alliance.getId());
        response.resource = alliance.getTaxList();
        return response;
    }

    @RPCMethodAnnotation
    public RPCGetAllianceTaxLog.Response getAllianceTaxLog(RequestContext context, RPCGetAllianceTaxLog.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), "user %d not join an alliance", user.getId());

        List<ViewTaxLog> list = Lists.newArrayList();
        List<AllianceTaxLog> logs = AllianceTaxLogService.instance.getTaxLogs(user.getAllianceId(), request.startNum);
        for (AllianceTaxLog log : logs) {
            ViewTaxLog view = ViewService.instance.createViewTaxLog(log);
            if (view != null)
                list.add(view);
        }

        RPCGetAllianceTaxLog.Response response = new RPCGetAllianceTaxLog.Response();
        response.taxes = list;
        return response;
    }

    @RPCMethodAnnotation
    public void giveAllianceDepotResource(RequestContext context, RPCGiveAllianceDepotResource.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), "user %d not join an alliance", user.getId());

        //添加同步锁联盟
        WorldAllianceLockManager.getInstance().lockAlliance(user.getAllianceId());

        int memberRank = AllianceService.instance.getAllianceMemberRank(user.getAllianceId(), user.getId());
        Assertion.isTrue(memberRank == ConstantConfig.alliance_member_rank5, "only r5 can use depot resource, user %d , rank %d", user.getId(), memberRank);
        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(user.getAllianceId());

        int leftTax = alliance.getTaxByGid(request.gid);
        Assertion.isTrue(leftTax >= GlobalConf.instance.getAllianceDepotMinResourceByGid(request.gid), "depot resource not enough to use");

        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(user.getAllianceId());

        List<AllianceMember> giveMembers = members;
        Map<Integer, Float> rankCoefficient;
        if(request.gid == GlobalType.iron.id() || request.gid == GlobalType.rareEarth.id()) {
            giveMembers = members.stream().filter((member) -> {
                WorldUser worldUser = WorldUserManager.getInstance().getUserRead(member.getUserId());
                if (worldUser != null && worldUser.getCityLevel() >= GlobalConf.instance.getMinCityLevelCanShareAllianceGift()) {
                    return true;
                } else {
                    return false;
                }
            }).collect(Collectors.toList());

            if( giveMembers.size()==0){
                LoggerService.error("giveAllianceDepotResource has no user, returned");
                return;
            }
            rankCoefficient = AllianceService.instance.getAllianceRewardCoefficientMap(giveMembers);
        }else {
            rankCoefficient = AllianceService.instance.getAllianceRewardCoefficientMap(members);
        }

        for (AllianceMember member : giveMembers) {
            UserInfo temp = AccountService.instance.getUserInfo(member.getUserId());

            int resource = (int) (Math.ceil(leftTax * rankCoefficient.get(member.getRank())));
            if (resource > 0) {
                RewardService.getInstance().giveReward(temp, request.gid, resource);
                Mails.sendAllianceDepotMail(alliance.getId(), member.getUserId(), request.gid, resource);
            }
        }
        alliance.clearTaxByGid(request.gid);

        AllianceService.instance.update(alliance);
    }

    @RPCMethodAnnotation
    public RPCGetBuildAllianceFlagInfo.Response getBuildAllianceFlagInfo(RequestContext context, RPCGetBuildAllianceFlagInfo.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getId());
        AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(user.getAllianceId());
        RPCGetBuildAllianceFlagInfo.Response response = new RPCGetBuildAllianceFlagInfo.Response();
        response.flag_c = AllianceBuildingService.instance.getAllianceBuildings(user.getAllianceId(), GlobalType.mapAllianceFlag).size();
        response.score = allianceInfo.getScore();
        AllianceBuildingInfo allianceCity = AllianceBuildingService.instance.getAllianceBuilding(user.getAllianceId(), GlobalType.mapAllianceCity);
        boolean allianceCityExist = allianceCity != null && !allianceCity.isDemolished();
        response.allianceCityExist = allianceCityExist ? 1 : 0;
        return response;
    }

    @RPCMethodAnnotation
    public void setAllianceFlagEffect(RequestContext context, RPCSetAllianceFlagEffect.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getId());

        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(user.getAllianceId());
        alliance.setCustomFlagEffect(request.flagEffect);

        AllianceService.instance.update(alliance);

        WorldAllianceManager.getInstance().refreshAlliance(alliance.getId());
    }

    @RPCMethodAnnotation
    public RPCWorshipAllianceFlag.Response worshipAllianceFlag(RequestContext context, RPCWorshipAllianceFlag.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(WorshipService.instance.getWorshipStatus(user.getId()) == WorshipUser.CanWorship, RPCErrorType.ErrorDataError, "user %d cannot worship flag today", user.getId());

        WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(request.allianceId);
        Assertion.notNull(worldAlliance, RPCErrorType.ErrorDataError, "alliance %d not exists", request.allianceId);

        WorshipService.instance.worship(request.allianceId, user.getId());

        // 获取奖励
        List<Reward> rewards = WorshipConfManager.getInstance().randomWorshipRewards();
        RewardService.getInstance().giveRewards(user, rewards);

        UserDailyTaskService.instance.record(user, DailyTaskType.WorshipAllianceFlag, UserDailyTaskLog.DefaultTimes);

        RPCWorshipAllianceFlag.Response response = new RPCWorshipAllianceFlag.Response();
        response.rewards = rewards;
        return response;
    }

    @RPCMethodAnnotation
    public void allianceRelationshipOperation(RequestContext context, RPCAllianceRelationshipOperation.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not joined an alliance", user.getId());
        Assertion.isTrue(AllianceService.instance.isAllianceLeader(user.getId()), RPCErrorType.ErrorDataError, "user %d rank level not enough", user.getId());

        CrossKingdomWarService.instance.checkAllianceOpLimitInWarTime(user.getAllianceId());
        SpaceWarService.instance.checkAllianceOpLimitInWarTime(user.getAllianceId());
        SuperCarnivalService.instance.checkAllianceOpLimitInWarTime(user.getAllianceId());
        switch (request.operationType) {
        case ingoreAll:
            AllianceRelationRequestService.instance.ingoreAll(user.getAllianceId());
            break;
        case apply:
            AllianceRelationRequestService.instance.apply(user.getId(), user.getAllianceId(), request.id);
            break;
        case allowApply:
            AllianceRelationRequestService.instance.allowApply(user.getAllianceId(), request.id);
            break;
        case rejectApply:
            AllianceRelationRequestService.instance.rejectApply(user.getAllianceId(), request.id);
            break;
        case rejectAll:
            AllianceRelationRequestService.instance.rejectAll(user.getAllianceId());
            break;
        case abort:
            AllianceRelationRequestService.instance.abort(user.getAllianceId(), request.id);
            break;
        default:
            break;
        }
    }

    @RPCMethodAnnotation
    public RPCQueryMapProtableGate.Response queryMapProtableGate(RequestContext context, RPCQueryMapProtableGate.Request request) {
        int status = 0;

        long nodeId = MapNode.toId(request.x, request.y);
        MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(nodeId);
        WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getMapNodeAlliance(mapNode);
        if (worldAlliance != null && (mapNode.getType() == GlobalType.mapAlliancePortalGate || mapNode.getType() == GlobalType.mapAlliancePortalTower)) {
            AllianceBuildingInfo build = AllianceBuildingService.instance.getAllianceBuilding(worldAlliance.getId(), GlobalType.mapAlliancePortalGate);
            if (build != null) {
                status = 1;
                if (build.isDemolished()) {
                    status = 3;
                } else {
                    if (build.getRebuildCdFinishTime() > Time.nowInt()) {
                        status = 2;
                    }
                }
            }
        }

        RPCQueryMapProtableGate.Response response = new RPCQueryMapProtableGate.Response();
        response.status = status;
        return response;
    }

    @RPCMethodAnnotation
    public void setAllianceRecommendTech(RequestContext context, RPCSetAllianceRecommendTech.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "User %d has no alliance!", user.getId());
        Assertion.isTrue(AllianceService.instance.isAllianceLeader(user.getId()), RPCErrorType.ErrorDataError, "user %d rank level not enough", user.getId());
        if (request.recommendTech != null) {
            AllianceInfo alliance = AllianceService.instance.getAllianceInfo(user.getAllianceId());
            alliance.setRecommendTech(request.recommendTech);
            AllianceService.instance.update(alliance);
        }
    }

    @RPCMethodAnnotation
    public RPCGetAllianceSkillData.Response getAllianceSkillData(RequestContext context, RPCGetAllianceSkillData.Request request) {
        UserInfo userInfo = context.getUser();
        Assertion.isTrue(userInfo.hasAlliance(), RPCErrorType.ErrorDataError, "User %d has no alliance!", userInfo.getId());
        RPCGetAllianceSkillData.Response response = new RPCGetAllianceSkillData.Response();
        response.skillData = AllianceSkillService.instance.buildViewAllianceSkillData(userInfo.getAllianceId(), userInfo.getId());
        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(userInfo.getAllianceId());
        response.recommendSkill = alliance.getRecommendSkill();
        UserPrayerDonateLog log = UserPrayerDonateLogService.instance.findByUserId(userInfo.getId());
        if (log != null) {
            if (log.resetBySameDay()) {
                UserPrayerDonateLogService.instance.update(log);
            }
            response.leftDonate = Math.max(GlobalConf.instance.getDayDonatePrayerCount() - log.getDayCount(), 0);
        } else {
            response.leftDonate = GlobalConf.instance.getDayDonatePrayerCount();
        }
        return response;
    }

    @RPCMethodAnnotation
    public void setAllianceRecommendSkill(RequestContext context, RPCSetAllianceRecommendSkill.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "User %d has no alliance!", user.getId());
        Assertion.isTrue(AllianceService.instance.isAllianceLeader(user.getId()), RPCErrorType.ErrorDataError, "user %d rank level not enough", user.getId());
        if (request.recommendSkill != null) {
            AllianceInfo alliance = AllianceService.instance.getAllianceInfo(user.getAllianceId());
            alliance.setRecommendSkill(request.recommendSkill);
            AllianceService.instance.update(alliance);
        }
    }

    @RPCMethodAnnotation
    public RPCAllianceSkillDonate.Response skillDonate(RequestContext context, RPCAllianceSkillDonate.Request request) {
        UserInfo userInfo = context.getUser();
        Assertion.isTrue(userInfo.hasAlliance(), RPCErrorType.ErrorDataError, "User %d has no alliance!", userInfo.getId());
        int initDonateCD = AllianceService.instance.getJoinAllianceTime(userInfo.getId()) + GlobalConf.instance.getPrayerCardDonateJoinAllianceCD();
        Assertion.isTrue(initDonateCD <= Time.nowInt(), RPCErrorType.ErrorDataError, " alliance init donate cd limit, %d is greater than  %d", initDonateCD, Time.nowInt());

        RPCAllianceSkillDonate.Response response = new RPCAllianceSkillDonate.Response();
        AllianceSkillService.instance.donate(userInfo.getAllianceId(), userInfo.getId(), request.gid, request.count);
        UserPromoteTaskActivityManager.instance.addUserPromoteTaskActivityScore(userInfo, UserPromoteActiveTaskType.allianceSkillDonate, request.count);
        UserDailyTaskService.instance.record(userInfo, DailyTaskType.HieronDonate, request.count);
        UserRealmExciteService.instance.recordPrayerCardDonate(userInfo.getId(), request.count);
        response.skill = AllianceSkillService.instance.buildViewAllianceSkill(AllianceSkillService.instance.getAllianceSkillByGid(userInfo.getAllianceId(), request.gid));
        return response;
    }

    @RPCMethodAnnotation
    public RPCAllianceSkillActivate.Response activateAllianceSkill(RequestContext context, RPCAllianceSkillActivate.Request request) {
        UserInfo userInfo = context.getUser();
        Assertion.isTrue(userInfo.hasAlliance(), RPCErrorType.ErrorDataError, "User %d has no alliance!", userInfo.getId());

        RPCAllianceSkillActivate.Response response = new RPCAllianceSkillActivate.Response();
        AllianceSkillService.instance.activateAllianceSkill(userInfo, request.gid, request.superMineType, request.kickUserId);

        response.skill = AllianceSkillService.instance.buildViewAllianceSkill(AllianceSkillService.instance.getAllianceSkillByGid(userInfo.getAllianceId(), request.gid));
        return response;
    }

    @RPCMethodAnnotation
    public RPCGetAllianceHieronStatus.Response getAlliHieronStatus(RequestContext context, RPCGetAllianceHieronStatus.Request request) {
        UserInfo userInfo = context.getUser();
        Assertion.isTrue(userInfo.hasAlliance(), RPCErrorType.ErrorDataError, "User %d has no alliance!", userInfo.getId());
        AllianceBuildingInfo building = AllianceBuildingService.instance.getAllianceBuilding(userInfo.getAllianceId(), GlobalType.mapAllianceHieron);
        RPCGetAllianceHieronStatus.Response response = new RPCGetAllianceHieronStatus.Response();
        if (building == null) {
            response.status = 0;
        } else if (building.isDemolished()) {
            response.status = 2;
        } else {
            response.status = 1;
        }

        return response;
    }

    @RPCMethodAnnotation
    public RPCGetSuperMineStatus.Response getSuperMineStatus(RequestContext context, RPCGetSuperMineStatus.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d must join an alliance", user.getId());

        RPCGetSuperMineStatus.Response response = new RPCGetSuperMineStatus.Response();

        Set<Long> superResourceMap = TerritoryManager.instance.getAllResourceNodeInAllianceTerritory(user.getAllianceId());
        for (long nodeId : superResourceMap) {
            MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(nodeId);
            if (mapNode != null && mapNode.isSuperResourceNode()) {
                ResourceNode superNode = (ResourceNode) mapNode;
                if (superNode.isRecovering()) {
                    if (superNode.getGid() == GlobalType.mapAdvanceFoodMine.id()) {
                        response.foodMindCdCount = response.foodMindCdCount + 1;

                    } else if (superNode.getGid() == GlobalType.mapAdvanceOilMine.id()) {
                        response.woodMindCdCount = response.woodMindCdCount + 1;

                    } else if (superNode.getGid() == GlobalType.mapAdvanceIronMine.id()) {
                        response.stoneMindCdCount = response.stoneMindCdCount + 1;

                    } else if (superNode.getGid() == GlobalType.mapAdvanceRareEarthMine.id()) {
                        response.ironMindCdCount = response.ironMindCdCount + 1;
                    }

                }
            }
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCQueryAlliTask.Response queryAlliTask(RequestContext context, RPCQueryAlliTask.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d must join an alliance", user.getId());
        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(user.getAllianceId());
        WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
        RPCQueryAlliTask.Response resp = new RPCQueryAlliTask.Response();
        resp.alli = ViewService.instance.createAllianceSimpleView(worldAlliance);
        resp.reward1 = GlobalConf.instance.getAlliTaskReward1();
        resp.reward2 = GlobalConf.instance.getAlliTaskReward2();
        resp.reward3 = GlobalConf.instance.getAlliTaskReward3();
        resp.score1 = alliance.getTaskScoreNum();
        resp.score2 = GlobalConf.instance.getAlliTaskAlliScore();
        resp.alliCityNum1 = alliance.getTaskCityNum();
        resp.alliCityNum2 = GlobalConf.instance.getAlliTaskCityNum();
        resp.flagNum1 = alliance.getTaskKillZombieNum();
        resp.flagNum2 = GlobalConf.instance.getAlliTaskKillZombieNum();
        return resp;
    }

    @RPCMethodAnnotation
    public RPCQueryAlliMission.Response queryAlliMission(RequestContext context, RPCQueryAlliMission.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d must join an alliance", user.getId());
        AllianceMissionService.instance.refreshMission(user);
        AllianceMissionService.instance.recordSignIn(user);
        List<AllianceMission> missionList = AllianceMissionService.instance.getAllianceMissions(user.getAllianceId());
        List<ViewAlliMission> list = Lists.newArrayList();
        for (AllianceMission mission : missionList) {
            if (!mission.isValid()) {
                continue;
            }
            AllianceMissionUser missionUser = AllianceMissionService.instance.getAllianceMissionUser(user.getId(), mission.getGid());

            Assertion.isTrue(missionUser!=null, RPCErrorType.ErrorDataError, "missionUser is null ,user_id %d ,missoinId:%d return rpc_error", user.getId(), mission.getGid());

            AllianceMissionRatioConf ratioConf = AllianceMissionService.instance.getAlliMissionRatioConf(user.getAllianceId());
            AllianceMissionConf missionConf = ConfigManager.getInstance().getAllianceMissionConfMap().get(mission.getGid());

            ViewAlliMission view = new ViewAlliMission();
            view.gid = mission.getGid();
            view.currentNum = mission.getCurrentNum();

            view.target1 = mission.getTarget1();
            view.status1 = mission.getCurrentNum() >= mission.getTarget1() ? 1 : 0;
            if (missionUser.isReward1()) {
                view.status1 = 2;
            }
            view.reward1 = RewardUtil.multiRewards(missionConf.getReward1(), ratioConf.getReward());

            view.target2 = mission.getTarget2();
            view.status2 = mission.getCurrentNum() >= mission.getTarget2() ? 1 : 0;
            if (missionUser.isReward2()) {
                view.status2 = 2;
            }
            view.reward2 = RewardUtil.multiRewards(missionConf.getReward2(), ratioConf.getReward());

            view.target3 = mission.getTarget3();
            view.status3 = mission.getCurrentNum() >= mission.getTarget3() ? 1 : 0;
            if (missionUser.isReward3()) {
                view.status3 = 2;
            }
            view.reward3 = RewardUtil.multiRewards(missionConf.getReward3(), ratioConf.getReward());

            list.add(view);
        }
        Collections.sort(list, new Comparator<ViewAlliMission>() {
            @Override
            public int compare(ViewAlliMission o1, ViewAlliMission o2) {
                return Integer.compare(o1.gid, o2.gid);
            }
        });

        CommonResponse.getUpdate(user.getId()).alliMissionTip = AllianceMissionService.instance.getTipNum(user.getId(), user.getAllianceId());
        RPCQueryAlliMission.Response resp = new RPCQueryAlliMission.Response();
        resp.missions = list;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCRewardAlliMission.Response rewardAlliMission(RequestContext context, RPCRewardAlliMission.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d must join an alliance", user.getId());

        Assertion.isTrue(AllianceMissionService.instance.isOldMemberInAlli(user.getId()), RPCErrorType.ErrorDataError, " alliance init donate cd limit, user %d alliance %d", user.getId(), user
                .getAllianceId());

        List<Reward> retRewards = Lists.newArrayList();

        if (request.gid == 0) {
            AllianceMissionRatioConf ratioConf = AllianceMissionService.instance.getAlliMissionRatioConf(user.getAllianceId());
            if (ratioConf != null) {
                List<AllianceMission> missions = AllianceMissionService.instance.getAllianceMissions(user.getAllianceId());
                for (AllianceMission mission : missions) {
                    if (mission.isValid()) {
                        AllianceMissionConf missionConf = ConfigManager.getInstance().getAllianceMissionConfMap().get(mission.getGid());

                        AllianceMissionUser missionUser = AllianceMissionService.instance.getAllianceMissionUser(user.getId(), mission.getGid());
                        if (!missionUser.isReward1() && mission.getTarget1() <= mission.getCurrentNum()) {
                            List<Reward> rewards = RewardUtil.multiRewards(missionConf.getReward1(), ratioConf.getReward());
                            RewardService.getInstance().giveRewards(user, rewards);
                            missionUser.setReward1(true);

                            AllianceMissionService.instance.addRewardMissionLog(user, mission.getGid(), 1, rewards);

                            retRewards.addAll(rewards);
                        }
                        if (!missionUser.isReward2() && mission.getTarget2() <= mission.getCurrentNum()) {
                            List<Reward> rewards = RewardUtil.multiRewards(missionConf.getReward2(), ratioConf.getReward());
                            RewardService.getInstance().giveRewards(user, rewards);
                            missionUser.setReward2(true);
                            AllianceMissionService.instance.addRewardMissionLog(user, mission.getGid(), 2, rewards);

                            retRewards.addAll(rewards);
                        }
                        if (!missionUser.isReward3() && mission.getTarget3() <= mission.getCurrentNum()) {
                            List<Reward> rewards = RewardUtil.multiRewards(missionConf.getReward3(), ratioConf.getReward());
                            RewardService.getInstance().giveRewards(user, rewards);
                            missionUser.setReward3(true);

                            AllianceMissionService.instance.addRewardMissionLog(user, mission.getGid(), 3, rewards);
                            retRewards.addAll(rewards);
                        }
                        AllianceMissionService.instance.updateMissionUser(missionUser);
                    }
                }
                CommonResponse.getUpdate(user.getId()).alliMissionTip = AllianceMissionService.instance.getTipNum(user.getId(), user.getAllianceId());
            }
        } else {
            AllianceMission mission = AllianceMissionService.instance.getAllianceMission(user.getAllianceId(), request.gid);
            Assertion.notNull(mission, RPCErrorType.ErrorDataError, "alliance mission %d is null", request.gid);
            Assertion.isTrue(mission.isValid(), RPCErrorType.ErrorDataError, "alliance mission %d is invalid", user.getAllianceId());

            AllianceMissionUser missionUser = AllianceMissionService.instance.getAllianceMissionUser(user.getId(), mission.getGid());

            AllianceMissionRatioConf ratioConf = AllianceMissionService.instance.getAlliMissionRatioConf(user.getAllianceId());
            if (ratioConf != null) {
                AllianceMissionConf missionConf = ConfigManager.getInstance().getAllianceMissionConfMap().get(mission.getGid());
                List<Reward> rewards = Lists.newArrayList();
                if (request.index == 1) {
                    Assertion.isTrue(mission.getTarget1() <= mission.getCurrentNum(), RPCErrorType.ErrorDataError, "alliance mission %d not complete stage ", mission.getId());
                    Assertion.isFalse(missionUser.isReward1(), RPCErrorType.ErrorDataError, "alliance mission %d user %d is rewarded", request.gid, user.getId());
                    rewards = RewardUtil.multiRewards(missionConf.getReward1(), ratioConf.getReward());
                    RewardService.getInstance().giveRewards(user, rewards);
                    missionUser.setReward1(true);
                    retRewards.addAll(rewards);
                } else if (request.index == 2) {
                    Assertion.isTrue(mission.getTarget2() <= mission.getCurrentNum(), RPCErrorType.ErrorDataError, "alliance mission %d not complete stage ", mission.getId());
                    Assertion.isFalse(missionUser.isReward2(), RPCErrorType.ErrorDataError, "alliance mission %d user %d is rewarded", request.gid, user.getId());
                    rewards = RewardUtil.multiRewards(missionConf.getReward2(), ratioConf.getReward());
                    RewardService.getInstance().giveRewards(user, rewards);
                    missionUser.setReward2(true);
                    retRewards.addAll(rewards);
                } else if (request.index == 3) {
                    Assertion.isTrue(mission.getTarget3() <= mission.getCurrentNum(), RPCErrorType.ErrorDataError, "alliance mission %d not complete stage ", mission.getId());
                    Assertion.isFalse(missionUser.isReward3(), RPCErrorType.ErrorDataError, "alliance mission %d user %d is rewarded", request.gid, user.getId());
                    rewards = RewardUtil.multiRewards(missionConf.getReward3(), ratioConf.getReward());
                    RewardService.getInstance().giveRewards(user, rewards);
                    missionUser.setReward3(true);
                    retRewards.addAll(rewards);
                }
                AllianceMissionService.instance.updateMissionUser(missionUser);
                CommonResponse.getUpdate(user.getId()).alliMissionTip = AllianceMissionService.instance.getTipNum(user.getId(), user.getAllianceId());
                AllianceMissionService.instance.addRewardMissionLog(user, mission.getGid(), request.index, rewards);
            }
        }
        RPCRewardAlliMission.Response resp = new RPCRewardAlliMission.Response();
        resp.rewards = RewardUtil.combine(retRewards);
        return resp;
    }

    
    @RPCMethodAnnotation
    public RPCAllianceAppointmentOfficer.Response appointmentOfficer(RequestContext context, RPCAllianceAppointmentOfficer.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d must join an alliance", user.getId());
        AllianceMember member = AllianceService.instance.getAllianceMember(user.getAllianceId(), user.getId());
        Assertion.isTrue(member.getRank() == ConstantConfig.alliance_member_rank5, RPCErrorType.ErrorDataError, "user %d rank not enough in alliance", user.getId());
      return AllianceService.instance.appointmentAllianeMemberOffice(member.getAllianceId(),IdEnum.get(AllianceOfficer.class, request.officerGid), request.userId);
 
    }
    
    @RPCMethodAnnotation
    public RPCAllianceLiftOfficer.Response liftOfficer(RequestContext context, RPCAllianceLiftOfficer.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d must join an alliance", user.getId());
        AllianceMember member = AllianceService.instance.getAllianceMember(user.getAllianceId(), user.getId());
        Assertion.isTrue(member.getRank() == ConstantConfig.alliance_member_rank5, RPCErrorType.ErrorDataError, "user %d rank not enough in alliance", user.getId());
       AllianceService.instance.allianeMemberLiftOffice(member.getAllianceId(), request.userId);
       RPCAllianceLiftOfficer.Response resp = new RPCAllianceLiftOfficer.Response();
        resp.members = Lists.newArrayList();
        resp.members.add(ViewService.instance.createAllianceMemberView(request.userId));
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCGetAtUsers.Response getAtUsers(RequestContext context, RPCGetAtUsers.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d must join an alliance", user.getId());
        List<ViewUserSimple> list = Lists.newArrayList();
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(user.getAllianceId());
        if (request.groupId == null || request.groupId == 0) {
            for (AllianceMember member : members) {
                if (user.getId() == member.getUserId())
                    continue;
                ViewUserSimple vus = ViewService.instance.createSimpleUserInfoView(member.getUserId());
                if (vus != null) {
                    WorldUser worldUser = WorldUserManager.getInstance().getUserRead(member.getUserId());
                    vus.allianceRank = member.getRank();
                    vus.lastOnlineTime = (int) (Time.nowLong() / 1000 - worldUser.getLastSyncTime());
                    list.add(vus);
                }
            }
        } else {
            AllianceGroup group = AllianceGroupService.instance.findById(user.getAllianceId(), request.groupId);
            for (AllianceMember member : members) {
                if (group == null || !group.getMembers().contains(member.getUserId()))
                    continue;
                if (user.getId() == member.getUserId())
                    continue;
                ViewUserSimple vus = ViewService.instance.createSimpleUserInfoView(member.getUserId());
                if (vus != null) {
                    WorldUser worldUser = WorldUserManager.getInstance().getUserRead(member.getUserId());
                    vus.allianceRank = member.getRank();
                    vus.lastOnlineTime = (int) (Time.nowLong() / 1000 - worldUser.getLastSyncTime());
                    list.add(vus);
                }
            }
        }
        RPCGetAtUsers.Response resp = new RPCGetAtUsers.Response();
        resp.list = list;
        return resp;
    }
    
    
    @RPCMethodAnnotation
    public RPCQueryAllianceStageTask.Response queryAllianceStageTask(RequestContext context, RPCQueryAllianceStageTask.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d has no alliance", user.getId());
        List<AllianceStageTask> tasks = AllianceStageTaskService.instance.findCurrentGroupTask(user.getAllianceId());
        Assertion.isTrue(tasks.size() > 0, RPCErrorType.ErrorDataError, "alliance %d has no stage task", user.getAllianceId());

        boolean groupFinish = true;
        int groupId = 0;
        List<ViewStageTask> views = Lists.newArrayList();
        for (AllianceStageTask task : tasks) {
            AllianceStageTaskConf conf = ConfigManager.getInstance().getAllianceStageTaskConfMap().get(task.getTaskId());
            if(conf.getTaskType() == AllianceTaskType.createFlag){
                AllianceStageTaskService.instance.recordStageTask(user.getAllianceId(), AllianceTaskType.createFlag, 0);
            }
            ViewStageTask view = new ViewStageTask();
            view.taskId = task.getTaskId();
            view.current = Math.min(task.getCurrentValue(), task.getTargetValue());
            view.target = task.getTargetValue();
            view.status = 0;
            if (task.isComplete()) {
                view.status = 1;
            } else {
                groupFinish = false;
            }
            if (task.isTaskRewards()) {
                view.status = 2;
            }
            view.taskRewards = conf.getTaskRewards();
            view.processType = conf.getRequireType();
            view.targetGid = conf.getTargetGid();
            view.targetLevel = conf.getTargetLevel();
            views.add(view);

            groupId = task.getGroupId();
        }

        AllianceStageTaskService.instance.tryUpdateStageTaskFlag(user.getAllianceId());
        RPCQueryAllianceStageTask.Response resp = new RPCQueryAllianceStageTask.Response();
        resp.groupId = groupId;
        resp.tasks = views;
        resp.groupFinish = groupFinish;
        return resp;
    }
    
    
    @RPCMethodAnnotation
    public RPCRewardAllianceStageTask.Response rewardAllianceStageTaskReward(RequestContext context, RPCRewardAllianceStageTask.Request request) {
    	UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d has no alliance", user.getId());
        
        AllianceStageTaskConf conf = ConfigManager.getInstance().getAllianceStageTaskConfMap().get(request.taskId);
        
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "allianceStageTask %d Conf is null ", request.taskId);
        
        UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(user.getId());
        Set<Integer> tastCanRewards = userInfoExt.getAllianceStageTaskCanReward();
        Set<Integer> taskFinished = userInfoExt.getAllianceStageTaskFinished();
        
        Assertion.isTrue(tastCanRewards.contains(request.taskId), RPCErrorType.ErrorDataError, "user %d alliance stage task cant reward task: %d ", user.getId(), request.taskId);
        Assertion.isTrue(!taskFinished.contains(request.taskId), RPCErrorType.ErrorDataError, "user %d alliance stage task already reward task: %d ", user.getId(), request.taskId);
        
        List<Reward> rewards = conf.getTaskRewards();
        
        RewardService.getInstance().giveRewards(user, rewards);
        userInfoExt.addAllianceStageTaskFinished(request.taskId);
        
        AccountExtService.instance.update(userInfoExt);
        
        CommonResponse.getUpdate(user.getId()).allianceStageTaskFinished = new ArrayList<>(userInfoExt.getAllianceStageTaskFinished());
        
        RPCRewardAllianceStageTask.Response resp = new RPCRewardAllianceStageTask.Response();
        resp.rewards = rewards;
        return resp;
    }
    
    
    @RPCMethodAnnotation
    public RPCGetReparationNodeList.Response getReparationNodeList(RequestContext context, RPCGetReparationNodeList.Request request) {
    	UserInfo userInfo = context.getUser();
    	RPCGetReparationNodeList.Response response = new RPCGetReparationNodeList.Response();
    	if(userInfo.getAllianceId() <= 0){
            return response;
    	}
    	
    	AllianceReparation reparation = UserProtectService.instance.getLastAllianceReparation(userInfo.getId());
    	if(reparation == null){
            return response;
    	}
    	if(reparation.getState() == 1){
            return response;
    	}
    	List<Long> nodeIds = new ArrayList<Long>();
    	
    	List<ViewReparationNode> selectNodeIds = new ArrayList<ViewReparationNode>();
    	int allianceMemberCount = AllianceService.instance.getAllianceMemberIdList(userInfo.getAllianceId()).size();
    	if(allianceMemberCount > 1){
    	    //随机下限min(盟友数,6)  随机上限min(10,盟友数)
            int ranMin = Math.min(allianceMemberCount-1, 6);
            int ranMax = Math.min(10, allianceMemberCount-1);
            int ran = MathUtils.randomInt(ranMin, ranMax);
            
            for(long i:AllianceService.instance.getAllianceMemberIdList(userInfo.getAllianceId())){
                nodeIds.add(i);
            }
            Collections.shuffle(nodeIds);
            if(ran > nodeIds.size()){
                ran = nodeIds.size();
            }
            for(int i=0;i<ran;i++){
                ViewReparationNode node = new ViewReparationNode();
                WorldUser user = WorldUserManager.getInstance().getUserRead(nodeIds.get(i));
                if(user == null){
                    continue;
                }
                node.toX = MapNode.idToX(user.getCityNodeId());
                node.toY = MapNode.idToY(user.getCityNodeId());
                node.userId = user.getId();
                node.cityLevel = user.getCityLevel();
                node.systemIcon = user.getSystemIcon();
                node.customIcon = user.getCustomIcon();
                node.iconBox = user.getIconBox();
                node.name = user.getName();
                selectNodeIds.add(node);
            }
    	}
    	
    	AllianceBuildingInfo build = AllianceBuildingService.instance.getAllianceBuilding(userInfo.getAllianceId(), GlobalType.mapAllianceCity);
    	if(build != null && !build.isDemolished()){
    	    ViewReparationNode node = new ViewReparationNode();
    	    node.toX = MapNode.idToX(build.getNodeId());
            node.toY = MapNode.idToY(build.getNodeId());
            node.userId = -1L;
            node.cityLevel = -1;
            node.systemIcon = 0L;
            node.customIcon = 0L;
            node.iconBox = 0;
            node.name = "";
    		selectNodeIds.add(node);
    	}
    	response.reparations = Lists.newArrayList();
        for(ViewReparationNode node:selectNodeIds){
        	response.reparations.add(node);
        }
        reparation.setState(1);
        UserProtectService.instance.update(reparation);
        return response;
    }
    
    
    @RPCMethodAnnotation
    public RPCGetAlliancePopularityList.Response getAllianceMemberCurPopularityList(RequestContext context, RPCGetAlliancePopularityList.Request request) {
        Assertion.isTrue(request.allianceId != AllianceInfo.NO_ALLIANCE, RPCErrorType.ErrorDataError, "");

        WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(request.allianceId);
        if (alliance == null || !alliance.isLocalAlliance()) {
            ViewServerInfo serverInfo = SSOService.instance.findAllianceServer(request.allianceId);
            Assertion.isTrue(serverInfo.serverId != ConstantConfig.server_id, RPCErrorType.ErrorDataError, "alliance %d not exists", request.allianceId);
            return GSService.instance.tryForwardRequest(serverInfo.serverId, request, RPCGetAlliancePopularityList.Response.class);
        } else {
            UserInfo user = context.getUser();
            CommonResponse.getUpdate(user.getId()).seasonPopularityId = PopularityManager.instance.getSeasonId(Time.nowLong());
            CommonResponse.getUpdate(user.getId()).seasonPopularityEndTime = (int) (PopularityManager.instance.getSeasonEndTime() / Time.Second);
        	RPCGetAlliancePopularityList.Response response = new RPCGetAlliancePopularityList.Response();
            response.members = AllianceService.instance.getAllianePopularityViewList(user,request.allianceId,request.type);
            return response;
        }
    }
    
    @RPCMethodAnnotation
    public void setAllianceFlagIconBox(RequestContext context, RPCSetAllianceFlagIconBox.Request request) {
        UserInfo user = context.getUser();
        Assertion.isFalse(AllianceBossService.instance.allianceBossCanView(user.getAllianceId()), RPCErrorType.ErrorDataError, "userId:%d,allianceId:%d", user.getId(), user.getAllianceId());
        WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
        
        int allianceIconBoxBuffId = worldAlliance.getFlagBuffIconGid();
        int color = request.flagColor;
        int effect = request.flagEffect;
        Assertion.isTrue(allianceIconBoxBuffId > 0, RPCErrorType.ErrorDataError, "userId:%d,allianceId:%d dont have buff", user.getId(), user.getAllianceId());
        
        AlliancePopularityEffectConf conf = ConfigManager.getInstance().getAlliancePopularityEffectConfMap().get(allianceIconBoxBuffId);
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "userId:%d,allianceId:%d dont buffId :%d conf null", user.getId(), user.getAllianceId(),allianceIconBoxBuffId);
        Assertion.isTrue(conf.getPickColor().contains(color), RPCErrorType.ErrorDataError, "userId:%d,allianceId:%d color： %d not valid", user.getId(), user.getAllianceId(),color);
        Assertion.isTrue(conf.getPickEffect().contains(effect), RPCErrorType.ErrorDataError, "userId:%d,allianceId:%d effect： %d not valid", user.getId(), user.getAllianceId(),effect);
        
        AllianceMember member = AllianceService.instance.getAllianceMember(user.getAllianceId(), user.getId());
        Assertion.isTrue(member.getRank() >= ConstantConfig.alliance_member_rank4, RPCErrorType.ErrorDataError, "user %d rank not enough in alliance %d", user.getId(), user.getAllianceId());
        
        AllianceService.instance.setAllianceFlagIconBox(user.getAllianceId(), color, effect);

        if (request.needSync != null && request.needSync) {
            long viewportId = WorldUserManager.getInstance().getUserRead(user.getId()).getViewportNodeId();
            if (viewportId == -1)
                return;
            MapNode node = MapNodeManager.getInstance().getMapNodeRead(viewportId);
            Set<Long> watcherIds = Sets.newHashSet(WorldMapManager.instance.findWatchersWithNode(node));
            watcherIds.add(user.getId());
            CrossOptimizeManager.sendSyncMapDataViewPortMessage(watcherIds, viewportId);
        }
    }

}
