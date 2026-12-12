package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.ExpireNotificationActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.ExpireNotificationActivityConf.SubNotificationActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserExpireNotificationActivity;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ViewActivityExpireNotification;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.List;

public class ExpireNotificationActivityManager extends CommonActivityManager {

    public static ExpireNotificationActivityManager instance;

    public ExpireNotificationActivityManager() {
        instance = this;
    }

    @Override
    public GameEnums.ActivityType getType() {
        return GameEnums.ActivityType.ExpireNotification;
    }

    @Override
    protected ExpireNotificationActivityConf createConf(ActivityBaseConf newConf) {
        return new ExpireNotificationActivityConf();
    }
    public ExpireNotificationActivityConf getCurrentActConf() {
        for (CommonActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                return (ExpireNotificationActivityConf) conf;
            }
        }
        return null;
    }

    @Override
    protected void syncCreateActivityExhibition(CommonActivityConf conf) {
    }

    @Override
    protected void syncUpdateActivityExhibition(CommonActivityConf conf) {
    }

    @Override
    protected void syncDeleteActivityExhibition(CommonActivityConf conf) {
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameEnums.GameLanguage language) {
        return Lists.newArrayList();
    }

    public ViewActivityExpireNotification getExpireNotifications(long userId, GameEnums.GameLanguage language) {
        ExpireNotificationActivityConf curr = getCurrentActConf();
        List<ViewActivityExpireNotification> notifications = Lists.newArrayList();
        long now = Time.nowLong();
        int date = Time.getDate(now);
        if (curr != null) {
            UserExpireNotificationActivity userExpireNotificationActivity = getUserExpireActivity(userId, curr.id());
            if (!userExpireNotificationActivity.reachDailyLimit(date)) {
                for (SubNotificationActivityConf subtask : curr.getSubtasks()) {
                    if (Time.close(now, subtask.getEndTime())) {
                        if (curr.getType() == GameEnums.ExpireNotificationType.ActivityExpireNotification.id()) {
                            if (userExpireNotificationActivity.needNotification(date, subtask.getId())) {
                                String expireText = curr.getBase().getl10nTextNull(String.valueOf(subtask.getId()), language);
                                ViewActivityExpireNotification notification = generateNotification(expireText, subtask, curr.getTheme());
                                notifications.add(notification);
                            }
                        } else if (curr.getType() == GameEnums.ExpireNotificationType.ItemExpireNitification.id()) {
                            if (userExpireNotificationActivity.needItemNotification(date, subtask.getId())) {
                                String expireText = curr.getBase().getl10nTextNull(String.valueOf(subtask.getId()), language);
                                ViewActivityExpireNotification notification = generateNotification(expireText, subtask, curr.getTheme());
                                notifications.add(notification);
                            }
                        }
                    }
                }
                ViewActivityExpireNotification notification = null;
                for (ViewActivityExpireNotification item : notifications) {
                    if (notification != null) {
                        if (notification.id != GameEnums.ActivityType.ExpeditionWar.id() && item.id < notification.id) {
                            notification = item;
                        }
                    } else {
                        notification = item;
                    }
                }
                return notification;
            }
        }
        return null;
    }

    private ViewActivityExpireNotification generateNotification(String expireText, SubNotificationActivityConf subtask, int theme) {
        ViewActivityExpireNotification notification = new ViewActivityExpireNotification();
        notification.id = subtask.getId();
        notification.theme = theme;
        notification.endTime = subtask.getEndTime();
        notification.expireText = expireText;
        notification.icon = subtask.getIcon();
        notification.jump = subtask.getJump();
        return notification;
    }

    public void recordPay(long userId, GameEnums.PaymentType type) {
        ExpireNotificationActivityConf curr = getCurrentActConf();
        if (curr != null) {
            UserExpireNotificationActivity activity = getUserExpireActivity(userId, curr.id());
            for (SubNotificationActivityConf conf : curr.getSubtasks()) {
                if (conf.isPaymentType() && type.id() == conf.getObject()) {
                    activity.recordAchieve(conf.getId());
                    ActivityService.instance.update(activity);
                }
            }
        }
    }

    public void recordItem(long userId, int gid, int count) {
        ExpireNotificationActivityConf curr = getCurrentActConf();
        if (curr != null) {
            UserExpireNotificationActivity activity = getUserExpireActivity(userId, curr.id());
            for (SubNotificationActivityConf conf : curr.getSubtasks()) {
                if (!conf.isPaymentType() && gid == conf.getObject()) {
                    activity.recordAchieve(conf.getId());
                    activity.recordCount(conf.getId(), count);
                    ActivityService.instance.update(activity);
                }
            }
        }
    }

    public UserExpireNotificationActivity getUserExpireActivity(long userId, long activityId) {
        UserExpireNotificationActivity userExpireNotificationActivity = ActivityService.instance.getUserActivityByActivityId(UserExpireNotificationActivity.class, userId, activityId);
        if (userExpireNotificationActivity == null) {
            userExpireNotificationActivity = new UserExpireNotificationActivity();
            userExpireNotificationActivity.setUserId(userId);
            userExpireNotificationActivity.setActivityId(activityId);
            ActivityService.instance.create(userExpireNotificationActivity);
        }
        return userExpireNotificationActivity;
    }

}
