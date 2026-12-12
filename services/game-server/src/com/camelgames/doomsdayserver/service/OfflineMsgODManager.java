package com.camelgames.doomsdayserver.service;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.camelgames.doomsdayserver.GameEnums.NpcConfType;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.schedule.PushOfflineMsgEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceRallyService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.battle.NpcService;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class OfflineMsgODManager {

    public static void tryPushUserStaminaMsg(final long userId) {
        if (!WorldUserManager.getInstance().isLocalUser(userId))
            return;
        long delay = 0;
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user.getStamina() < GlobalConf.instance.getInitStamina()) {
            float addSpeed = CityService.instance.getUserEffectValue(user, TechEffectType.staminaAddSpeed) / ConstantConfig.base_percent_value;
            int recoverCD = (int) (GlobalConf.instance.getStaminaRecoverCD() / (1 + addSpeed));
            delay = (GlobalConf.instance.getInitStamina() - user.getStamina()) * recoverCD * Time.Second;
        }

        PushOfflineMsgEvent event = new PushOfflineMsgEvent(userId, NoticeType.UserStaminaFull, delay);
        if (delay == 0) {
            ScheduleEventManager.instance.cancelFuture(event.getId());
        } else {
            ScheduleEventManager.instance.submit(event);
        }
    }

//    public static void tryPushPetStaminaMsg(final long userId) {
//        if (!WorldUserManager.getInstance().isLocalUser(userId))
//            return;
//        long delay = 0;
//        Pet pet = PetService.instance.getPet(userId);
//        if (pet == null || pet.getStatus() != PetStatus.active) {
//            return;
//        }
//        UserInfo user = AccountService.instance.getUserInfo(userId);
//        if (pet.getStamina() < GlobalConf.instance.getPetStaminaMax()) {
//            float addSpeed = CityService.instance.getUserEffectValue(user, TechEffectType.petStaminaRecovery) / ConstantConfig.base_percent_value;
//            int recoverCD = (int) (GlobalConf.instance.getPetStaminaRecoverCD() / (1 + addSpeed));
//            delay = (GlobalConf.instance.getPetStaminaMax() - pet.getStamina()) * recoverCD * Time.Second;
//        }
//        PushOfflineMsgEvent event = new PushOfflineMsgEvent(userId, NoticeType.PetStaminaFull, delay);
//        if (delay == 0) {
//            ScheduleEventManager.instance.cancelFuture(event.getId());
//        } else {
//            ScheduleEventManager.instance.submit(event);
//        }
//    }

    public static void tryPushRedPackageSendMsg(final long allianceId) {
        Set<Long> users = AllianceService.instance.getAllianceMemberIdList(allianceId);
        for (long userId : users) {
            OfflineMsgService.instance.recordMessage(userId, NoticeType.RedPackageSend, null);
        }
    }
    
    public static void tryPushMarchSpeedPackageSendMsg(final long allianceId) {
        Set<Long> users = AllianceService.instance.getAllianceMemberIdList(allianceId);
        for (long userId : users) {
            OfflineMsgService.instance.recordMessage(userId, NoticeType.MarchSpeedPackageSend, null);
        }
    }

    public static void tryPushStartRallyRuinsMsg(final long startRallyUserId, final long allianceId) {
        ScheduleEventManager.instance.submit(new ScheduleEvent() {
            @Override
            public void exec() {
                final Map<Long, Integer> rallySoldierLimitMap = Maps.newHashMap();
                Set<Long> users = AllianceService.instance.getAllianceMemberIdList(allianceId);
                for (long userId : users) {
                    UserInfo user = AccountService.instance.getUserInfo(userId);
                    rallySoldierLimitMap.put(userId, AllianceRallyService.instance.getMaxRallySoldierCount(user));
                }
                List<Long> list = Lists.newArrayList(rallySoldierLimitMap.keySet());
                Collections.sort(list, new Comparator<Long>() {
                    @Override
                    public int compare(Long o1, Long o2) {
                        int s1 = rallySoldierLimitMap.get(o1);
                        int s2 = rallySoldierLimitMap.get(o2);
                        if (s1 == s2) {
                            return Long.compare(o1, o2);
                        }
                        return Integer.compare(s2, s1);
                    }
                });
                if (list.contains(startRallyUserId) && list.indexOf(startRallyUserId) < GlobalConf.instance.getRallyRuinsOfflineLimit()) {
                    for (long userId : users) {
                        if (NpcService.instance.canFightNpc4(userId, NpcConfType.DefaultType)) {
                            OfflineMsgService.instance.recordMessage(userId, NoticeType.StartRallyRuins, null);
                        }
                    }
                }
            }

            @Override
            public String getId() {
                return "tryPushStartRallyRuinsMsg_" + startRallyUserId + "_" + UUID.randomUUID().toString();
            }
        });
    }

    public static void tryPushCreateBuffExpireMsg(long userId, int gid, long expireTime) {
        if (!WorldUserManager.getInstance().isLocalUser(userId))
            return;
        PushOfflineMsgEvent event5 = null;
        PushOfflineMsgEvent event0 = null;
        if (gid == GlobalType.itemFog.id()) {
            event5 = new PushOfflineMsgEvent(userId, NoticeType.FogWillExpire, Math.max(0, expireTime - 5 * Time.Minute - Time.nowLong()));
            event0 = new PushOfflineMsgEvent(userId, NoticeType.FogExpired, Math.max(0, expireTime - Time.nowLong()));
        } else if (gid == GlobalType.itemFoodProductionAdd.id()) {
            event5 = new PushOfflineMsgEvent(userId, NoticeType.FoodProductionAddWillExpire, Math.max(0, expireTime - 5 * Time.Minute - Time.nowLong()));
        } else if (gid == GlobalType.itemOilProductionAdd.id()) {
            event5 = new PushOfflineMsgEvent(userId, NoticeType.WoodProductionAddWillExpire, Math.max(0, expireTime - 5 * Time.Minute - Time.nowLong()));
        } else if (gid == GlobalType.itemIronProductionAdd.id()) {
            event5 = new PushOfflineMsgEvent(userId, NoticeType.StoneProductionAddWillExpire, Math.max(0, expireTime - 5 * Time.Minute - Time.nowLong()));
        } else if (gid == GlobalType.itemRareEarthProductionAdd.id()) {
            event5 = new PushOfflineMsgEvent(userId, NoticeType.IronProductionAddWillExpire, Math.max(0, expireTime - 5 * Time.Minute - Time.nowLong()));
        } else if (gid == GlobalType.itemFarmSpeed.id()) {
            event5 = new PushOfflineMsgEvent(userId, NoticeType.FarmSpeedWillExpire, Math.max(0, expireTime - 5 * Time.Minute - Time.nowLong()));
        }
        if (event0 != null) {
            ScheduleEventManager.instance.submit(event0);
        }
        if (event5 != null) {
            ScheduleEventManager.instance.submit(event5);
        }
    }

    public static void tryPushSeaShopRefreshMsg(long userId) {
        OfflineMsgService.instance.recordMessage(userId, NoticeType.SeashopRefresh, null);
    }

}
