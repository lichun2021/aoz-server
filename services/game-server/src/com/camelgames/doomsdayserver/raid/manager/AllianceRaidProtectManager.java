package com.camelgames.doomsdayserver.raid.manager;

import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.alliraid.AllianceRaid;
import com.camelgames.doomsdayserver.bean.alliraid.AllianceRaidFlagUser;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.raid.AllianceRaidFlagService;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.FinishCityBuffEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.tools.Time;

public class AllianceRaidProtectManager {

    public static synchronized void protect(AllianceRaid raid, long userId) {
        AllianceRaidFlagUser flag = AllianceRaidFlagService.instance.findUserFlag(raid.getId(), userId);
        if (flag == null || flag.isProtect())
            return;

        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user == null)
            return;

        AllianceRaidUserManager.instance.joinRaid(userId);

        CityBuff shieldBuff = CityBuffService.instance.findBuff(userId, GlobalType.itemProtect);
        if (shieldBuff == null) {
            shieldBuff = CityBuffService.instance.createBuff(userId, GlobalType.itemProtect.id(), 0, raid.getFinishTime());
            ScheduleEventManager.instance.submit(new FinishCityBuffEvent(userId, GlobalType.itemProtect.id(), shieldBuff.getExpireTime()));
        } else {
            if (shieldBuff.getExpireTime() <= raid.getFinishTime()) {
                shieldBuff.setExpireTime(raid.getFinishTime());
                CityBuffService.instance.update(shieldBuff);
                ScheduleEventManager.instance.submit(new FinishCityBuffEvent(userId, GlobalType.itemProtect.id(), shieldBuff.getExpireTime()));
            }
        }
        flag.setProtect(true);
        AllianceRaidFlagService.instance.update(flag);

        MapNodeManager.getInstance().syncCityNodeView(user);
        CommonResponse.getUpdate(user.getId()).inAlliRaid = AllianceRaidUserManager.instance.isJoinRaid(userId) ? 1 : 0;
        LoggerService.debug("sync raid_id:{} protect user:{} {}", raid.getId(), userId, AllianceRaidUserManager.instance.isJoinRaid(userId));
    }

    public static synchronized void unprotect(AllianceRaid raid, long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user == null)
            return;

        CityBuff shieldBuff = CityBuffService.instance.findBuff(userId, GlobalType.itemProtect);
        if (shieldBuff != null && shieldBuff.getExpireTime() <= Time.nowLong()) {
            CityBuffService.instance.removeProtect(userId);
        }

        MapNodeManager.getInstance().syncCityNodeView(user);
        CommonResponse.getUpdate(user.getId()).inAlliRaid = AllianceRaidUserManager.instance.isJoinRaid(userId) ? 1 : 0;
        LoggerService.debug("sync raid_id:{} unprotect user:{} {}", raid.getId(), userId, AllianceRaidUserManager.instance.isJoinRaid(userId));
    }

}
