package com.camelgames.doomsdayserver.service.alliance;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameEnums.AllianceOfficer;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.StageTaskType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerProtocol;
import com.camelgames.doomsdayserver.bean.AllianceAIInviteLogInfo;
import com.camelgames.doomsdayserver.bean.AllianceBuildingInfo;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceLogItem;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.AllianceMemberRequest;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserDonateInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserPowerStatistic;
import com.camelgames.doomsdayserver.bean.chat.AllianceChat;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomInfo;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomPackageLog;
import com.camelgames.doomsdayserver.bean.vicecitywar.ViceCityPackageLog;
import com.camelgames.doomsdayserver.configs.AllianceRankConf;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarChatManager;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarService;
import com.camelgames.doomsdayserver.crossmine.CrossMineLocalService;
import com.camelgames.doomsdayserver.grouppurchasing.GroupPurchasingService;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceAppointmentOfficer;
import com.camelgames.doomsdayserver.raid.AllianceRaidService;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ClearExpireSummonMonsterEvent;
import com.camelgames.doomsdayserver.schedule.ClearExpireTreasureNodeEvent;
import com.camelgames.doomsdayserver.schedule.RefreshCrossMineAllianceEvent;
import com.camelgames.doomsdayserver.schedule.RefreshCrossMineUserBaseEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AlliBattleFlagService;
import com.camelgames.doomsdayserver.service.AlliBattleService;
import com.camelgames.doomsdayserver.service.AllianceAgendaService;
import com.camelgames.doomsdayserver.service.AllianceDailyBossService;
import com.camelgames.doomsdayserver.service.AllianceGroupService;
import com.camelgames.doomsdayserver.service.AllianceItemService;
import com.camelgames.doomsdayserver.service.AllianceStageTaskService;
import com.camelgames.doomsdayserver.service.AllianceTaxLogService;
import com.camelgames.doomsdayserver.service.ChatService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.GoldFarmerService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.PopularityService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.SSOService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.UserDonateLogService;
import com.camelgames.doomsdayserver.service.UserMarketDataService;
import com.camelgames.doomsdayserver.service.UserPrayerDonateLogService;
import com.camelgames.doomsdayserver.service.UserStageTaskService;
import com.camelgames.doomsdayserver.service.UserStatisticService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.WorshipService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceRechargeActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.AllianceTreasureActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.ValleyWarActivityManager;
import com.camelgames.doomsdayserver.service.citywar.ViceCityWarService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomWarService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomService;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.doomsdayserver.world.AllianceBattleManager;
import com.camelgames.doomsdayserver.world.AllianceMapNode;
import com.camelgames.doomsdayserver.world.AllianceRelationManager;
import com.camelgames.doomsdayserver.world.BadWordManager;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.doomsdayserver.world.TerritoryManager;
import com.camelgames.doomsdayserver.world.TowerManager;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.RamCache;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ServerUtility;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class AllianceService {
    public static AllianceService instance;
    GameStorageManager storageManager;
    RamCache cache;
    ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
    /**
     * 推荐联盟功能里面活跃联盟情况
     * 
     * key: 活跃联盟ID
     * 
     * value: true or false, 为false的会被删除
     */
    ConcurrentHashMap<Long, Boolean> activeAlliances = new ConcurrentHashMap<>();
    
    /**
     * 重启的时候符合活跃的玩家和联盟信息
     * 
     * key: userId
     * 
     * value: [allianceId, lastSyncTime(秒)]
     */
    ConcurrentHashMap<Long, long[]> initUserAllianceSyncMap = new ConcurrentHashMap<Long, long[]>();

    public AllianceService() {
        instance = this;
    }
    
    public void onBootStrap() {
        initUserAllianceSyncMap();
        refreshActiveAlliances();
        executor.scheduleAtFixedRate(new ScheduleEvent() {

            @Override
            public void exec() {
                refreshActiveAlliances();
            }
        }, 10, 10, TimeUnit.MINUTES);
    }
    
    public void create(AllianceInfo allianceInfo) {
        storageManager.create(allianceInfo);
    }

    public void create(AllianceMember allianceMember) {
        storageManager.create(allianceMember);

        long userId = allianceMember.getUserId();

        WorldUserManager.getInstance().refreshUser(userId);
        WorldAllianceManager.getInstance().refreshAlliance(allianceMember.getAllianceId());
        CommonResponse.getUpdate(userId).joinAllianceTime = allianceMember.getJoinTime();
        CommonResponse.getUpdate(userId).alliancePoint = AllianceService.instance.getAlliancePoint(userId);
    }

    public void delete(AllianceInfo allianceInfo) {
        storageManager.delete(allianceInfo);
        WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceWrite(allianceInfo.getId());
        alliance.delete();
    }

    public void delete(AllianceMember allianceMember) {
        storageManager.delete(allianceMember);

        long userId = allianceMember.getUserId();
        CommonResponse.updateUserSimpleView(userId);
        WorldUserManager.getInstance().refreshUser(userId);
        WorldAllianceManager.getInstance().refreshAlliance(allianceMember.getAllianceId());
        CommonResponse.getUpdate(userId).joinAllianceTime = 0;
        CommonResponse.getUpdate(userId).alliancePoint = 0;
    }

    public void update(AllianceInfo allianceInfo) {
        storageManager.update(allianceInfo);
        WorldAllianceManager.getInstance().refreshAlliance(allianceInfo.getId());
    }

    public void update(AllianceMember allianceMember) {
        storageManager.update(allianceMember);
        WorldUserManager.getInstance().refreshUser(allianceMember.getUserId());
    }

    public AllianceInfo getAllianceInfo(long allianceId) {
        if (allianceId == AllianceInfo.NO_ALLIANCE) {
            return null;
        } else {
            AllianceInfo allianceInfo = storageManager.getCross(AllianceInfo.class, allianceId);
            if (allianceInfo != null) {
                allianceInfo.setFromServerId(GameStorageManager.getInstance().getAllianceServerId(allianceId));
            }
            return allianceInfo;
        }
    }

    public void checkAllianceFullName(long userId, String name) {
        BadWordManager.instance.checkInvalidName(userId, name);
        Assertion.isTrue(AllianceService.instance.checkAllianceNameValid(name), RPCErrorType.ErrorAllianceNameInValid, "alliance name invalid", name);
        Assertion.isTrue(name != null && AllianceService.instance.checkAllianceNameExists(name), RPCErrorType.ErrorAllianceNameExists, "alliance name exist", name);
        Assertion.isTrue(ServerUtility.checkInvalidChar(name), RPCErrorType.ErrorAllianceNameInValid, "alliance name invalid", name);

    }

    public void checkAllianceShortName(long userId, String shortName) {
        Assertion.isTrue(AllianceService.instance.checkAllianceShortNameValid(shortName), RPCErrorType.ErrorAllianceShortNameInvalid, "alliance shortname invalid", shortName);
        Assertion.isTrue(shortName != null && AllianceService.instance.checkAllianceShortNameExists(shortName), RPCErrorType.ErrorAllianceShortNameExists, "alliance shortname exist", shortName);
        Assertion.isTrue(ServerUtility.checkInvalidChar(shortName), RPCErrorType.ErrorAllianceShortNameInvalid, "alliance shortname invalid", shortName);
    }

    public boolean checkAllianceNameValid(String name) {
        return name != null && name.length() >= 3 && name.length() <= 16;
    }

    public boolean checkAllianceNameExists(String name) {
        List<AllianceInfo> alliances = storageManager.getMysqlStorageProvider().getDbTool().findBy(AllianceInfo.class, new String[] { "name" }, new Object[] { name });
        return (alliances == null || alliances.size() == 0);
    }

    public boolean checkAllianceShortNameValid(String shortName) {
        return shortName != null && shortName.length() == 3;
    }

    public boolean checkAllianceShortNameExists(String shortName) {
        List<AllianceInfo> alliances = storageManager.getMysqlStorageProvider().getDbTool().findBy(AllianceInfo.class, new String[] { "short_name" }, new Object[] { shortName });
        return (alliances == null || alliances.size() == 0);
    }

    public List<AllianceMember> getAllianceMembers(long allianceId) {
        List<AllianceMember> members = storageManager.query(AllianceMember.class, allianceId);
        List<AllianceMember> ret = new ArrayList<AllianceMember>();
        int serverId = GameStorageManager.getInstance().getAllianceServerId(allianceId);
        for (AllianceMember member : members) {
            if (serverId == ConstantConfig.server_id || WorldUserManager.getInstance().getUserRead(member.getUserId()) != null) {
                ret.add(member);
            }
        }
        return ret;
    }

    public Set<Long> getAllianceMemberIdList(long allianceId) {
        Set<Long> set = Sets.newHashSet();
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
        for (AllianceMember member : members)
            set.add(member.getUserId());
        return set;
    }

    public AllianceMember getAllianceMember(long allianceId, long userId) {
        AllianceMember result = storageManager.get(AllianceMember.class, userId, null);
        if (result == null || result.getAllianceId() != allianceId) {
            return null;
        }
        return result;
    }
    
    public int getJoinAllianceTime(long userId) {
        int time = 0;

        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
        if (worldUser != null && worldUser.hasAlliance()) {
            AllianceMember member = getAllianceMember(worldUser.getAllianceId(), userId);
            if (member != null) {
                return member.getJoinTime();
            }
        }

        return time;
    }

    public int getAllianceMemberRank(long allianceId, long userId) {
        AllianceMember ret = getAllianceMember(allianceId, userId);
        if (ret == null) {
            return 0;
        } else {
            return ret.getRank();
        }
    }

    public boolean isAllianceLeader(long userId) {
        UserInfo userInfo = AccountService.instance.getUserInfo(userId);
        AllianceMember ret = getAllianceMember(userInfo.getAllianceId(), userId);
        return ret != null && ret.getRank() >= ConstantConfig.alliance_member_rank4;
    }

    /**
     * 检查使用黄金执行灭火的主城等级条件
     * @param user
     * @return 返回true，可以灭火
     */
    public boolean isCanOutfireByMainCiryLevel(UserInfo user) {
        int mainCityLevel = CityService.instance.getCityLevel(user.getId());
        return mainCityLevel >= ConfUtil.getDataLevel(GlobalConf.instance.getUseMojoOutfireMainCityLevelMin());

    }

    /**
     * 检查使用黄金执行灭火入盟天数条件
     * @param user
     * @return
     */
    public boolean isCanOutfireByJoinTime(UserInfo user) {
        AllianceMember allianceMember = instance.getAllianceMember(user.getAllianceId(), user.getId());
        if (allianceMember == null) {
            return false;
        }
        long joinIntervalSeconds = Time.nowInt() - allianceMember.getJoinTime();
        long needInterval = TimeUnit.DAYS.toSeconds(GlobalConf.instance.getUseMojoOutfireJoinAllianceDaysMin());

        return joinIntervalSeconds >= needInterval;

    }

    public boolean isAllianceChief(long userId) {
        UserInfo userInfo = AccountService.instance.getUserInfo(userId);
        AllianceMember ret = getAllianceMember(userInfo.getAllianceId(), userId);
        return ret != null && ret.getRank() == ConstantConfig.alliance_member_rank5;
    }

    public boolean isAllianceManager(long userId) {
        UserInfo userInfo = AccountService.instance.getUserInfo(userId);
        AllianceMember ret = getAllianceMember(userInfo.getAllianceId(), userId);
        return ret != null && ret.getRank() >= ConstantConfig.alliance_member_rank3;
    }

    public AllianceMember getAllianceChief(long allianceId) {
        List<AllianceMember> members = getAllianceMembers(allianceId);
        for (AllianceMember member : members) {
            if (member.getRank() == ConstantConfig.alliance_member_rank5) {
                return member;
            }
        }
        return null;
    }

    public AllianceInfo createAlliance(UserInfo user, String name, String shortName, String announcement, String allianceFlag) {
        RewardService.getInstance().pay(user, GlobalType.mojo.id(), GlobalConf.instance.getCreateAllianceCost());
        long allianceId = SSOService.instance.createAlliance(shortName);
        AllianceInfo allianceInfo = new AllianceInfo();
        allianceInfo.setId(allianceId);
        allianceInfo.setName(name);
        announcement = BadWordManager.instance.removeInvalidWords(user.getId(), announcement);
        allianceInfo.setAnnouncement(announcement);
        allianceInfo.setShortName(shortName);
        allianceInfo.setLanguage(user.getLanguage());
        allianceInfo.setScore(0);
        allianceInfo.setNeedVerify(false);
        allianceInfo.setCreateTime(Time.nowInt());
        allianceInfo.setFlag(allianceFlag == null || allianceFlag.isEmpty() ? GlobalConf.instance.getInitAllianceFlag() : allianceFlag);
        if (SystemConfigService.instance.getServerMergeTime() > 0) {
            allianceInfo.setFlagInitTime(SystemConfigService.instance.getServerMergeTime());
        }
        create(allianceInfo);
        

        addAllianceMemLog(user.getId(), allianceInfo.getId(), "create_alli");

        joinAlliance(user.getId(), allianceInfo.getId(), null);

        WorldAllianceManager.getInstance().getAllianceLogger(allianceInfo.getId()).addAllianceCreateEvent(user.getId());
        
        WorldAllianceManager.getInstance().refreshAlliance(allianceInfo.getId());
        RankingManager.instance.refreshAllAllianceRanks(allianceInfo.getId());
        AllianceStageTaskService.instance.initAllStageTasks(allianceInfo.getId());

        return allianceInfo;
    }

    public void joinAlliance(long userId, long allianceId, String leader) {
        
        Assertion.isFalse(LegendWarService.instance.isAllianceJoinWar(allianceId), RPCErrorType.ErrorLegendWarLimit, "alliance %d is join legend war", allianceId);
        Assertion.isFalse(LegendWarService.instance.isUserJoinWar(userId), RPCErrorType.ErrorLegendWarLimit, "user %d is join legend war", userId);
        Assertion.isFalse(SurvivalWarService.instance.isUserJoinWar(userId), RPCErrorType.ErrorLegendWarLimit, "user %d is join survial war", userId);
        AllianceInfo allianceInfo = this.getAllianceInfo(allianceId);
        UserInfo userInfo = AccountService.instance.getUserInfo(userId);

        Assertion.notNull(allianceInfo, RPCErrorType.ErrorDataError, "alliance %d not exists", allianceId);
        Assertion.isFalse(AllianceService.instance.isAllianceMemberFull(allianceId), RPCErrorType.ErrorAllianceMaxNum, "alliance %d is full ", allianceId);
        Assertion.isFalse(userInfo.hasAlliance(), RPCErrorType.ErrorUserAlreadyHasAlliance, "user %d has already join an alliance", userInfo.getId());

        checkAlliUserSameSvr(userId, allianceId);

        Assertion.isFalse(WorldUserManager.getInstance().hasBattleTroop(userId), RPCErrorType.ErrorCanNotJoinOrCreateAllianceInBattle, "user %d has battle troop, can't join alliance", userId);
        // 加盟前先进行联盟寻宝的加盟状态判断
        AllianceTreasureActivityManager.instance.boundUserToAlliance(userId, allianceId);
        
        int rank = ConstantConfig.alliance_member_rank1;
        if (getAllianceMembers(allianceId).isEmpty()) {
            rank = ConstantConfig.alliance_member_rank5;
        }
        // 先更新cd, 后边会根据cd刷新声望
        PopularityService.instance.joinAlliance(userId, Time.nowInt());

        AllianceMember member = new AllianceMember();
        member.setRank(rank);
        member.setAllianceId(allianceInfo.getId());
        member.setUserId(userId);
        member.setJoinTime(Time.nowInt());
        create(member);
        userInfo.setAllianceId(allianceInfo.getId());
        AccountService.instance.update(userInfo);
        
        this.handleAIInvite(userId, allianceId);
        
        TowerManager.instance.joinAlliance(userId, allianceId);
        UserDonateLogService.instance.joinAlliance(allianceId, userId);
        UserPrayerDonateLogService.instance.joinAlliance(allianceId, userId);

        AllianceChat chatMsg = ChatService.instance.addAllianceJoinMessage(userInfo, allianceId);
        ChatService.instance.pushAllianceChatToAlliance(chatMsg);

        CommonResponse.updateUserSimpleView(member.getUserId());
        MapNodeManager.getInstance().syncCityNodeView(userInfo);
        AllianceMemberRequest request = AllianceRequestService.instance.getAllianceMemberRequest(allianceId, userId);
        if (request != null) {
            AllianceRequestService.instance.delete(request);
        }
        WorldAllianceManager.getInstance().getAllianceLogger(allianceId).addAllianceJoinEvent(userId, leader);

        MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(userInfo.getCityNodeId());
        AllianceBattleManager.getInstance().refresh(mapNode);

        Mails.sendJoinOrCreateAllianceMail(userId, allianceId);

        // 联盟boss战的数据同步
        AllianceBossService.instance.syncAllianceBossView(CommonResponse.getUpdate(userId), userInfo);
        AllianceBattleManager.getInstance().joinAlliance(userId);
        AlliBattleFlagService.instance.joinAlliance(userId, allianceId);

        AlliBattleService.instance.joinAlliance(userId, allianceId);
        AllianceRaidService.instance.joinAlliance(userId, allianceId);
        CrossKingdomWarChatManager.instance.joinAlliance(userId, allianceId);
        AllianceTaskService.instance.joinAlliance(userId, allianceId);
        AllianceMissionService.instance.updateTipForUser(userId, allianceId);
        UserMarketDataService.getInstance().setJoinAlliance(userId);
        UserStageTaskService.instance.recordStageTask(userId, StageTaskType.JoinAlliance, 0);
//        UserTaskService.instance.recordJoinAlliance(userId, StageTaskType.JoinAlliance,StageTaskType.JoinAlliance.id(),1);
        CommonResponse.getUpdate(userId).allianceTechLevel = AllianceTechService.instance.getAllianceTechTotalLevel(allianceId);
        CommonResponse.getUpdate(userId).buildAlliFlagTimeLeft = getBuildAlliFlagTimeLeft(allianceId);
        CommonResponse.getUpdate(userId).allianceRechargeOpen = AllianceRechargeActivityManager.instance.activityOpenState(allianceId);
        CommonResponse.getUpdate(userId).announcementNextTime = AllianceService.instance.getNextAnnouncementTime(userId);
        
        AllianceDailyBossService.instance.changeAlliance(userId, allianceId);
        addAllianceMemLog(userId, allianceId, "join_alli");
        refreshMemberEffects(userId, allianceId);
        ViewService.instance.fillAllianceMoveCityCenterInfo(CommonResponse.getUpdate(userId), allianceId);
        GoldFarmerService.instance.logAlli(userInfo, allianceInfo, true);
        AllianceStageTaskService.instance.tryUpdateStageTaskFlag(allianceId);
        AllianceStageTaskService.instance.tryUpdateStageTaskCanReward(allianceId, userId);
        GroupPurchasingService.instance.bindAlliance(userId);
        if (CrossMineLocalService.instance.checkFarmCrossMineCityLevel(userId)) {
            ScheduleEventManager.instance.submit(new RefreshCrossMineUserBaseEvent(userId));
            CrossMineLocalService.instance.addUpdateAlliance(allianceId);
            ScheduleEventManager.instance.submit(new RefreshCrossMineAllianceEvent(allianceId));
        }
        List<ActivityExhibitionItem> actExhibitionList = new ArrayList<ActivityExhibitionItem>();

        List<ActivityExhibitionItem> items = ValleyWarActivityManager.instance.getValidActivityExhibitionItems(userId);
        if (items != null && items.size() > 0) {
            actExhibitionList.addAll(items);
        }
        if (actExhibitionList.size() > 0) {
            for (ActivityExhibitionItem item : items) {
                CommonResponse.addUpdateView(userId, item);
            }
        }
        CommonResponse.getUpdate(userId).topAllianceAgenda = AllianceAgendaService.instance.getTopAllianceAgenda(userInfo);
//        DecorateChrisTreeService.instance.refreshAllianceScore(allianceId);
    }

    private void handleAIInvite(long userId, long allianceId){
        int inviteTime = 0;
        AllianceAIInviteLogInfo aiInviteLogInfo = null;
        List<AllianceAIInviteLogInfo> infos = storageManager.query(AllianceAIInviteLogInfo.class, allianceId);
        for(AllianceAIInviteLogInfo info : infos){
            if(info.getInviteTime() > inviteTime){
                aiInviteLogInfo = info;
            }
        }
        boolean update = false;
        if(aiInviteLogInfo != null){
            if(aiInviteLogInfo.getLanguageInvites().contains(userId)){
                aiInviteLogInfo.getLanguageJoins().add(userId);
                update = true;
            }
            if(aiInviteLogInfo.getOtherInvites().contains(userId)){
                aiInviteLogInfo.getOtherJoins().add(userId);
                update = true;
            }
        }
        if(update){
            storageManager.update(aiInviteLogInfo);
        }
    }
    
    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public AllianceInfo getMapNodeAlliance(MapNode node) {
        if (node.isAllianceNode()) {
            return getAllianceInfo(((AllianceMapNode) node).getAllianceId());
        } else {
            if (node.getUserId() == UserInfo.NO_USER || node.getUserId() == UserInfo.NPC_USER) {
                return null;
            } else {
                return getAllianceInfo(AccountService.instance.getUserInfo(node.getUserId()).getAllianceId());
            }
        }
    }

    public AllianceInfo getAllianceInfo(UserInfo userInfo) {
        if (userInfo.hasAlliance()) {
            return this.getAllianceInfo(userInfo.getAllianceId());
        } else {
            return null;
        }
    }

    public AllianceLogger getAllianceLogger(long allianceId) {
        WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
        if (alliance == null) {
            return null;
        } else {
            AllianceLogger allianceLogger = alliance.getAllianceLogger();
            return allianceLogger;
        }
    }

    public void create(AllianceLogItem logItem) {
        storageManager.create(logItem);
        if (AllianceLogItem.AutoShareTypes.contains(logItem.getType())) {
            AllianceChat chatMsg = ChatService.instance.addAllianceLog(logItem);
            ChatService.instance.pushAllianceChatToAlliance(chatMsg);
        }
    }

    public void deleteAllianceLogItem(long id) {
        AllianceLogItem logItem = new AllianceLogItem();
        logItem.setId(id);
        storageManager.getMysqlStorageProvider().getDbTool().delete(logItem);
    }

    public AllianceLogItem getAllianceLogItem(long allianceId, long id) {
        String cacheKey = AllianceLogItem.getCacheKey(allianceId, id);
        AllianceLogItem item = (AllianceLogItem) cache.get(cacheKey);
        if (item == null) {
            item = storageManager.getDbToolByAllianceId(allianceId).get(AllianceLogItem.class, id);
            cache.set(cacheKey, item);
        }
        return item;
    }

    public long getAlliancePower(long id) {
        List<AllianceMember> members = this.getAllianceMembers(id);
        long power = 0;
        for (AllianceMember member : members) {
            WorldUser user = WorldUserManager.getInstance().getUserRead(member.getUserId());
            int userPower = user.getPower();
            power += userPower;
        }
        return power;
    }
    
    public long getAlliancePower(long id,boolean activityUser) {
        List<AllianceMember> members = this.getAllianceMembers(id);
        long power = 0;
        for (AllianceMember member : members) {
        	UserInfo userInfo = AccountService.instance.getUserInfo(member.getUserId());
        	if(userInfo == null || userInfo.isDeadAccount()) {
        		continue;
        	}
            WorldUser user = WorldUserManager.getInstance().getUserRead(member.getUserId());
            int userPower = user.getPower();
            power += userPower;
        }
        return power;
    }

    public long getAllianceKillCount(long id) {
        List<AllianceMember> members = this.getAllianceMembers(id);
        long killCount = 0;
        for (AllianceMember member : members) {
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(member.getUserId());
            killCount += worldUser.getKillCount();
        }
        return killCount;
    }

    @SuppressWarnings("unchecked")
    public List<Long> searchAllianceIdList(String sql) {
        JdbcDBTool dbTool = storageManager.getMysqlStorageProvider().getDbTool();
        List<Long> ids = dbTool.getJdbcTemplate().queryForList(sql, Long.class);
        return ids;
    }

    public void leaveAlliance(AllianceMember member) {
        UserInfo userInfo = AccountService.instance.getUserInfo(member.getUserId());
        long oldAllianceId = userInfo.getAllianceId();

        CrossKingdomWarService.instance.checkAllianceOpLimitInWarTime(oldAllianceId);
        SpaceWarService.instance.checkAllianceOpLimitInWarTime(oldAllianceId);

        List<TroopInfo> troops = TroopService.instance.getTroopInfoList(userInfo.getId());
        for (TroopInfo troop : troops) {
            if (troop.getStatus() == TroopStatus.battle || troop.getStatus() == TroopStatus.waitingAttack) {
                throw RPCExceptions.error(RPCErrorType.ErrorCanNotLevelAllianceInBattle);
            }
            if (!TroopService.instance.isWithdraw(troop)) {
                MarchType marchType = troop.getMarchType();
                if (marchType == MarchType.rally) {
                    AllianceRallyService.instance.dismissRally(userInfo, troop.getId());
                } else if (marchType == MarchType.joinRally) {
                    TroopService.instance.withdraw(troop);
                }
            }
        }
        AllianceInfo oldAlliance = this.getAllianceInfo(oldAllianceId);
        AllianceHelpService.instance.removeAllUserAllianceHelpRequest(userInfo);
        userInfo.setAllianceId(AllianceInfo.NO_ALLIANCE);
        AccountService.instance.update(userInfo);
        AllianceService.instance.delete(member);
        AllianceSkillService.instance.leaveAlliance(userInfo);
        TroopService.instance.recallTroopsWhenLeaveAlliance(oldAllianceId, userInfo.getId());
        if (MapNodeManager.getInstance().isCityNode(userInfo.getId(), userInfo.getCityNodeId())) {
            TroopService.instance.deportacionTroopsWhenLeaveAlliance(userInfo);
        }
        MapNodeManager.getInstance().syncCityNodeView(userInfo);
        AllianceBossService.instance.leaveAlliance(userInfo, oldAllianceId);
        CommonResponse.getUpdate(member.getUserId()).allianceBuildingBurnNum = 0;
        TowerManager.instance.leaveAlliance(userInfo.getId(), oldAllianceId);

        AllianceBattleManager.getInstance().removeAllianceBattleWithNode(oldAllianceId, userInfo.getCityNodeId());

        CommonResponse.getUpdate(member.getUserId()).allianceRelations = Lists.newArrayList();

        AllianceBattleManager.getInstance().leaveAlliance(userInfo.getId(), oldAllianceId);
        AlliBattleFlagService.instance.leaveAlliance(userInfo.getId(), oldAllianceId);
        AlliBattleService.instance.leaveAlliance(userInfo.getId(), oldAllianceId);
        AllianceRaidService.instance.leaveAlliance(userInfo.getId(), oldAllianceId);
        AllianceTaskService.instance.leaveAlliance(userInfo.getId());
        AllianceMissionService.instance.updateTipForUser(userInfo.getId(), AllianceInfo.NO_ALLIANCE);
        CrossKingdomWarChatManager.instance.leaveAlliance(userInfo.getId(), oldAllianceId);
        CommonResponse.getUpdate(userInfo.getId()).allianceTechLevel = AllianceTechService.instance.getAllianceTechTotalLevel(AllianceInfo.NO_ALLIANCE);
        CommonResponse.getUpdate(userInfo.getId()).alliShopTarget = 0;
        CommonResponse.getUpdate(userInfo.getId()).buildAlliFlagTimeLeft = 0;

        AllianceDailyBossService.instance.changeAlliance(userInfo.getId(), 0);
        addAllianceMemLog(userInfo.getId(), oldAllianceId, "leave_alli");
        ViewService.instance.fillAllianceMoveCityCenterInfo(CommonResponse.getUpdate(userInfo.getId()), AllianceInfo.NO_ALLIANCE);
        GoldFarmerService.instance.logAlli(userInfo, oldAlliance, false);
        CommonResponse.getUpdate(member.getUserId()).allianceStageTaskFlag = new ArrayList<Integer>();
        AllianceStageTaskService.instance.leaveAlliance(userInfo.getId());
        AllianceBuffService.instance.leaveAlliance(userInfo);
        ThreeKingdomService.instance.quitAlliance(userInfo.getId(), oldAllianceId);
        PopularityService.instance.leaveAlliance(userInfo.getId(), oldAllianceId);

        long userId = member.getUserId();
        if (CrossMineLocalService.instance.checkFarmCrossMineCityLevel(userId)) {
            ScheduleEventManager.instance.submit(new RefreshCrossMineUserBaseEvent(userId));
        }
        
//        DecorateChrisTreeService.instance.refreshAllianceScore(oldAllianceId);

    }

    public void dismissAlliance(long allianceId) {
        AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(allianceId);

        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceInfo.getId());
        for (AllianceMember member : members) {
            AllianceService.instance.leaveAlliance(member);
            WorldAllianceManager.getInstance().getAllianceLogger(member.getAllianceId()).addMemberQuitEvent(member.getUserId());
        }

        List<AllianceBuildingInfo> buildings = AllianceBuildingService.instance.getAllianceBuildings(allianceId);
        for (AllianceBuildingInfo building : buildings) {
            AllianceBuildingService.instance.destory(building, false);
            AllianceBuildingService.instance.addAllianceFlagLog(building, 0, "dismiss_alli");
        }
        // 清alliancelog, alliancerequest
        // TODO 清理邮件

        WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceWrite(allianceId);
        worldAlliance.delete();

        RankingManager.instance.removeAllianceRanks(allianceId);
        AllianceRelationService.instance.dismissAlliance(allianceId);
        AllianceItemService.instance.dismissAlliance(allianceId);
        AllianceTaxLogService.instance.dismissAlliance(allianceId);
        WorshipService.instance.dismissAlliance(allianceId);
        AllianceRelationService.instance.dismissAlliance(allianceId);
        UserDonateLogService.instance.dismissAlliance(allianceId);
        KingdomWarService.instance.dismissAlliance(allianceId);
        AllianceBossService.instance.dismissAlliance(allianceId);
        AllianceDailyBossService.instance.dismissAlliance(allianceId);
        ViceCityWarService.instance.dismissAlliance(allianceId);
        this.delete(allianceInfo);

        for (AllianceMember member : members) {
            CommonResponse.getUpdate(member.getUserId()).allianceBuildingBurnNum = 0;
            CommonResponse.getUpdate(member.getUserId()).groups = Lists.newArrayList();
        }

        TowerManager.instance.dismissAlliance(allianceId);
        AllianceRelationManager.instance.dismissAlliance(allianceId);
        AllianceGroupService.instance.dismissAlliance(allianceId);
        AlliBattleService.instance.dismissAlliance(allianceId);
        ThreeKingdomService.instance.dismissAlliance(allianceId);
        ScheduleEventManager.instance.submit(new ClearExpireSummonMonsterEvent(allianceId));
        ScheduleEventManager.instance.submit(new ClearExpireTreasureNodeEvent(allianceId));
    }

    public void setRank(long userId, int rank, String descLog) {
        UserInfo userInfo = AccountService.instance.getUserInfo(userId);
        if (!userInfo.hasAlliance()) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        AllianceMember targetMember = AllianceService.instance.getAllianceMember(userInfo.getAllianceId(), userInfo.getId());
        targetMember.setRank(rank);
        AllianceService.instance.update(targetMember);
        CommonResponse.updateUserSimpleView(userId);

        addChangeRankLog(userInfo.getAllianceId(), userInfo.getId(), rank, descLog);
        if (rank == ConstantConfig.alliance_member_rank5) {
            AllianceBuildingInfo allianceCity = AllianceBuildingService.instance.getAllianceBuilding(userInfo.getAllianceId(), GlobalType.mapAllianceCity);
            if (allianceCity == null || allianceCity.isDemolished()) {
                this.refreshAllianceMoveCityCenterInfo(userInfo.getAllianceId());
            }
        }
    }

    public RamCache getCache() {
        return cache;
    }

    public void setCache(RamCache cache) {
        this.cache = cache;
    }

    public void setAllianceFlag(UserInfo user, String flag) {
        Assertion.isFalse(StringUtil.isNullOrTrimEmpty(flag), RPCErrorType.ErrorDataError, "alliance flag should not be null");

        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user not join an alliance");
        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(user.getAllianceId());
        AllianceMember member = AllianceService.instance.getAllianceMember(user.getAllianceId(), user.getId());
        Assertion.isTrue(member.getRank() >= ConstantConfig.alliance_member_rank4, RPCErrorType.ErrorDataError, "user authority not enough");
        Assertion.isFalse(AllianceBossService.instance.allianceBossCanView(user.getAllianceId()), RPCErrorType.ErrorDataError, "user:%d,allianceId:%d", user.getId(), user.getAllianceId());

        alliance.setFlag(flag);
        alliance.setCustomFlag(AllianceInfo.NoCustomFlag);
        alliance.setCustomFlagEffect(AllianceInfo.NoCustomFlagEffect);

        AllianceService.instance.update(alliance);

        WorldAllianceManager.getInstance().refreshAlliance(user.getAllianceId());

        CommonResponse.updateUserSimpleView(user.getId());

        KingdomWarService.instance.tryBroadcastWarStatus(user.getAllianceId());
    }

    public void create(UserDonateInfo t) {
        this.storageManager.create(t);
    }

    public void delete(UserDonateInfo t) {
        this.storageManager.delete(t);
    }

    public void update(UserDonateInfo t) {
        this.storageManager.update(t);
        CommonResponse.getUpdate(t.getUserId()).allianceScore = t.getScore();

    }

    public UserDonateInfo getUserDonate(long userId) {
        UserDonateInfo donateInfo = this.storageManager.getCross(UserDonateInfo.class, userId);
        if (donateInfo == null) {
            donateInfo = new UserDonateInfo();
            donateInfo.setUserId(userId);
            donateInfo.setResTimes(GlobalConf.instance.getAllianceDonateTimes());
            donateInfo.setResRefreshTime(Time.nowInt());
            donateInfo.setMojoTimes(GlobalConf.instance.getAllianceDonateTimes());
            donateInfo.setMojoRefreshTime(Time.nowInt());
            donateInfo.setScore(0);
            create(donateInfo);
        }
        return donateInfo;
    }

    public int getAllianceMemberMaxCount(long allianceId) {
        int initCount = GlobalConf.instance.getAllianceInitMemberCount();
        int techCount = AllianceTechService.instance.getTechEffectValue(allianceId, TechEffectType.allianceMemberLimit);
        Map<Integer, Integer> allianceBuildingEffectMap = AllianceBuildingService.instance.getEffect(allianceId);
        Integer allianceBuildingCount = allianceBuildingEffectMap.get(TechEffectType.allianceMemberLimit.getId());
        if (allianceBuildingCount != null) {
            techCount += allianceBuildingCount;
        }
        return initCount + techCount;
    }
    
    public Map<Integer, Integer> getAllianceMemberMaxCountMap(long allianceId) {
        Map<Integer, Integer> map = Maps.newHashMap();
        int initCount = GlobalConf.instance.getAllianceInitMemberCount();
        int techCount = AllianceTechService.instance.getTechEffectValue(allianceId, TechEffectType.allianceMemberLimit);

        map.put(ConstantConfig.alliance_member_rank5, 1);

        int cityLevel = 0;
        AllianceBuildingInfo mainCity = AllianceBuildingService.instance.getAllianceBuilding(allianceId, GlobalType.mapAllianceCity);
        cityLevel = mainCity == null ? 0:mainCity.getLevel();

        AllianceRankConf conf = ConfigManager.getInstance().getAllianceRankConfMap().get(cityLevel);
        map.put(ConstantConfig.alliance_member_rank4, conf.getR4());
        map.put(ConstantConfig.alliance_member_rank3, conf.getR3());
        map.put(ConstantConfig.alliance_member_rank2, conf.getR2());
        map.put(ConstantConfig.alliance_member_rank1, initCount + techCount - 1 - conf.getR4() - conf.getR3() - conf.getR2());
        return map;
    }

    public Map<Integer, Integer> getAllianceMemberCountMap(long allianceId) {
        Map<Integer, Integer> map = Maps.newHashMap();
        for (int rank = ConstantConfig.alliance_member_rank1; rank <= ConstantConfig.alliance_member_rank5; rank++) {
            map.put(rank, 0);
        }
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
        for (AllianceMember member : members) {
            int newCount = map.get(member.getRank()) + 1;
            map.put(member.getRank(), newCount);
        }
        return map;
    }

    public boolean isAllianceMemberFull(long allianceId, int rank) {
        List<AllianceMember> members = this.getAllianceMembers(allianceId);
        int current = 0;
        for (AllianceMember member : members) {
            if (member.getRank() == rank)
                current += 1;
        }

        int max = getAllianceMemberMaxCountMap(allianceId).get(rank);
        return current >= max;
    }

    public boolean isAllianceMemberFull(long allianceId) {
        int current = this.getAllianceMembers(allianceId).size();
        int max = this.getAllianceMemberMaxCount(allianceId);
        return current >= max;
    }

    public int changeAlliancePoint(long allianceId, int score) {
        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(allianceId);
        int curScore = alliance.getScore() + score;
        Assertion.isTrue(curScore >= 0, RPCErrorType.ErrorNoMoreSource, "alliance %d score not enough", allianceId);
        alliance.setScore(curScore);
        AllianceService.instance.update(alliance);

        // 通知联盟所有成员联盟积分发生变化
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
        for (AllianceMember member : members) {
            CommonResponse.getUpdate(member.getUserId()).alliancePoint = alliance.getScore();
        }

        return alliance.getScore();
    }

    public int getAlliancePoint(long userId) {
        int alliancePoint = 0;
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
        if (worldUser != null && worldUser.hasAlliance()) {
            AllianceInfo alliance = AllianceService.instance.getAllianceInfo(worldUser.getAllianceId());
            if (alliance != null) {
                alliancePoint = alliance.getScore();
            }
        }
        return alliancePoint;
    }

    public void addFarmTax(long allianceId, WorldUser worldUser, int gid, int tax) {
        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(allianceId);
        alliance.setTaxByGidCount(gid, tax);
        AllianceService.instance.update(alliance);

        AllianceTaxLogService.instance.addTaxLog(allianceId, worldUser, gid, tax);
    }

    public int getTaxRatePercent(long allianceId) {
        return GlobalConf.instance.getInitTaxRate() + AllianceTechService.instance.getTechEffectValue(allianceId, TechEffectType.taxScoreRatio);
    }

    public long getTaxRatePercent(long allianceId, long targetAllianceId) {
        int taxRate = 0;
        if (targetAllianceId != allianceId) {
            taxRate = AllianceService.instance.getTaxRatePercent(targetAllianceId);
            if (AllianceRelationManager.instance.isFamilyAlliance(targetAllianceId, allianceId)) {
                taxRate = 0;
            }
        }
        return (long) taxRate;
    }

    public Map<Long, Float> getAllianceTaxRateByNodeId(long nodeId, long allianceId) {
        Map<Long, Float> map = Maps.newHashMap();
        Set<Long> allianceIds = Sets.newHashSet(TerritoryManager.instance.getAllianceIdsOfMapNode(nodeId, false));
        for (long targetAllianceId : allianceIds) {
            float tax = getTaxRatePercent(allianceId, targetAllianceId) * 0.001f;
            if (tax > 0)
                map.put(targetAllianceId, tax);
        }
        return map;
    }

    /**
     * 联盟仓库, 联盟领地, 各个阶段的成员领取比例
     */
    public Map<Integer, Float> getAllianceRewardCoefficientMap(List<AllianceMember> members) {
        Map<Integer, Float> result = Maps.newHashMap();

        Map<Integer, Integer> map = Maps.newHashMap();
        for (int rank = ConstantConfig.alliance_member_rank1; rank <= ConstantConfig.alliance_member_rank5; rank++) {
            map.put(rank, 0);
        }

        for (AllianceMember member : members) {
            int newCount = map.get(member.getRank()) + 1;
            map.put(member.getRank(), newCount);
        }

        float total = 0;
        for (int rank = ConstantConfig.alliance_member_rank1; rank <= ConstantConfig.alliance_member_rank5; rank++) {
            total += map.get(rank) * GlobalConf.instance.getAllianceTerritoryRankCoefficient().get(ConstantConfig.alliance_member_rank5 - rank);
        }

        for (int rank = ConstantConfig.alliance_member_rank1; rank <= ConstantConfig.alliance_member_rank5; rank++) {
            result.put(rank, GlobalConf.instance.getAllianceTerritoryRankCoefficient().get(ConstantConfig.alliance_member_rank5 - rank) / total);
        }
        return result;
    }

    public List<ViewUserSimple> getAllianeMemberViewList(UserInfo user,long allianceId) {
        List<ViewUserSimple> list = Lists.newArrayList();
        KingdomInfo kingdomInfo = KingdomService.instance.findCurrentKingdomInfo();
        Map<Long, KingdomPackageLog> kingdomPackageMap = Maps.newHashMap();
        if (kingdomInfo != null) {
            Set<KingdomPackageLog> logs = KingdomService.instance.findKingdomPackageLogs(kingdomInfo);
            for (KingdomPackageLog log : logs) {
                kingdomPackageMap.put(log.getUserId(), log);
            }
        }
        Map<Long, ViceCityPackageLog> viceCityPackageLogMap = Maps.newHashMap();
        Set<ViceCityPackageLog> logs = ViceCityWarService.instance.findAllViceCityPackageLogs();
        for (ViceCityPackageLog log : logs) {
            viceCityPackageLogMap.put(log.getUserId(), log);
        }  
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
        for (AllianceMember member : members) {
            ViewUserSimple vus = ViewService.instance.createAllianceMemberView(member.getUserId());
            if (kingdomPackageMap.containsKey(member.getUserId())) {
                vus.kingdomGiftPackage = kingdomPackageMap.get(member.getUserId()).getGid();
                vus.kingdomGiftPackageTime = kingdomPackageMap.get(member.getUserId()).getUseTime();
            }
            if(viceCityPackageLogMap.containsKey(member.getUserId())){
                vus.viceCityGiftPackage = viceCityPackageLogMap.get(member.getUserId()).getGid();
                vus.viceCityGiftPackageTime = viceCityPackageLogMap.get(member.getUserId()).getUseTime();
            }

            list.add(vus);
        }
        
        for (ViewUserSimple v : list) {
            if (user != null && user.getAllianceId() == allianceId) {

            } else {
                v.lastOnlineTime = null;
            }
        }

        Collections.sort(list, new Comparator<ViewUserSimple>() {
            @Override
            public int compare(ViewUserSimple o1, ViewUserSimple o2) {
                if (o1.allianceRank.equals(o2.allianceRank)) {
                    if (o1.power.equals(o2.power)) {
                        if (o1.id.equals(o2.id))
                            return 0;
                        return o1.id > o2.id ? -1 : 1;
                    }
                    return o1.power > o2.power ? -1 : 1;
                }
                return o1.allianceRank > o2.allianceRank ? -1 : 1;
            }
        });
        return list;
    }

    public String getAllianceShortName(long allianceId) {
        WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
        return alliance == null ? null : alliance.getShortName();
    }

    public void setReportGetTime(long userId, long warId) {
        cache.set(ServerProtocol.alli_battle_report_cd + "_" + userId + "_" + warId, 1, Time.Minute * 5);
    }

    public boolean isReportGetInCD(long userId, long warId) {
        return cache.get(ServerProtocol.alli_battle_report_cd + "_" + userId + "_" + warId, false) != null;
    }

    public void setReportClickTime(long userId, long warId) {
        cache.set(ServerProtocol.alli_battle_report_click + "_" + userId + "_" + warId, 1, Time.Second * 1);
    }

    public boolean isReportInClickCD(long userId, long warId) {
        return cache.get(ServerProtocol.alli_battle_report_click + "_" + userId + "_" + warId, false) != null;
    }

    public void addAlliancePointLog(long userId, int gid, int score, String desc) {
        try {
            UserInfo user = AccountService.instance.getUserInfo(userId);
            AllianceMember mem = AllianceService.instance.getAllianceMember(user.getAllianceId(), userId);
            if (mem != null) {
                RewardLog log = new RewardLog(gid, 0, score, String.valueOf(user.getAllianceId()), String.valueOf(mem.getRank()), desc);
                log.setLogName("use_alli_point");
                RequestContext.addRewardLog(userId, log);
            }
        } catch (Exception e) {
            LoggerService.error("add building timeleft log error");
        }
    }

    public List<Long> getAllAllianceIds() {
        return this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select id from " + AllianceInfo.EntryTableName, Long.class);
    }

    private void addChangeRankLog(long allianceId, long userId, int newRank, String desc) {
        try {
            RewardLog log = new RewardLog(0, 0, newRank, String.valueOf(allianceId), desc);
            log.setLogName("alli_rank");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add change rank log error");
        }
    }

    public void checkAlliUserSameSvr(long userId, long allianceId) {
        AllianceInfo allianceInfo = this.getAllianceInfo(allianceId);
        UserInfo userInfo = AccountService.instance.getUserInfo(userId);
        Assertion.notNull(allianceInfo, RPCErrorType.ErrorDataError, "alliance %d not exists", allianceId);
        Assertion.isTrue(allianceInfo.getFromServerId() == userInfo.getFromServerId(), RPCErrorType.ErrorAlliUserNotInSameServer, "user %d  alliance %d not in the same server", userInfo.getId(),
                allianceId);
    }

    public void addAllianceMemLog(long userId, long allianceId, String desc) {
        try {
            RewardLog log = new RewardLog(0, 0, 0, String.valueOf(allianceId), desc);
            log.setLogName("alli_op");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add alliance op log error");
        }
    }

    public void addWasterAlliPointLog(long userId, int alliancePoint) {
        try {
            RewardLog log = new RewardLog(0, 0, alliancePoint);
            log.setLogName("waster_alli_point");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add waster alliance point log error");
        }
    }

    public AllianceOfficer getAllianceMemberOfficer(long allianceId, long userId) {
        AllianceMember ret = getAllianceMember(allianceId, userId);
        if (ret == null) {
            return AllianceOfficer.none;
        } else {
            return ret.getOfficer();
        }
    }

    public RPCAllianceAppointmentOfficer.Response appointmentAllianeMemberOffice(long allianceId, AllianceOfficer newOfficer, long userId) {
        AllianceMember userMember = AllianceService.instance.getAllianceMember(allianceId, userId);
        Assertion.notNull(userMember, RPCErrorType.ErrorDataError, "alliance set officer member is null userId=%d", userId);
        Assertion.isTrue(Time.nowInt() - userMember.getJoinTime() > GlobalConf.instance.getInitAllianceDonateCD(), RPCErrorType.ErrorAllianceJoinTimelimited,
                "alliance set officer member error, join time < CD time");
        Assertion.isTrue(userMember.getRank() >= ConstantConfig.alliance_member_rank3, RPCErrorType.ErrorDataError, "alliance set officer member error, the member rank is %d", userMember.getRank());

        RPCAllianceAppointmentOfficer.Response resp = new RPCAllianceAppointmentOfficer.Response();
        resp.members = Lists.newArrayList();

        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
        for (AllianceMember member : members) {
            if (member.getOfficer() == newOfficer) {
                member.setOfficer(AllianceOfficer.none);
                this.update(member);
                CommonResponse.updateUserSimpleView(member.getUserId());
                Mails.sendAppointmentAndLiftOfficerAllianceMail(member.getUserId(), allianceId, newOfficer, false);
                if (member.getUserId() != userId) {
                    resp.members.add(ViewService.instance.createAllianceMemberView(member));
                }
            }
        }
        userMember.setOfficer(newOfficer);
        this.update(userMember);
        WorldAllianceManager.getInstance().getAllianceLogger(allianceId).addAllianceAppointmentOfficeEvent(userId, newOfficer.id());
        Mails.sendAppointmentAndLiftOfficerAllianceMail(userId, allianceId, newOfficer, true);
        CommonResponse.updateUserSimpleView(userId);
        resp.members.add(ViewService.instance.createAllianceMemberView(userMember));
        return resp;
    }

    public void allianeMemberLiftOffice(long allianceId, long userId) {
        AllianceMember userMember = AllianceService.instance.getAllianceMember(allianceId, userId);
        Assertion.notNull(userMember, RPCErrorType.ErrorDataError, "alliance lift officer member is null userId=%d", userId);
        Assertion.isFalse(userMember.getOfficer() == AllianceOfficer.none, RPCErrorType.ErrorDataError, "alliance lift officer member is not appointment officer userId=%d ", userId);
        AllianceOfficer officer = userMember.getOfficer();
        userMember.setOfficer(AllianceOfficer.none);
        this.update(userMember);
        Mails.sendAppointmentAndLiftOfficerAllianceMail(userId, allianceId, officer, false);
        CommonResponse.updateUserSimpleView(userId);
    }
    
    /**
     * 因为领地的变化导致玩家效果变化
     * @param allianceId
     */
    public void refreshAllianceMembersEffects(long allianceId) {
        List<AllianceMember> members = getAllianceMembers(allianceId);
        for(AllianceMember member : members){
            UserInfo userInfo = AccountService.instance.getUserInfo(member.getUserId());
            CityService.instance.refreshUserEffects(userInfo);
        }
    }
    
    /**
     * 
     * @param userInfo
     * @return
     */
    
    public void refreshAllianceBuffBuildings(long allianceId){
        WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceWrite(allianceId);
        if(worldAlliance != null){
            worldAlliance.refreshBuffBuildingEffectMap();
            worldAlliance.update();
        }
    }
    
    public Map<Integer, Integer> getBuffBuildingEffectMap(UserInfo userInfo){
        Map<Integer, Integer> buffBuildingEffectMap = new HashMap<Integer, Integer>();
        if(userInfo.hasAlliance()){
            if (Bootstrap.isStarted()) {
                WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(userInfo.getAllianceId());
                if (worldAlliance != null) {
                    buffBuildingEffectMap = worldAlliance.getBuffBuildingEffectMap();
                } else {
                    LoggerService.error("find world alliance not exists! user=" + userInfo.getId() + ", alliance=" + userInfo.getAllianceId(),
                            new RuntimeException());
                }
            } else {
                return WorldAlliance.computeBuffBuildingEffectMap(userInfo.getAllianceId());
            }
        }
        return buffBuildingEffectMap;
    }
    
    public void refreshMemberEffects(long userId,long allianceId){
        AllianceMember member = getAllianceMember(allianceId, userId);
        if(member != null){
            UserInfo userInfo = AccountService.instance.getUserInfo(member.getUserId());
            if(userInfo != null){
                CityService.instance.refreshUserEffects(userInfo);
            }
        }
    }

    public int[] getMoveCityAllianceCenter(long allianceId) {
        int [] r = new int[]{-1, -1, -1, -1};
        if (allianceId != AllianceInfo.NO_ALLIANCE) {
            AllianceBuildingInfo allianceCity = AllianceBuildingService.instance.getAllianceBuilding(allianceId, GlobalType.mapAllianceCity);
            if (allianceCity != null && !allianceCity.isDemolished()) {
                long nodeId = allianceCity.getNodeId();
                r[0] = MapNode.idToX(nodeId);
                r[1] = MapNode.idToY(nodeId);
                return r;
            }
            AllianceMember chief = AllianceService.instance.getAllianceChief(allianceId);
            if (chief != null) {
                WorldUser chiefUser = WorldUserManager.getInstance().getUserRead(chief.getUserId());
                long cityNodeId = chiefUser.getCityNodeId();
                if (cityNodeId >= 0) {
                    r[2] = MapNode.idToX(cityNodeId);
                    r[3] = MapNode.idToY(cityNodeId);
                }
            }
        }
        return r;
    }

    public void refreshAllianceMoveCityCenterInfo(long allianceId) {
        int[] centerInfo = AllianceService.instance.getMoveCityAllianceCenter(allianceId);
        for (AllianceMember member : this.getAllianceMembers(allianceId)) {
            ViewService.instance.fillAllianceMoveCityCenterInfo(CommonResponse.getUpdate(member.getUserId()), centerInfo);
        }
    }
    
    /**
     * 获取一个联盟大于level 等级玩家的数量
     * @param level
     * @return
     */
    public int getAllianceMemberLevelCount(long allianceId,int level){
        Set<Long> allianceMemberIds = getAllianceMemberIdList(allianceId);
        int count = 0;
        for(long memberId : allianceMemberIds){
            WorldUser user = WorldUserManager.getInstance().getUserRead(memberId);
            if(user!= null && (user.getCityLevel()+1) >= level){
                count++;
            }
        }
        return count;
    }
    
    public String getFlag(String flag, long custom_flag, int custom_flag_effect) {
        if (custom_flag != AllianceInfo.NoCustomFlag) {
            int flagEffect = custom_flag_effect == AllianceInfo.NoCustomFlagEffect ? AllianceInfo.DefaultFlagEffect : custom_flag_effect;
            return flag + ";" + custom_flag + "," + flagEffect;
        }
        return flag;
    }

    public void changeBulidAlliFlagNextTime(long allianceId) {
        long now = Time.nowLong();
        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(allianceId);
        if (alliance != null) {
            if (alliance.getFlagInitTime() <= now
                    && now <= alliance.getFlagInitTime() + GlobalConf.instance.getCombineRealmBuildFlagLimitTime() * Time.Second) {
                long nextTime = now + GlobalConf.instance.getCombineRealmBuildFlagCDTime() * Time.Second;
                nextTime = Math.min(nextTime, alliance.getFlagInitTime() + GlobalConf.instance.getCombineRealmBuildFlagLimitTime() * Time.Second);
                alliance.setFlagNextTime(nextTime);
                this.update(alliance);

                Set<Long> members = this.getAllianceMemberIdList(allianceId);
                for (long userId : members) {
                    CommonResponse.getUpdate(userId).buildAlliFlagTimeLeft = getBuildAlliFlagTimeLeft(allianceId);
                }
            }
        }
    }

    public int getBuildAlliFlagTimeLeft(long allianceId) {
        int timeLeft = 0;
        if (allianceId != AllianceInfo.NO_ALLIANCE) {
            AllianceInfo alliance = AllianceService.instance.getAllianceInfo(allianceId);
            if (alliance != null) {
                timeLeft = (int) (Math.max(0, alliance.getFlagNextTime() - Time.nowLong()) / Time.Second);
            }
        }
        return timeLeft;
    }
    
    public int getNextAnnouncementTime(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user != null && user.hasAlliance()) {
            AllianceInfo alli = this.getAllianceInfo(user.getAllianceId());
            if (alli != null) {
                return alli.getAnnouncementNextTime();
            }
        }
        return 0;
    }
    
    private void initUserAllianceSyncMap() {
        int actDays = GlobalConf.instance.getAllianceActiveDays();
        JdbcDBTool dbTool = storageManager.getMysqlStorageProvider().getDbTool();
        final ConcurrentHashMap<Long, long[]> m = new ConcurrentHashMap<Long, long[]>();
        dbTool.getJdbcTemplate().query("select id, alliance_id, last_sync_time from user_info where last_sync_time >=? and alliance_id > 0",
                new Object[] { Time.nowInt() - actDays * Time.DailyTime }, new ResultSetExtractor() {

                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        while (rs.next()) {
                            long userId = rs.getLong("id");
                            long allianceId = rs.getLong("alliance_id");
                            int lastSyncTime = rs.getInt("last_sync_time");
                            m.put(userId, new long[] { allianceId, lastSyncTime });
                        }
                        return null;
                    }
                });
        this.initUserAllianceSyncMap = m;
    }

    private List<Long> getActiveAllianceIdList() {
        int actDays = GlobalConf.instance.getAllianceActiveDays();
        int actMembers = GlobalConf.instance.getAllianceActiveMembers();

        int minSyncTime = Time.nowInt() - actDays * Time.DailyTime;
        Map<Long, Integer> allianceCountMap = new HashMap<>();
        Map<Long, Long> onlineUserAllianceMap = Bootstrap.isStarted()
                ? WorldUserManager.getInstance().getOnlineUserAllianceMap(minSyncTime) : new HashMap<>();
        for (Entry<Long, Long> entry : onlineUserAllianceMap.entrySet()) {
            long userId = entry.getKey();
            long allianceId = entry.getValue();
            int count = allianceCountMap.getOrDefault(allianceId, 0);
            allianceCountMap.put(allianceId, count + 1);
            this.initUserAllianceSyncMap.remove(userId); //内存里面有worldUser数据以后就可以把初始数据库的数据删除了
        }

        List<Long> removeInitUsers = new ArrayList<>();
        for (Entry<Long, long[]> entry : initUserAllianceSyncMap.entrySet()) {
            long userId = entry.getKey();
            long allianceId = entry.getValue()[0];
            int lastSyncTime = (int) entry.getValue()[1];
            if (lastSyncTime >= minSyncTime) {
                int count = allianceCountMap.getOrDefault(allianceId, 0);
                allianceCountMap.put(allianceId, count + 1);
            } else {
                removeInitUsers.add(userId);
            }
        }
        for (long userId : removeInitUsers) {
            this.initUserAllianceSyncMap.remove(userId);
        }
        List<Long> result = new ArrayList<>();
        for (Entry<Long, Integer> entry : allianceCountMap.entrySet()) {
            if (entry.getValue() >= actMembers) {
                result.add(entry.getKey());
            }
        }

        return result;
    }
    private void refreshActiveAlliances() {
        List<Long> allianceIds = getActiveAllianceIdList();
        LoggerService.debug("refreshActiveAlliance, result={}", allianceIds);
        HashSet<Long> newIds = new HashSet<>(); 
        for (long allianceId : allianceIds) {
            newIds.add(allianceId);
        }
        for (long oldId : activeAlliances.keySet()) {
            if (!newIds.contains(oldId)) 
                activeAlliances.remove(oldId);
        }
        for (long newId : newIds) {
            if (!activeAlliances.containsKey(newId))
                activeAlliances.put(newId, true);
        }
    }
    
    public HashSet<Long> getActiveAlliances() {
        HashSet<Long> result = new HashSet<>();
        for (long allianceId : activeAlliances.keySet()) {
            result.add(allianceId);
        }
        return result;
    }
    
    public List<ViewUserSimple> getAllianePopularityViewList(UserInfo user,long allianceId,int type) {
        List<ViewUserSimple> list = Lists.newArrayList();
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
        for (AllianceMember member : members) {
            ViewUserSimple vus = ViewService.instance.createAllianceMemberView(member.getUserId());
            if(vus.seasonPopularity != null && vus.annualPopularity != null) {
            	list.add(vus);
            }
        }
        for (ViewUserSimple v : list) {
            if (user != null && user.getAllianceId() == allianceId) {

            } else {
                v.lastOnlineTime = null;
            }
        }

        if(type == 1) {
        	Collections.sort(list, new Comparator<ViewUserSimple>() {
                @Override
                public int compare(ViewUserSimple o1, ViewUserSimple o2) {
                    if (o1.seasonPopularity.intValue() == o2.seasonPopularity.intValue()) {
                        if (o1.power.intValue() == o2.power.intValue()) {
                            return o1.id.longValue() > o2.id.longValue() ? -1 : 1;
                        }
                        return o1.power.intValue() > o2.power.intValue() ? -1 : 1;
                    }
                    return o1.seasonPopularity.intValue() > o2.seasonPopularity.intValue() ? -1 : 1;
                }
            });
        }else if(type == 2) {
        	Collections.sort(list, new Comparator<ViewUserSimple>() {
                @Override
                public int compare(ViewUserSimple o1, ViewUserSimple o2) {
                    if (o1.annualPopularity.intValue() == o2.annualPopularity.intValue()) {
                        if (o1.power.intValue() == o2.power.intValue()) {
                            return o1.id.longValue() > o2.id.longValue() ? -1 : 1;
                        }
                        return o1.power.intValue() > o2.power.intValue() ? -1 : 1;
                    }
                    return o1.annualPopularity.intValue() > o2.annualPopularity.intValue() ? -1 : 1;
                }
            });
        }
        
        return list;
    }
    
    public void setAllianceFlagIconBox(long allianceId, int color,int effect) {

        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(allianceId);
        if(alliance == null)
        	return;

        String flagEffect = String.valueOf(color) +"," + String.valueOf(effect);
        alliance.setFlagBuffIcon(flagEffect);

        AllianceService.instance.update(alliance);

        WorldAllianceManager.getInstance().refreshAlliance(allianceId);

    }
    
    /***
     * 1获取联盟所有成员部队战力
     * @return
     */
    public long getAllianceTroopPower(long allianceId,boolean activityUser) {
    	long totalPower = 0;
    	List<AllianceMember> members = getAllianceMembers(allianceId);
    	
    	for(AllianceMember member : members) {
    		UserInfo userInfo = AccountService.instance.getUserInfo(member.getUserId());
        	if(userInfo == null || userInfo.isDeadAccount()) {
        		continue;
        	}
    		UserPowerStatistic powerStatistic = UserStatisticService.instance.getPowerStatByUid(member.getUserId());
    		if(powerStatistic != null) {
    			totalPower += powerStatistic.getTroop();
    			LoggerService.debug("getAllianceTroopPower alliance:{},user:{},troopPower:{}",allianceId,powerStatistic.getUserId(),powerStatistic.getTroop());
    		}
    	}
    	
    	return totalPower;
    }
    
    /**
     * 获取联盟前N名玩家战力*/
    public long getAllianceTopNPower(long allianceId,int topN,boolean activityUser) {
    	long totalPower = 0;
    	List<AllianceMember> members = getAllianceMembers(allianceId);
    	List<UserPowerStatistic> userPowerStatList = new ArrayList<>();
    	
    	for(AllianceMember member : members) {
    		UserInfo userInfo = AccountService.instance.getUserInfo(member.getUserId());
        	if(userInfo == null || userInfo.isDeadAccount()) {
        		continue;
        	}
    		UserPowerStatistic powerStatistic = UserStatisticService.instance.getPowerStatByUid(member.getUserId());
    		if(powerStatistic != null) {
    			userPowerStatList.add(powerStatistic);
    		}
    	}
    	Comparator<UserPowerStatistic> powerComparator = (a1, a2) -> Integer.compare(a2.getPower(), a1.getPower());
    	Collections.sort(userPowerStatList,powerComparator);
    	int n = 0;
    	for(UserPowerStatistic powerStatistic : userPowerStatList) {
    		if(n >= topN)
    			break;
    		totalPower += powerStatistic.getPower();
    		n++;
    		LoggerService.debug("getAllianceTopNPower alliance:{},user:{},rank:{},power:{}",allianceId,powerStatistic.getUserId(),n+1,powerStatistic.getPower() );
    	}
    	
    	return totalPower;
    }
    
    /**
     * 获取联盟前N名玩家部队战力*/
    public long getAllianceTopNTroopPower(long allianceId,int topN,boolean activityUser) {
    	long totalPower = 0;
    	List<AllianceMember> members = getAllianceMembers(allianceId);
    	List<UserPowerStatistic> userPowerStatList = new ArrayList<>();
    	
    	for(AllianceMember member : members) {
    		UserInfo userInfo = AccountService.instance.getUserInfo(member.getUserId());
        	if(userInfo == null || userInfo.isDeadAccount()) {
        		continue;
        	}
    		UserPowerStatistic powerStatistic = UserStatisticService.instance.getPowerStatByUid(member.getUserId());
    		if(powerStatistic != null) {
    			userPowerStatList.add(powerStatistic);
    		}
    	}
    	Comparator<UserPowerStatistic> powerComparator = (a1, a2) -> Integer.compare(a2.getTroop(), a1.getTroop());
    	Collections.sort(userPowerStatList,powerComparator);
    	int n = 0;
    	for(UserPowerStatistic powerStatistic : userPowerStatList) {
    		if(n >= topN)
    			break;
    		totalPower += powerStatistic.getTroop();
    		n++;
    		LoggerService.debug("getAllianceTopNPower alliance:{},user:{},rank:{},troopPower:{}",allianceId,powerStatistic.getUserId(),n+1,powerStatistic.getTroop() );
    	}
    	
    	return totalPower;
    }
}
