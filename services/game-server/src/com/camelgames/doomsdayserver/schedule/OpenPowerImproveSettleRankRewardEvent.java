package com.camelgames.doomsdayserver.schedule;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserPowerImproveActRank;
import com.camelgames.doomsdayserver.bean.activity.common.OpenPowerImproveConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.OpenPowerImproveActivityService;
import com.camelgames.doomsdayserver.service.activity.common.OpenPowerImproveRank;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.AbsIconBoxSkinProcessor;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.effects.IconBoxEffect17Processor;
import com.google.common.collect.Lists;

public class OpenPowerImproveSettleRankRewardEvent extends ScheduleEvent {

    OpenPowerImproveConf conf;
    long activityId;
    Map<Long, OpenPowerImproveRank> rewards;
    boolean firstRecursion;

    @Override
    public String getId() {
        return String.format("%s_%d", this.getClass().getName(), activityId);
    }

    public OpenPowerImproveSettleRankRewardEvent(OpenPowerImproveConf conf, Map<Long, OpenPowerImproveRank> rewards,
            long delay, boolean firstRecursion) {
        super(delay);
        this.conf = conf;
        this.activityId = conf.getBase().getId();
        this.rewards = rewards;
        this.firstRecursion = firstRecursion;
    }

    @Override
    public void exec() {
        if (firstRecursion || rewards == null) {
            OpenPowerImproveActivityService.instance.createTop10BroadcastMail(conf);
            rewards = OpenPowerImproveActivityService.instance.getRankUserReward(activityId);
        }
        int send = 0;
        List<Long> copyUserIds = new ArrayList<>(rewards.keySet());
        List<Long> sendUserIds = new ArrayList<>();
        while (copyUserIds.size() > 0) {
            long userId = copyUserIds.remove(0);
            OpenPowerImproveRank rank = rewards.remove(userId);
            UserPowerImproveActRank info = OpenPowerImproveActivityService.instance.findInfo(userId, activityId);
            if (info.isRankRewarded())
                continue;
            List<Reward> rewardsExcludeInconBox = Lists.newArrayList();
            for (Reward reward : rank.rewards) {
                if (reward.getId() == GlobalType.itemIconBoxEffect17.id()) {
                    directUseIconBox(userId, reward);
                } else {
                    rewardsExcludeInconBox.add(reward);
                }
            }
            OpenPowerImproveActivityService.instance.sendRankRewardMail(userId, conf, rewardsExcludeInconBox, rank.rank,
                    rank.score);
            info.setRankRewarded(true);
            OpenPowerImproveActivityService.instance.update(info);
            sendUserIds.add(userId);
            send++;
        }
        LoggerService.debug("OpenPowerImproveSettleRankRewardEvent send star rank reward mail send {} userIds {}", send,
                sendUserIds);
        if (rewards.size() > 0) {
            ScheduleEventManager.instance.submit(new OpenPowerImproveSettleRankRewardEvent(conf, rewards, 0, false));
        } else {
            OpenPowerImproveActivityService.instance.setRankRewardSent(activityId);
        }
    }

    public void directUseIconBox(long userId, Reward reward) {
        AbsIconBoxSkinProcessor processor = new IconBoxEffect17Processor();
        processor.directUse(userId, reward.getLevel());
        RewardLog rewardLog = new RewardLog(processor.type().getId(), reward.getLevel(), 1);
        rewardLog.setLogName("OpenPowerIconBox");
        RequestContext.addRewardLog(userId, rewardLog);
    }

}
