package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.common.SurpriseBoxNewActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserSurpriseBoxNewActivity;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.SurpriseBoxNewService;
import com.camelgames.doomsdayserver.service.activity.common.SurpriseBoxNewActivityManager;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.List;
import java.util.Map;

public class SendSurpriseBoxNewActivityMailEvent extends ScheduleEvent {

    public int day;

    public long activityId;

    public SendSurpriseBoxNewActivityMailEvent(long delay, long activityId, int day) {
        super(delay);
        this.activityId = activityId;
        this.day = day;
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + activityId;
    }

    @Override
    public void exec() {
        SurpriseBoxNewActivityConf conf = SurpriseBoxNewActivityManager.instance.getActById(activityId);
        int trueDay = Time.getDaysToNow(conf.getBase().getBeginTime());
        LoggerService.debug("start send surprise box activity mail. activityId: {}, day:{}, trueDay: {}", activityId, day, trueDay);
        if (trueDay == day) {
            String sql = "select * from " + UserSurpriseBoxNewActivity.EntryTableName + " where activity_id=?";
            List<UserSurpriseBoxNewActivity> userActivities = SurpriseBoxNewService.getInstance().getStorageManager().getDbTool().queryList(sql, UserSurpriseBoxNewActivity.class, new Object[] { activityId });
            for (UserSurpriseBoxNewActivity userActivity : userActivities) {
                WorldUser user = WorldUserManager.getInstance().get(userActivity.getUserId());
                if (user != null && user.getCityLevel() >= conf.getCityLevel()) {
                    Map<Integer, Integer> status = userActivity.getStatus().get(trueDay - 1);
                    String title = conf.getBase().getl10nText(conf.rewardMailTitle, user.getLanguage());
                    String content = conf.getBase().getl10nText(conf.rewardMailContent, user.getLanguage());
                    if (status != null) {
                        List<Reward> rewards = Lists.newArrayList();
                        status.forEach((k, v) -> {
                            if (v == GameEnums.ActivityTaskStatus.finished.id()) {
                                List<Reward> rewardList = conf.getSubTaskConfMap().get(k).getRewards();
                                rewards.addAll(rewardList);
                            }
                        });
                        if (!rewards.isEmpty()) {
                            Mails.sendSurpriseBoxNewRewardMail(user.getId(), user.getLanguage(), title, content, RewardUtil.combine(rewards));
                        }
                    }
                }
            }
            LoggerService.debug("send surprise box activity mail success. day:{}, trueDay:{}", day, trueDay);
            if (conf.getBase().getEndTime() > Time.nowInt()) {
                ScheduleEventManager.instance.submit(new SendSurpriseBoxNewActivityMailEvent(Time.Minute, activityId, trueDay + 1));
            }
        } else {
            if (conf.getBase().getEndTime() > Time.nowInt()) {
                ScheduleEventManager.instance.submit(new SendSurpriseBoxNewActivityMailEvent(Time.Minute, activityId, trueDay + 1));
            }
        }
    }
}
