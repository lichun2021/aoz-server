package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.ItemViewType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.KillMonsterExtraActivityConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewItemExtra;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.ActivityItemInterface;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class KillMonsterExtraActivityManager extends CommonActivityManager implements ActivityItemInterface {
    public static KillMonsterExtraActivityManager instance;

    public KillMonsterExtraActivityManager() {
        instance = this;
    }

    @Override
    public ActivityType getType() {
        return ActivityType.killMonsterExtra;
    }


    @Override
    public boolean isExpiredTime(int itemGid) {
        Map<Integer, Boolean> itemResult = new HashMap<>();
        for (CommonActivityConf commConf : activityList) {
            KillMonsterExtraActivityConf conf = (KillMonsterExtraActivityConf) commConf;
            if (conf.timeIsInActivity(Time.nowInt())) { // 还在活动期间，不过期
                Map<Integer, Integer> expiredItem = conf.getExpiredItem();
                for (Entry<Integer, Integer> entry : expiredItem.entrySet()) {
                    if (entry.getKey() == itemGid) {
                        LoggerService.debug("KillMonsterExtraActivityManager activityId:"+conf.getBase().getId()+" beginTime:"+conf.getBase().getBeginTime()+" endTime:"+conf.getBase().getEndTime()+
                                " gid:"+entry.getKey()+" expired:"+entry.getValue()+" not expired during activity");
                        itemResult.put(itemGid, false); // 不需要过期，或还在活动期间，不过期
                    }
                }
            }
            else {
                Map<Integer, Integer> expiredItem = conf.getExpiredItem();
                for (Entry<Integer, Integer> entry : expiredItem.entrySet()) {
                    if (entry.getKey() == itemGid && entry.getValue() == 1) { // 需要过期
                        if (itemResult.containsKey(itemGid) && itemResult.get(itemGid) == false) continue; // 尚有处于活动期间的活动，这个道具不过期
                        else {
                            LoggerService.debug("KillMonsterExtraActivityManager activityId:"+conf.getBase().getId()+" beginTime:"+conf.getBase().getBeginTime()+" endTime:"+conf.getBase().getEndTime()+
                                    " gid:"+entry.getKey()+" expired:"+entry.getValue()+" expired out of activity");
                            itemResult.put(itemGid, true);
                        }
                    }
                }
            }
        }
        if (itemResult.containsKey(itemGid) && itemResult.get(itemGid) == true) { // 最终确定需要过期
            LoggerService.debug("KillMonsterExtraActivityManager gid:"+itemGid+" finally expired.");
            return true;
        }
        return false;
    }
    
    @Override
    public ViewItemExtra getActivityItemType(int itemGid) {
        if (itemGid != GlobalType.itemDetectorFragment.id()) {
            return ViewItemExtra.of(ItemViewType.unknownItem);    
        }
        for (CommonActivityConf commConf : activityList) {
            KillMonsterExtraActivityConf conf = (KillMonsterExtraActivityConf) commConf;
            if (conf.timeIsInActivity(Time.nowInt())) {
                Map<Integer, Integer> expiredItem = conf.getExpiredItem();
                for (Entry<Integer, Integer> entry : expiredItem.entrySet()) {
                    if (entry.getKey() == itemGid && entry.getValue() == 1)
                        return ViewItemExtra.of(ItemViewType.None, conf.getBase().getId(), conf.getBase().getEndTime());
                }
            }
        }
        return ViewItemExtra.of(ItemViewType.None); // 必须返回none，客户端才会走一般道具的逻辑，碎片才能正常合成
    }
    
    public List<Reward> getReward(int monsLevel) {
        List<Reward> rewards = new ArrayList<Reward>();
        List<Long> activityIds = new ArrayList<>(); //生效的活动id列表
        try {
            for (CommonActivityConf commConf : activityList) {
                KillMonsterExtraActivityConf conf = (KillMonsterExtraActivityConf) commConf;
                if (conf.timeIsInActivity(Time.nowInt())) {
                    List<Reward> rr = conf.getRewards(monsLevel);
                    if (rr.size() > 0) {
                        rewards.addAll(rr);
                        activityIds.add(conf.getBase().getId());
                    }
                }
            }
        } catch (Exception e) {
            LoggerService.error("KillMonsterExtraActivityManager.getReward error. monsLevel:" + monsLevel, e);
        }
        if (rewards.size() > 0) {
            rewards = RewardUtil.combine(rewards);
            LoggerService.debug("KillMonsterExtraActivityManager getReward!  monsLevel:{}, reward:{}, activity: {}", monsLevel, RewardUtil.to(rewards),
                    StringUtils.join(activityIds, ","));
        }
        return rewards;
    }

    public List<Reward> getActivityRewardsForShow(long actId) {
        List<Reward> rewardList = Lists.newArrayList();
        try {
            for (CommonActivityConf commConf : activityList) {
                KillMonsterExtraActivityConf conf = (KillMonsterExtraActivityConf) commConf;
                if (conf.getBase().getId() == actId) {
                    for (Reward reward : conf.getStringRewardMap().values()) {
                        rewardList.add(reward);
                    }
                    return rewardList;
                }
            }
        } catch (Exception e) {
            LoggerService.error("KillMonsterExtraActivityManager.getActivityRewardsForShow error. actId:{}", actId, e);
        }
        return rewardList;

    }

    public int getBtnVisiable(long actId) {
        try {
            for (CommonActivityConf commConf : activityList) {
                KillMonsterExtraActivityConf conf = (KillMonsterExtraActivityConf) commConf;
                if (conf.getBase().getId() == actId) {
                    return conf.getBtnVisiable();
                }
            }
        } catch (Exception e) {
            LoggerService.error("KillMonsterExtraActivityManager.getBtnVisiable error. actId:{}", actId, e);
        }
        return 0;

    }

}
