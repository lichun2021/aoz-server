package com.camelgames.doomsdayserver.cross.manager;

import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.allibattle.AlliBattleFlagUser;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.cross.AlliBattleDataManager;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.FinishCityBuffEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AlliBattleFlagService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.tools.Time;

public class ProtectManager {

    public static synchronized void protect(long warId, long userId) {
        AlliBattleFlagUser flag = AlliBattleFlagService.instance.findUserFlag(warId, userId);
        if (flag == null || flag.isProtect())
            return;

        AlliBattle war = AlliBattleDataManager.instance.findAlliBattle(warId);
        if (war == null)
            return;

        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user == null)
            return;

        long protectTime = war.getFinishTime() + Time.Minute * 5;
        CityBuff shieldBuff = CityBuffService.instance.findBuff(userId, GlobalType.itemProtect);
        if (shieldBuff == null) {
            shieldBuff = CityBuffService.instance.createBuff(userId, GlobalType.itemProtect.id(), 0, protectTime);
            ScheduleEventManager.instance.submit(new FinishCityBuffEvent(userId, GlobalType.itemProtect.id(), shieldBuff.getExpireTime()));
        } else {
            if (shieldBuff.getExpireTime() <= protectTime) {
                shieldBuff.setExpireTime(protectTime);
                CityBuffService.instance.update(shieldBuff);
                ScheduleEventManager.instance.submit(new FinishCityBuffEvent(userId, GlobalType.itemProtect.id(), shieldBuff.getExpireTime()));
            }
        }

        flag.setProtect(true);
        AlliBattleFlagService.instance.updateFlag(flag);

        AlliBattleDataManager.instance.joinWar(user);

        MapNodeManager.getInstance().syncCityNodeView(user);
        CommonResponse.getUpdate(user.getId()).inAlliBattle = AlliBattleDataManager.instance.isJoinWar(user.getId()) ? 1 : 0;
        LoggerService.debug("sync war_id:{} protect user:{}", warId, userId);
    }

    public static synchronized void unprotect(long warId, long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user == null)
            return;

        AlliBattle war = AlliBattleDataManager.instance.findAlliBattle(warId);
        if (war == null)
            return;

        CityBuff shieldBuff = CityBuffService.instance.findBuff(userId, GlobalType.itemProtect);
        if (shieldBuff != null && shieldBuff.getExpireTime() <= Time.nowLong()) {
            CityBuffService.instance.removeProtect(userId);
        }
        MapNodeManager.getInstance().syncCityNodeView(user);
        CommonResponse.getUpdate(user.getId()).inAlliBattle = AlliBattleDataManager.instance.isJoinWar(user.getId()) ? 1 : 0;
        LoggerService.debug("sync war_id:{} unprotect user:{}", warId, userId);
    }

}
