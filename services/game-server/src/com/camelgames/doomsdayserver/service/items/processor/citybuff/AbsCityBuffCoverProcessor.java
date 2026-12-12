package com.camelgames.doomsdayserver.service.items.processor.citybuff;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.schedule.FinishCityBuffEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.activity.common.WorldBossActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.WorldBossNewActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.dungeonexplorer.DungeonExplorerActivityManager;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.tools.Time;

/**
 * 覆盖buff, 注意update, delete框架机制
 */
public abstract class AbsCityBuffCoverProcessor extends UsableItemProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        MapNodeManager.getInstance().lockUser(userId);
        UserInfo user = AccountService.instance.getUserInfo(userId);

        int itemEffectGID = ItemConfManager.getInstance().getItemConf(gid).getEffectGid();
        long expireTime = 0;
        if (gid == GlobalType.itemAttackWorldBoss.getId()) {
            if (WorldBossActivityManager.instance.isActive()) {
                expireTime = Math.max(expireTime, WorldBossActivityManager.instance.getCurrentEndTime());
            }
            if (WorldBossNewActivityManager.instance.isActive()) {
                expireTime = Math.max(expireTime, WorldBossNewActivityManager.instance.getCurrentEndTime());
            }
            Assertion.isTrue(expireTime > 0, "internal error! expireTime=0");
        } else if(gid == GlobalType.itemAttackDungeonMonster.getId() || gid == GlobalType.itemAddDungeonHp.getId()) {
            expireTime = Math.max(expireTime, DungeonExplorerActivityManager.instance.getCurrentEndTime());
        }else{
            expireTime = Time.nowLong() + ItemConfManager.getInstance().getItemLevelConf(gid, level).getDuration() * count * Time.Second;
        }

        boolean create = true;
        List<CityBuff> buffList = CityBuffService.instance.findByOwnerId(CityBuff.class, user.getId());
        for (CityBuff buff : buffList) {
            if(GlobalType.isHeroSkillCityBuff(buff.getGid()))
                continue;
            int cityEffectGid = ItemConfManager.getInstance().getItemConf(buff.getGid()).getEffectGid();
            if (cityEffectGid == itemEffectGID) {
                if (buff.getGid() == gid) {
                    if (buff.getLevel() == level) { // 覆盖
                        create = false;

                        buff.setExpireTime(expireTime);
                        CityBuffService.instance.update(buff);
                    } else {
                        CityBuffService.instance.delete(buff);
                    }
                }
            }
        }

        if (create) {
            CityBuffService.instance.createBuff(user.getId(), gid, level, expireTime);
        }

        CityService.instance.refreshUserEffects(user);

        MapNodeManager.getInstance().syncCityNodeView(user);

        ScheduleEventManager.instance.submit(new FinishCityBuffEvent(userId, gid, expireTime));

        return null;
    }

}
