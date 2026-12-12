package com.camelgames.doomsdayserver.service.items.processor.citybuff;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarService;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.schedule.FinishCityBuffEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.schedule.SyncMapNodeViewEvent;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

public abstract class AbsFireworkSkinProcessor extends UsableItemProcessor {

    public static Map<String, Long> lastUseMap = Maps.newConcurrentMap();

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        long targetUserId = Long.parseLong(params[0].toString());
        UserInfo targetUser = AccountService.instance.getUserInfo(targetUserId);
        Assertion.isFalse(LegendWarService.instance.isUserJoinWar(userId), RPCErrorType.ErrorLegendWarLimit, "user %d is join legend war, not allowed to use firework skin", userId);
        Assertion.isFalse(LegendWarService.instance.isUserJoinWar(targetUserId), RPCErrorType.ErrorLegendWarLimit, "user %d is join legend war, not allowed to use firework skin", targetUserId);
        Assertion.isFalse(ExpeditionWarService.instance.isUserJoinWar(userId), RPCErrorType.ErrorLegendWarLimit, "user %d is join expedition war, not allowed to use firework skin", userId);
        Assertion.isFalse(ExpeditionWarService.instance.isUserJoinWar(targetUserId), RPCErrorType.ErrorLegendWarLimit, "user %d is join expedition war, not allowed to use firework skin", targetUserId);
        Assertion.isFalse(SurvivalWarService.instance.isUserJoinWar(userId), RPCErrorType.ErrorLegendWarLimit, "user %d is join survial war, not allowed to use firework skin", userId);
        Assertion.isFalse(SurvivalWarService.instance.isUserJoinWar(targetUserId), RPCErrorType.ErrorLegendWarLimit, "user %d is join survial war, not allowed to use firework skin", targetUserId);

        long now = Time.nowLong();
        String key = userId + "_" + targetUserId + "_" + gid;
        long lastUseTime = lastUseMap.containsKey(key) ? lastUseMap.get(key) : 0;
        Assertion.isTrue(lastUseTime + GlobalConf.instance.getFireworkLimit() * Time.Second < now, RPCErrorType.ErrorFrequentOperation, "user %d use %d frequency limit", userId, gid);
        lastUseMap.put(key, now);

        long expireTime = ItemConfManager.getInstance().getItemLevelConf(gid, level).getDuration() * count * Time.Second;
        List<CityBuff> buffs = CityBuffService.instance.findByOwnerId(CityBuff.class, targetUser.getId());
        CityBuff buff = null;
        for (CityBuff b : buffs) {
            if (GlobalType.isFireworkSkin(b.getGid())) {
                if (b.getGid() == gid) {
                    buff = b;
                } else {
                    CityBuffService.instance.delete(b);
                }
            }
        }
        if (buff == null) {
            buff = CityBuffService.instance.createBuff(targetUser.getId(), gid, 0, expireTime + now);
        } else {
            expireTime = Math.max(now, buff.getExpireTime()) + expireTime;
            buff.setExpireTime(expireTime);
        }
        buff.setDefaultSkin(true);
        CityBuffService.instance.update(buff);
        ScheduleEventManager.instance.submit(new FinishCityBuffEvent(targetUser.getId(), gid, buff.getExpireTime()));
        ScheduleEventManager.instance.submit(new SyncMapNodeViewEvent(targetUser.getCityNodeId()));

        //针对烟花道具附赠发放道具
        giveItemAfterUse(userId, gid,level,count);
        return null;
    }

    /**
     * 使用道具后依照道具的赠送配置执行返还，目前只是针对烟花道具Id生效
     * @param uid
     * @param gid
     */
    private void giveItemAfterUse(long uid, int gid, int level, int count ) {
        UserInfo user = AccountService.instance.getUserInfo(uid);
        ItemConf.ItemLevelConf conf = ItemConfManager.getInstance().getItemLevelConf(gid, level);
        //烟花道具给的道具返还部分
        if (!StringUtil.isNullOrTrimEmpty(conf.getEffectValue2())) {
            List<Reward> rewards = Collections.unmodifiableList(ConfUtil.parseRewardStr(conf.getEffectValue2()));
            RewardService.getInstance().giveRewards(user, rewards);
        }
    }

}
