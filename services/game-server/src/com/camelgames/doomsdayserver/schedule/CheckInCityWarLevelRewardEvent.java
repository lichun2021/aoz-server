package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.ActivityInCitywarState;
import com.camelgames.doomsdayserver.bean.activity.common.InCityWarActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserIncityWarActivity;
import com.camelgames.doomsdayserver.configs.InCityWarActivityLevelRewardConf;
import com.camelgames.doomsdayserver.service.InCityWarActivityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.activity.common.InCityWarActivityManager;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 城内战补发巨炮等级奖励
 */
public class CheckInCityWarLevelRewardEvent extends ScheduleEvent {
    
    private final long activityId;

    public CheckInCityWarLevelRewardEvent(long activityId, long delay) {
        super(delay);
        this.activityId = activityId;
    }

    @Override
    public void exec() {
        InCityWarActivityConf conf = InCityWarActivityManager.instance.getActivity(activityId);
        if (conf == null) {
            LoggerService.error("CheckInCityWarLevelRewardEvent can not find InCityWarActivityConf. activityId %d", activityId);
            return;
        }
        ActivityInCitywarState state = InCityWarActivityService.instance.findOrCreateInCityWarState(activityId, conf.getGroupId());
        if (state.getTop10MailTime() <= 0) {
            state.setTop10MailTime(Time.nowLong());
            InCityWarActivityService.instance.update(state);
            InCityWarActivityService.instance.createTop10MailInfo(activityId);
            LoggerService.debug("CheckInCityWarLevelRewardEvent activity {} send inCityWar top10 mail.", activityId);
        }
        if (conf.getLevelRewardConfs().isEmpty()) {
            LoggerService.error("CheckInCityWarLevelRewardEvent activity {} InCityWarActivityLevelRewardConf is null.", activityId);
            return;
        }
        if (state.getLevelRewardTime() <= 0) {
            state.setLevelRewardTime(Time.nowLong());
            InCityWarActivityService.instance.update(state);
            List<UserIncityWarActivity> userIncityWarActivities = InCityWarActivityService.instance.findNotReceiveAllLevelRewardUser(activityId);
            for (UserIncityWarActivity userIncityWarActivity : userIncityWarActivities) {
                long userId = userIncityWarActivity.getUserId();
                List<Reward> rewards = Lists.newArrayList();
                List<InCityWarActivityLevelRewardConf> levelRewardConfs = conf.getLevelRewardConfs();
                // 1级的奖励算免费送的, 巨炮等级不够第二个奖励的等级就不发免费奖励
                InCityWarActivityLevelRewardConf minLevelConf = levelRewardConfs.stream()
                        .sorted(Comparator.comparingInt(InCityWarActivityLevelRewardConf::getLevel))
                        .collect(Collectors.toList()).get(1);
                if (userIncityWarActivity.getWeaponLevel() + 1 >= minLevelConf.getLevel()) {
                    for (InCityWarActivityLevelRewardConf levelRewardConf : levelRewardConfs) {
                        if (userIncityWarActivity.getWeaponLevel() + 1 < levelRewardConf.getLevel()
                                || userIncityWarActivity.hasLevelReward(levelRewardConf.getLevel())) {
                            continue;
                        }
                        userIncityWarActivity.addLevelReward(levelRewardConf.getLevel());
                        rewards = RewardUtil.combine(rewards, levelRewardConf.getRewards());
                    }
                }
                userIncityWarActivity.setLevelRewardTime(Time.nowLong());
                InCityWarActivityService.instance.update(userIncityWarActivity);
                if (!rewards.isEmpty()) {
                    WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
                    Mails.sendInCityWarActivityLevelReward(user, conf, rewards);
                }
            }
            LoggerService.debug("CheckInCityWarLevelRewardEvent activity {} send inCityWar level reward size={}", activityId, userIncityWarActivities.size());
        }
    }

    @Override
    public String getId() {
        return String.format("%s_%d", this.getClass().getName(), activityId);
    }
}
