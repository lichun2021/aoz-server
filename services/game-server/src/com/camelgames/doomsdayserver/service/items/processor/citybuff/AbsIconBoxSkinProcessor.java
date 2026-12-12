package com.camelgames.doomsdayserver.service.items.processor.citybuff;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.FinishCityBuffEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.UserAchieveService;
import com.camelgames.doomsdayserver.service.UserIconService;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public abstract class AbsIconBoxSkinProcessor extends UsableItemProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        //UserInfo user = AccountService.instance.getUserInfo(userId);
        Assertion.isTrue(count == 1, RPCErrorType.ErrorDataError, "user %d gid %d use item count is greater than one", userId, gid);
        MapNodeManager.getInstance().lockUser(userId);
        
        CityBuff buff = CityBuffService.instance.findBuff(userId, this.type());
        ItemLevelConf conf = ItemConfManager.getInstance().getItemLevelConf(gid, level);
        // 使用的gid如果已经是永久的，则兑换成金币
        if (buff != null && buff.getGid() == gid && buff.isPermanentSkin()) {
            int mojo = conf.getMojo() * count;
            List<Reward> rewards = Lists.newArrayList();
            rewards.add(new Reward(GlobalType.freeMojo, mojo));
            RewardService.getInstance().giveRewards(AccountService.instance.getUserInfo(userId), rewards);
            return rewards;
        }
        long expireTime = conf.getDuration() * count * Time.Second;

        List<CityBuff> buffs = CityBuffService.instance.findByOwnerId(CityBuff.class, userId);
        for (CityBuff cb : buffs) {
            if (GlobalType.isIconBoxSkin(cb.getGid())) {
                cb.setDefaultSkin(false);
                CityBuffService.instance.update(cb);
            }
        }

        if (buff == null) {
            if (expireTime < 0) {
                buff = CityBuffService.instance.createBuff(userId, gid, 0, 0);
                buff.setPermanentSkin(true);
            } else {
                buff = CityBuffService.instance.createBuff(userId, gid, 0, expireTime + Time.nowLong());
            }
        } else {
            if (expireTime < 0) {
                buff.setExpireTime(0);
                buff.setPermanentSkin(true);
            } else {
                expireTime = Math.max(Time.nowLong(), buff.getExpireTime()) + expireTime;
                buff.setExpireTime(expireTime);
            }
        }
        buff.setDefaultSkin(true);
        if (expireTime < 0) {
            buff.setPermanentSkin(true);
            buff.setExpireTime(-1L);
        }
        CityBuffService.instance.update(buff);
        ScheduleEventManager.instance.submit(new FinishCityBuffEvent(userId, gid, buff.getExpireTime()));

        WorldUserManager.getInstance().refreshUser(userId);
        CommonResponse.updateUserSimpleView(userId);
        UserIconService.instance.addIconBoxTip(userId, gid);
        CommonResponse.getUpdate(userId).iconBoxList = UserAchieveService.instance.getIconBoxs(userId);
        return null;
    }

    public Object directUse(long userId, int level) {
        return doUse(userId, this.type().id(), level, 1);
    }

    // 自动使用, 不佩戴
    public Object useWithoutWear(long userId, int gid, int level, int count) {
        Assertion.isTrue(count == 1, RPCErrorType.ErrorDataError, "user %d gid %d use item count is greater than one", userId, gid);
        MapNodeManager.getInstance().lockUser(userId);
        CityBuff buff = CityBuffService.instance.findBuff(userId, this.type());
        ItemLevelConf conf = ItemConfManager.getInstance().getItemLevelConf(gid, level);
        // 使用的gid如果已经是永久的，则兑换成金币
        if (buff != null && buff.getGid() == gid && buff.isPermanentSkin()) {
            int mojo = conf.getMojo() * count;
            List<Reward> rewards = Lists.newArrayList();
            rewards.add(new Reward(GlobalType.freeMojo, mojo));
            RewardService.getInstance().giveRewards(AccountService.instance.getUserInfo(userId), rewards);
            return rewards;
        }
        long expireTime = conf.getDuration() * count * Time.Second;

        CityBuff wearIconBoxSkin = null;
        List<CityBuff> buffs = CityBuffService.instance.findByOwnerId(CityBuff.class, userId);
        for (CityBuff cb : buffs) {
            if (GlobalType.isIconBoxSkin(cb.getGid()) && cb.isDefaultSkin()) {
                wearIconBoxSkin = cb;
                break;
            }
        }

        if (buff == null) {
            if (expireTime < 0) {
                buff = CityBuffService.instance.createBuff(userId, gid, 0, 0);
                buff.setPermanentSkin(true);
            } else {
                buff = CityBuffService.instance.createBuff(userId, gid, 0, expireTime + Time.nowLong());
            }
        } else {
            if (expireTime < 0) {
                buff.setExpireTime(0);
                buff.setPermanentSkin(true);
            } else {
                expireTime = Math.max(Time.nowLong(), buff.getExpireTime()) + expireTime;
                buff.setExpireTime(expireTime);
            }
        }
        CityBuffService.instance.update(buff);
        if (wearIconBoxSkin == null) {
            // 当前没有佩戴的头像框
            Optional<CityBuff> minExpireIconBoxSkin = buffs.stream()
                    .filter(b -> GlobalType.isIconBoxSkin(b.getGid()) && b.getExpireTime() > 0)
                    .sorted(Comparator.comparingInt(CityBuff::getExpireTimeInt))
                    .findFirst();
            if (minExpireIconBoxSkin.isPresent()) {
                buff = minExpireIconBoxSkin.get();
            }
            buff.setDefaultSkin(true);
            if (expireTime < 0) {
                buff.setPermanentSkin(true);
                buff.setExpireTime(-1L);
            }
            CityBuffService.instance.update(buff);
            ScheduleEventManager.instance.submit(new FinishCityBuffEvent(userId, gid, buff.getExpireTime()));
        }
        WorldUserManager.getInstance().refreshUser(userId);
        CommonResponse.updateUserSimpleView(userId);
        UserIconService.instance.addIconBoxTip(userId, gid);
        CommonResponse.getUpdate(userId).iconBoxList = UserAchieveService.instance.getIconBoxs(userId);
        return new Object();
    }
}
