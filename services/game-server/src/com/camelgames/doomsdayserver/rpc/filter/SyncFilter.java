package com.camelgames.doomsdayserver.rpc.filter;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.crossmine.CrossMineLocalService;
import com.camelgames.doomsdayserver.nppa.schedule.LoadNppaLogEvent;
import com.camelgames.doomsdayserver.rpc.RPCFilter;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.BanService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.EmergencyTrainingActivityService;
import com.camelgames.doomsdayserver.service.OfflineUserDetectService;
import com.camelgames.doomsdayserver.service.OfflineUserDetectServiceV2;
import com.camelgames.doomsdayserver.service.SimulatorUserDetectService;
import com.camelgames.doomsdayserver.service.SystemMailManager;
import com.camelgames.doomsdayserver.service.TitanService;
import com.camelgames.doomsdayserver.service.ValveManager;
import com.camelgames.doomsdayserver.service.ZombiePetService;
import com.camelgames.doomsdayserver.service.battle.NpcService;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCAction;
import com.camelgames.tools.Time;
import com.google.common.collect.ImmutableMap;

import java.util.Map;

public class SyncFilter implements RPCFilter {

    @Override
    public void before(RequestContext context) {
        final UserInfo user = context.getUser();
        if (user != null) {
            if (user.isLocalUser()) {
                AccountService.instance.refreshLastSyncTime(user, false);
            } else {
                AccountService.instance.refreshLastSyncTime(user, true);
            }
            ValveManager.instance.check2019nCoV(user);
            boolean checkNewSession = true;
            if (context.getCurrentRequest() != null) {
                int action = context.getCurrentRequest().getAction();
                if (BanService.instance.isIgnoreAction(action) || IngoreCheckNewSession.containsKey(action)) {
                    checkNewSession = false;
                }
            }
            WorldUserManager.getInstance().setOnline(user.getId(), context.getIoSession(), checkNewSession);
            LoadNppaLogEvent.setOnline(user.getId());

            if (ValveManager.instance.isOpenCheckNormalUser()) {
                if (WorldUserManager.getInstance().isLocalUser(user.getId())) {
                    int action = context.getCurrentRequest().getAction();
                    if (action != RPCAction.login.id() && action != RPCAction.relogin.id()) {
                        if (action != RPCAction.refreshNormalUserToken.id()) {
                            OfflineUserDetectService.instance.addOfflineCheck(user.getId());
                        }
                        if (ValveManager.instance.isOpenCheckNormalUserV2()) {
                            OfflineUserDetectServiceV2.instance.recordOnlineTime(user.getId(), action, Time.nowInt());
                        }
                    }
                }
            }

            if (ValveManager.instance.isCheckSimulatorUser()) {
                if (WorldUserManager.getInstance().isLocalUser(user.getId())) {
                    int action = context.getCurrentRequest().getAction();
                    if (action != RPCAction.login.id() && action != RPCAction.relogin.id() && action != RPCAction.sync.id() && action != RPCAction.refreshNormalUserToken.id()) {
                        SimulatorUserDetectService.instance.checkUserRequest(user, context.getCurrentRequest(), context.getIp());
                    }
                }
            }
        }
    }

    @Override
    public void after(RequestContext context) {
        UserInfo user = context.getUser();
        if (user == null) {
            return;
        }
        if (!WorldUserManager.getInstance().isLocalUser(user.getId())) {
            return;
        }
        int sysVersion = ConstantConfig.config_version;
        if (context.getRpcMethod() != null) {
            Integer clientConfVersion = context.getCurrentRequest().commonRequest.confVersion;
            if (clientConfVersion != null) {
                if (sysVersion != clientConfVersion) {
                    if (context.getUser() != null) {
                        context.getDefaultCommonResponse().getMessage().setConf(ConfigManager.getInstance().getConf());
                    }
                }
            }
        }
        CityService.instance.refreshStamina(user, true);

        WorldUser worldUser = WorldUserManager.getInstance().getUserWrite(user.getId());
        long now = Time.nowLong();
        if (!GameUtility.isSameDate(now, worldUser.getLastDailyRefreshTime())) {
            NpcService.instance.processLogin(user);
            CrossMineLocalService.instance.getAndRefreshCrossMineLocalUser(user);
            worldUser.setLastDailyRefreshTime(now);
            worldUser.update();
        }

        SystemMailManager.instance.checkAndSendSystemMail(user);
        ZombiePetService.instance.refreshFluid(user);
        TitanService.instance.refreshStamina(user);
        EmergencyTrainingActivityService.instance.refreshActionPower(user);
        RequestContext.logOnlineTime();
    }

    private static final Map<Integer, Boolean> IngoreCheckNewSession = ImmutableMap.<Integer, Boolean> builder()//
            .put(RPCAction.refreshNormalUserToken.id(), false) //
            .put(RPCAction.syncMapData.id(), false)//
            //.put(RPCAction.buildingHarvest.id(), false)//
            .put(RPCAction.getMiniMapData.id(), false)//
            .put(RPCAction.getDailyTask.id(), false) //
//            .put(RPCAction.notifyNewItemRedPackage.id(), false) //
//            .put(RPCAction.elvesConfig.id(), false) //
            .put(RPCAction.getCommonRankInfo.id(), false) //
            .put(RPCAction.automaticKillMonster.id(), false) //
            .put(RPCAction.unSyncMapData.id(), false) //
            .put(RPCAction.browsePackageLog.id(), false) //
            .put(RPCAction.refreshAllianceChatMessage.id(), false) //
            .put(RPCAction.getTopicList.id(), false) //
            .put(RPCAction.cmQueryMineRegion.id(), false) //
            .put(RPCAction.unwatchBattle.id(), false) //
            .put(RPCAction.helpAllianceHelpRequest.id(), false) //
            .put(RPCAction.getAllianceShareBattleReport.id(), false) //
//            .put(RPCAction.TowerDefenceConfig.id(), false) //
            .put(RPCAction.shopinInfo.id(), false) //
            .put(RPCAction.getAllianceBuildings.id(), false) //
            .put(RPCAction.queryAchieve.id(), false) //
//            .put(RPCAction.preinstallEquip.id(), false) //
//            .put(RPCAction.preinstallPetSkill.id(), false) //
            .put(RPCAction.getNpcInfo.id(), false) //
            .put(RPCAction.getSimpleFarmInfo.id(), false) //
//            .put(RPCAction.doPreTroopOp.id(), false) //
            .put(RPCAction.searchAllianceList.id(), false) //
            .build();
}
