package com.camelgames.doomsdayserver.service.items.processor.citybuff;

import java.util.List;

import com.camelgames.doomsdayserver.ServerEnums.NewBattlePassTaskType;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.schedule.FinishCityBuffEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.NewBattlePassService;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;
import com.camelgames.tools.Time;

public abstract class AbsCityBuffAccmulateProcessor extends UsableItemProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        UserInfo user = AccountService.instance.getUserInfo(userId);

        int itemEffectGID = ItemConfManager.getInstance().getItemConf(gid).getEffectGid();
        long duration = ItemConfManager.getInstance().getItemLevelConf(gid, level).getDuration() * count * Time.Second;

        long expireTime = 0;

        boolean firstUse = true;
        List<CityBuff> buffList = CityBuffService.instance.findByOwnerId(CityBuff.class, user.getId());
        for (CityBuff buff : buffList) {
            if(GlobalType.isHeroSkillCityBuff(buff.getGid()))
                continue;
            int cityEffectGid = ItemConfManager.getInstance().getItemConf(buff.getGid()).getEffectGid();
            if (cityEffectGid == itemEffectGID) {
                if (buff.getGid() == gid) { // 使用了相同GID的道具
                    expireTime = buff.getExpireTime() + duration;// buff过期时间叠加

                    firstUse = false;

                    if (buff.getLevel() == level) {
                        buff.setExpireTime(expireTime);
                        CityBuffService.instance.update(buff);
                    } else {
                        // 删除以前的buff
                        CityBuffService.instance.delete(buff);

                        // 创建新的buff
                        CityBuffService.instance.createBuff(user.getId(), gid, level, expireTime);
                    }
                } else { // 覆盖
                    CityBuffService.instance.delete(buff);
                }
            }
        }

        if (firstUse) {
            expireTime = Time.nowLong() + duration;
            CityBuffService.instance.createBuff(user.getId(), gid, level, expireTime);
        }

        CityService.instance.refreshUserEffects(user);

        if (expireTime != 0)
            ScheduleEventManager.instance.submit(new FinishCityBuffEvent(userId, gid, expireTime));

        if(gid == GlobalType.itemBuildQueue.id()){
            NewBattlePassService.instance.asynRecord(user, NewBattlePassTaskType.OpenGoldQueue, 1);
        }
        return null;
    }

}
