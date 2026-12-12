package com.camelgames.doomsdayserver.service.items.processor.citybuff;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.cycle.CycleGroupRankActivityConf;
import com.camelgames.doomsdayserver.bean.activity.cycle.GroupConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.FinishCityBuffEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.UserIconService;
import com.camelgames.doomsdayserver.service.activity.cycle.CycleGroupRankActManager;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public abstract class AbsSkinProcessor extends UsableItemProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        Assertion.isTrue(count == 1, RPCErrorType.ErrorDataError, "user %d gid %d use item count is greater than one", userId, gid);

        CityBuff cityBuff = CityBuffService.instance.findBuff(userId, this.type());
        // 使用的gid如果已经是永久的，则兑换成金币
        if (cityBuff != null && isTargetGid(cityBuff.getGid()) && cityBuff.getGid() == gid && cityBuff.isPermanentSkin()) {
            ItemConf conf = ItemConfManager.getInstance().getItemConf(cityBuff.getGid());
            int mojo = conf.getLevelConf(level).getMojo() * count;
            List<Reward> rewards = Lists.newArrayList();
            rewards.add(new Reward(GlobalType.freeMojo, mojo));
            RewardService.getInstance().giveRewards(AccountService.instance.getUserInfo(userId), rewards);
            return rewards;
        }
        List<CityBuff> buffs = CityBuffService.instance.findByOwnerId(CityBuff.class, user.getId());
        for (CityBuff buff : buffs) {
            if (isTargetGid(buff.getGid())) {
                buff.setDefaultSkin(false);
                CityBuffService.instance.update(buff);
            }
        }

        long expireTime = getExpireTime(gid, level, count, params);
        if (cityBuff == null) {
            if (expireTime >= 0) {
                expireTime = expireTime + Time.nowLong();
            }
            cityBuff = CityBuffService.instance.createBuff(userId, gid, 0, expireTime);
        } else {
            if (expireTime >= 0) {
                expireTime = Math.max(Time.nowLong(), cityBuff.getExpireTime()) + expireTime;
            }
            cityBuff.setExpireTime(expireTime);
        }
        cityBuff.setDefaultSkin(true);
        if (expireTime < 0) {
            cityBuff.setPermanentSkin(true);
            cityBuff.setExpireTime(-1L);
        }
        CityBuffService.instance.update(cityBuff);
        if (!cityBuff.isPermanentSkin()) {
            ScheduleEventManager.instance.submit(new FinishCityBuffEvent(userId, gid, cityBuff.getExpireTime()));
        }
        onUsed(user);
        WorldUserManager.getInstance().refreshUser(userId);
        CityService.instance.syncCitySkinToBattleSvr(user.getId(), gid);
        if (GlobalType.isChatSkin(gid)) {
            UserIconService.instance.removeChatSkinTip(userId, gid);
            CommonResponse.getUpdate(userId).chatSkinList = CityService.instance.getViewChatSkin(user);
        }
        return null;
    }

    protected long getExpireTime(int gid, int level, int count, Object... params) {
        long expireTime = ItemConfManager.getInstance().getItemLevelConf(gid, level).getDuration() * count * Time.Second;
        if (gid == GlobalType.itemTitleStrongCommander.id() || gid == GlobalType.itemTitleEliteCommander.id()) {
            CycleGroupRankActivityConf activity = CycleGroupRankActManager.instance.getCurrentActivity();
            if (activity != null) {
                GroupConf currentConf = activity.getCurrentGroup();
                GroupConf nextConf = activity.getNextGroupConfByState();
                if (currentConf != null && nextConf != null) {
                    int currentTaskTimeInSecond = activity.getGroupAllTaskTime(currentConf);
                    int nextTaskTimeInSecond = activity.getGroupAllTaskTime(nextConf);
                    if (currentTaskTimeInSecond < nextTaskTimeInSecond) {
                        long addTime = 1000L * (nextTaskTimeInSecond - currentTaskTimeInSecond);
                        expireTime += addTime;
                        LoggerService.debug("add cycle group buff time! addTime={}, current group id={}, next group id={}", addTime, currentConf.getId(),
                                nextConf.getId());
                    }
                }
            }
        }
        return expireTime;
    }

    abstract protected boolean isTargetGid(int gid);

    abstract protected void onUsed(UserInfo user);
}
