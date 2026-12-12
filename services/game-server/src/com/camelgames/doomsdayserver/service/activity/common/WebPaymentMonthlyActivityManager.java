package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.ServerEnums;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.WebPaymentMonthlyActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserWebPaymentMonthlyActivity;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.bean.mail.SysMail;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.TextService;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.google.common.collect.Lists;

import java.util.List;

public class WebPaymentMonthlyActivityManager extends CommonActivityManager {

    public static WebPaymentMonthlyActivityManager instance;

    public WebPaymentMonthlyActivityManager() {
        instance = this;
    }

    @Override
    public GameEnums.ActivityType getType() {
        return GameEnums.ActivityType.WebPaymentMonthly;
    }

    @Override
    protected WebPaymentMonthlyActivityConf createConf(ActivityBaseConf newConf) {
        return new WebPaymentMonthlyActivityConf();
    }

    public WebPaymentMonthlyActivityConf getCurrentActConf() {
        for (CommonActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                return (WebPaymentMonthlyActivityConf) conf;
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

    public void processWebPay(UserInfo user, boolean login, String channel) {
        WebPaymentMonthlyActivityConf conf = getCurrentActConf();
        if (conf != null) {
            List<Reward> rewards;
            if (login) {
                rewards = conf.getLoginReward();
            } else {
                rewards = conf.getPurchaseRewardMap().get(channel);
            }
            if (rewards != null) {
                String title = conf.getBase().getTitle(user.getLanguage());
                String content = conf.getBase().getDesc(user.getLanguage());
                UserWebPaymentMonthlyActivity activity = getUserWebPaymentMonthlyActivity(user.getId(), conf.id());
                if (login && !activity.isWebLoginReward()) {
                    activity.setWebLoginReward(true);
                    sendWebPaymentMonthlyMail(user, title, content, rewards);
                    ActivityService.instance.update(activity);
                } else if (!login && !activity.isWebPurchaseReward()) {
                    activity.setWebPurchaseReward(true);
                    sendWebPaymentMonthlyMail(user, title, content, rewards);
                    ActivityService.instance.update(activity);
                }
            }
        }
    }

    public UserWebPaymentMonthlyActivity getUserWebPaymentMonthlyActivity(long userId, long activityId) {
        UserWebPaymentMonthlyActivity activity = ActivityService.instance.getUserActivityByActivityId(UserWebPaymentMonthlyActivity.class, userId, activityId);
        if (activity == null) {
            activity = new UserWebPaymentMonthlyActivity();
            activity.setUserId(userId);
            activity.setActivityId(activityId);
            activity.setWebLoginReward(false);
            activity.setWebPurchaseReward(false);
            ActivityService.instance.create(activity);
        }
        return activity;
    }

    public void sendWebPaymentMonthlyMail(UserInfo user, String title, String content, List<Reward> rewards) {
        SysMail mail = new SysMail();
        mail.setReceiver(user.getId());
        mail.setUserId(user.getId());
        mail.setMailType(GameEnums.MailType.SysAnno);
        MailText titleText = TextService.instance.createMailText(ServerEnums.MailTextType.Title, user.getLanguage(), title);
        mail.setTitle(titleText.getId());
        MailText contentText = TextService.instance.createMailText(ServerEnums.MailTextType.Content, user.getLanguage(), content);
        mail.setContent(contentText.getId());
        mail.setStart(0);
        mail.setEnd(0);
        mail.setReward(RewardUtil.toList(rewards));
        MailService.instance.createRewardMail(mail);
    }
}
