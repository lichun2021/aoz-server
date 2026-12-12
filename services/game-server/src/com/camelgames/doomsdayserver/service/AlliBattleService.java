package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameEnums.ViewChatType;
import com.camelgames.doomsdayserver.bean.AllianceBuildingInfo;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.chat.AllianceChat;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.cross.AlliBattleDBToolManager;
import com.camelgames.doomsdayserver.cross.AlliBattleDataManager;
import com.camelgames.doomsdayserver.cross.AlliBattleLiveManager;
import com.camelgames.doomsdayserver.cross.AlliBattleLiveOpenManager;
import com.camelgames.doomsdayserver.cross.AlliBattleWatcherManager;
import com.camelgames.doomsdayserver.cross.bean.CrossAlliance;
import com.camelgames.doomsdayserver.cross.bean.CrossUser;
import com.camelgames.doomsdayserver.cross.schedule.CheckAlliBattleLiveWatcherEvent;
import com.camelgames.doomsdayserver.cross.schedule.CheckBattleServerConnectionEvent;
import com.camelgames.doomsdayserver.cross.schedule.CheckBattleServerHeartbeatEvent;
import com.camelgames.doomsdayserver.cross.schedule.CrossWarGuaranteeMailEvent;
import com.camelgames.doomsdayserver.cross.schedule.LoadAlliBattleDataEvent;
import com.camelgames.doomsdayserver.cross.schedule.LoadAlliBattleLiveEvent;
import com.camelgames.doomsdayserver.cross.schedule.UpdateAlliBattleDataEvent;
import com.camelgames.doomsdayserver.cross.schedule.UpdateAlliBattleMatchFlagEvent;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCVoidResponse;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCUpdateAlliBattleUserData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewChat;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMail;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdataUserData;
import com.camelgames.doomsdayserver.schedule.ClearAlliBattleChatEvent;
import com.camelgames.doomsdayserver.schedule.ClearAlliBattleCostItemEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomService;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomDbToolManager;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomAlliInfo;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class AlliBattleService {

    public static AlliBattleService instance = new AlliBattleService();

    public void joinAlliance(final long userId, final long allianceId) {
        ScheduleEventManager.instance.submit(new ScheduleEvent() {
            @Override
            public void exec() {
                CrossAlliance ca = AlliBattleDataManager.instance.findCrossAlliance(allianceId);
                if (ca == null)
                    return;
                CrossUser user = AlliBattleDataManager.instance.findCrossUser(userId);
                if (user == null) {
                    user = createCrossUser(userId);
                    if (user != null) {
                        AlliBattleDBToolManager.instance.createCrossUser(user);

                        AlliBattleDataManager.instance.addAlliBattleUser(user);
                    }
                } else {
                    user.setAllianceId(allianceId);
                    AlliBattleDBToolManager.instance.updateCrossUser(user);
                }
            }

            @Override
            public String getId() {
                return "alli_battle_join_alliance_" + userId;
            }
        });
    }

    public void leaveAlliance(final long userId, final long allianceId) {
        ScheduleEventManager.instance.submit(new ScheduleEvent() {
            @Override
            public void exec() {
                CrossAlliance ca = AlliBattleDataManager.instance.findCrossAlliance(allianceId);
                if (ca == null)
                    return;
                CrossUser user = AlliBattleDataManager.instance.findCrossUser(userId);
                if(user == null)
                	return;
                user.setAllianceId(AllianceInfo.NO_ALLIANCE);
                AlliBattleDBToolManager.instance.updateCrossUser(user);
            }

            @Override
            public String getId() {
                return "alli_battle_leave_alliance_" + userId;
            }
        });
    }

    public void dismissAlliance(final long allianceId) {
        ScheduleEventManager.instance.submit(new ScheduleEvent() {
            @Override
            public void exec() {
                CrossAlliance ca = AlliBattleDataManager.instance.findCrossAlliance(allianceId);
                if (ca != null && !ca.isDismiss()) {
                    ca.setDismiss(true);
                    AlliBattleDBToolManager.instance.updateCrossAlliance(ca);
                }
                ThreeKingdomAlliInfo info = ThreeKingdomDbToolManager.instance.findAlli(allianceId);
                if (info != null && !info.isDismiss()) {
                    info.setDismiss(true);
                    ThreeKingdomDbToolManager.instance.updateThreeKingdomAlliInfo(info);
                }
            }

            @Override
            public String getId() {
                return "alli_battle_dismiss_alliance_" + allianceId;
            }
        });
    }

    public void updateAllianceCity(final long allianceId, final boolean demolish) {
        ScheduleEventManager.instance.submit(new ScheduleEvent() {
            @Override
            public void exec() {
                CrossAlliance alli = AlliBattleDataManager.instance.findCrossAlliance(allianceId);
                if (alli == null || alli.isDemolish() == demolish)
                    return;
                alli.setDemolish(demolish);
                AlliBattleDBToolManager.instance.updateCrossAlliance(alli);
            }

            @Override
            public String getId() {
                return "alli_battle_update_alliance_" + allianceId;
            }
        });
    }

    public CrossAlliance createCrossAlliance(long allianceId) {
        CrossAlliance ca = null;
        AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(allianceId);
        if (allianceInfo != null) {
            WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);

            ca = new CrossAlliance();
            ca.setId(allianceInfo.getId());
            ca.setName(allianceInfo.getName());
            ca.setShortName(allianceInfo.getShortName());
            ca.setLanguage(allianceInfo.getLanguage());
            ca.setFlag(allianceInfo.getFlag());
            ca.setCustomFlag(allianceInfo.getCustomFlag());
            ca.setCustomFlagEffect(allianceInfo.getCustomFlagEffect());
            ca.setPower(worldAlliance.getPower());
            ca.setServerId(ConstantConfig.server_id);
            ca.setMemberCount(AllianceService.instance.getAllianceMembers(allianceId).size());
            ca.setDismiss(false);

            AllianceBuildingInfo build = AllianceBuildingService.instance.getAllianceBuilding(allianceId, GlobalType.mapAllianceCity);
            ca.setDemolish(build == null || build.isDemolished());
        }
        return ca;
    }

    public CrossUser createCrossUser(long userId) {
        CrossUser cu = null;
        if (WorldUserManager.getInstance().isLocalUser(userId)) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu != null) {
                cu = new CrossUser();
                cu.setId(wu.getId());
                cu.setName(wu.getName());
                cu.setLanguage(wu.getLanguage());
                cu.setAllianceId(wu.getAllianceId());
                cu.setSystemIcon(wu.getSystemIcon());
                cu.setCustomIcon(wu.getCustomIcon());
                cu.setServerId(ConstantConfig.server_id);
                cu.setKingdomMemberGid(KingdomService.instance.getKingdomMemberGid(userId));
                cu.setIconBox(wu.getIconBox());
            }
        }
        return cu;
    }

    public boolean isOpenAlliBattle() {
        if (ConstantConfig.server_id == 0)
            return false;
        if (ConstantConfig.small_server == 0) {
            int openServerTime = ActivityConfManager.instance.getServerLoopOpenTime();
            if (openServerTime > 0) {
                long openTime = openServerTime * Time.Second + Time.Day * 7 * GlobalConf.instance.getAlliBattleOpenCondition();
                return openTime <= Time.nowLong();
            }
        }
        return false;
    }

    public void onBootstrap() {
        long startTime = Time.nowLong();
        long finishTime = 0;

        AlliBattleLiveOpenManager.instance.onBootstrap();
        finishTime = Time.nowLong();
        LoggerService.debug("loading AlliBattleLiveOpenManager.instance.onBootstrap() cost {} ", finishTime - startTime);
        startTime = finishTime;

        AlliBattleDataManager.instance.loadAlliance();
        finishTime = Time.nowLong();
        LoggerService.debug("loading AlliBattleDataManager.instance.loadAlliance() cost {} ", finishTime - startTime);
        startTime = finishTime;

        AlliBattleDataManager.instance.loadUser();
        finishTime = Time.nowLong();
        LoggerService.debug("loading AlliBattleDataManager.instance.loadUser() cost {} ", finishTime - startTime);
        startTime = finishTime;

        AlliBattleDataManager.instance.loadAlliBattle();
        finishTime = Time.nowLong();
        LoggerService.debug("loading AlliBattleDataManager.instance.loadAlliBattle() cost {} ", finishTime - startTime);
        startTime = finishTime;

        AlliBattleDataManager.instance.loadServer();
        finishTime = Time.nowLong();
        LoggerService.debug("loading AlliBattleDataManager.instance.loadServer() cost {} ", finishTime - startTime);
        startTime = finishTime;

        AlliBattleDataManager.instance.loadJoining();
        finishTime = Time.nowLong();
        LoggerService.debug("loading AlliBattleDataManager.instance.loadJoining() cost {} ", finishTime - startTime);
        startTime = finishTime;

        AlliBattleLiveManager.instance.loadWar();
        finishTime = Time.nowLong();
        LoggerService.debug("loading AlliBattleDataManager.instance.loadWar() cost {} ", finishTime - startTime);
        startTime = finishTime;

        
        ScheduleEventManager.instance.submitWithFixedDelay(new CheckBattleServerConnectionEvent(), 0, Time.Second * 10);
        ScheduleEventManager.instance.submitWithFixedDelay(new CheckBattleServerHeartbeatEvent(), 0, Time.Minute);
        ScheduleEventManager.instance.submitWithFixedDelay(new ClearAlliBattleChatEvent(), 1 * Time.Hour, 1 * Time.Hour);
        ScheduleEventManager.instance.submit(new UpdateAlliBattleDataEvent(5 * Time.Minute, null, null, null));
        ScheduleEventManager.instance.submitWithFixedDelay(new LoadAlliBattleDataEvent(), Time.Minute, Time.Minute);
        ScheduleEventManager.instance.submitWithFixedDelay(new ClearAlliBattleCostItemEvent(), Time.Hour, Time.Hour);
        ScheduleEventManager.instance.submitWithFixedDelay(new CrossWarGuaranteeMailEvent(), Time.Minute * 30, Time.Minute * 30);
        ScheduleEventManager.instance.submitWithFixedDelay(new LoadAlliBattleLiveEvent(), Time.Minute, Time.Minute * 3);
        ScheduleEventManager.instance.submitWithFixedDelay(new CheckAlliBattleLiveWatcherEvent(), Time.Second * 5, Time.Second * 5);
        ScheduleEventManager.instance.submitWithFixedDelay(new UpdateAlliBattleMatchFlagEvent(), Time.Minute, Time.Minute);
    }

    public void processLogin(UserInfo user) {
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(user.getId());
        if (this.isOpenAlliBattle() && ext != null && !ext.isSendAlliBattleStartMail()) {
            Mails.sendAlliBattleStartMail(user.getId());
            ext.setSendAlliBattleStartMail(true);
            AccountExtService.instance.update(ext);
        }
//        UserBadgeBuffService.instance.checkBadgeOpenMail(user.getId());

        AlliBattleWatcherManager.unwatch(user.getId());
    }
    
    public void tryPushAlliBattleChat(long userId, AllianceChat chat) {
        if (chat.getType() == ViewChatType.AlliBattle || chat.getType() == ViewChatType.AlliBattleSpy || chat.getType() == ViewChatType.AlliBattleCommand) {
            ViewChat view = ViewService.instance.createViewChat(userId, chat);
            if (view != null) {
                RPCUpdateAlliBattleUserData.Response response = new RPCUpdateAlliBattleUserData.Response();
                ViewAlliBattleUpdataUserData data = new ViewAlliBattleUpdataUserData();
                data.chats = Lists.newArrayList();
                data.chats.add(view);
                response.userData = data;
                response.success = true;
                response.sid = 0;
                WorldMessageManager.instance.send(userId, response);
            }
        }
    }

    public void tryPushAlliBattleSpyMail(long userId, ViewMail spyMail) {
        RPCUpdateAlliBattleUserData.Response response = new RPCUpdateAlliBattleUserData.Response();
        ViewAlliBattleUpdataUserData data = new ViewAlliBattleUpdataUserData();
        data.spyResult = Lists.newArrayList();
        data.spyResult.add(spyMail);
        response.userData = data;
        response.success = true;
        response.sid = 0;
        WorldMessageManager.instance.send(userId, response);
    }

    public void tryPushAlliBattleReportMail(long userId, ViewMail spyMail) {
        RPCUpdateAlliBattleUserData.Response response = new RPCUpdateAlliBattleUserData.Response();
        ViewAlliBattleUpdataUserData data = new ViewAlliBattleUpdataUserData();
        data.battleReports = Lists.newArrayList();
        data.battleReports.add(spyMail);
        response.userData = data;
        response.success = true;
        response.sid = 0;
        WorldMessageManager.instance.send(userId, response);
    }

    public void tryPushAlliBattleUserData(long userId) {
        // RPCUpdateAlliBattleUserData.Response response = new
        // RPCUpdateAlliBattleUserData.Response();
        // response.userData = createViewAlliBattleUpdateUserData(userId);
        // response.success = true;
        // WorldMessageManager.instance.send(userId, response);
    }

    public ViewAlliBattleUpdataUserData createViewAlliBattleUpdateUserData(long userId) {
        // CrossUserArmy army =
        // AlliBattleDBToolManager.instance.findArmy(userId);

        ViewAlliBattleUpdataUserData userData = new ViewAlliBattleUpdataUserData();
        // userData.army = army == null ? new ArrayList<Integer>() :
        // army.getGarrisonSoldier();
        // userData.wounded = army == null ? new ArrayList<Integer>() :
        // GameUtility.convertMapToIntList(army.getWoundedSoldier());
        // userData.treatment = army == null ? new ArrayList<Integer>() :
        // GameUtility.convertMapToIntList(army.getTreatmentSoldier());
        // userData.treatmentTime = army == null ? 0 : army.getTimeLeft();
        return userData;
    }

    public ResponseMessage getTcpForwardErrorResponse(int sid, int action, long startTime, RPCErrorType error) {
        try {
            ResponseMessage ret = new RPCVoidResponse();
            ((RPCVoidResponse) ret).setAction(action);

            ret.success = false;
            ret.sid = sid;
            ret.error = error.id();
            ret.errorTime = (int) (startTime / 1000);
            return ret;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public ViewAlliance createViewAlliance(long allianceId) {
        CrossAlliance ca = AlliBattleDataManager.instance.findCrossAlliance(allianceId);
        if (ca != null) {
            ViewAlliance attack = new ViewAlliance();
            attack.id = ca.getId();
            attack.shortName = ca.getShortName();
            attack.name = ca.getName();
            attack.flag = ca.getAllianceCustomFlagStr();
            attack.serverId = ca.getServerId();
            return attack;
        }
        return null;
    }

    public ViewUserSimple createViewUserSimple(long userId) {
        CrossUser cu = AlliBattleDataManager.instance.findCrossUser(userId);
        if (cu != null) {
            ViewUserSimple view = new ViewUserSimple();
            view.id = cu.getId();
            view.name = cu.getName();
            view.icon = cu.getSystemIcon();
            view.customIcon = cu.getCustomIcon();
            view.language = cu.getLanguage().id();
            view.serverId = cu.getServerId();
            view.allianceId = cu.getAllianceId();
            CrossAlliance ca = AlliBattleDataManager.instance.findCrossAlliance(cu.getAllianceId());
            if (ca != null) {
                view.allianceShortName = ca.getShortName();
                view.allianceFullName = ca.getName();
                view.allianceFlag = ca.getAllianceCustomFlagStr();
            }
            view.iconBox = cu.getIconBox();

            return view;
        }
        return null;
    }

}
