package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.ServerEnums;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.AccumulateWebActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.AccumulateWebActivityConf.AccumulateWebConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserAccumulateWebPayActivity;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.bean.mail.SysMail;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.TextService;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.google.common.collect.Lists;

import java.util.List;

public class AccumulateWebActivityManager extends CommonActivityManager {

    public static AccumulateWebActivityManager instance;

    public AccumulateWebActivityManager() {
        instance = this;
    }

    @Override
    public GameEnums.ActivityType getType() {
        return GameEnums.ActivityType.AccumulateWebPayment;
    }

    @Override
    protected AccumulateWebActivityConf createConf(ActivityBaseConf newConf) {
        return new AccumulateWebActivityConf();
    }

    public AccumulateWebActivityConf getCurrentActConf() {
        for (CommonActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                return (AccumulateWebActivityConf) conf;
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

    public void processWebPay(UserInfo user, int payAmount, String channel) {
        AccumulateWebActivityConf conf = getCurrentActConf();
        if (conf != null) {
            List<AccumulateWebConf> webConfs = conf.getAccumulateWebConfs().get(channel);
            if (webConfs != null) {
                UserAccumulateWebPayActivity activity = getUserAccumulateWebActivity(user.getId(), conf.id());
                if (activity == null) {
                    activity = createUserAccumulateWebActivity(user.getId(), conf.id());
                }
                int oldAmount = activity.getPayAmount();
                int newAmount = activity.getPayAmount() + payAmount;
                activity.setLastPayAmount(oldAmount);
                activity.setPayAmount(newAmount);
                ActivityService.instance.update(activity);
                for (AccumulateWebConf webConf : webConfs) {
                    if (oldAmount < webConf.getMojo() && newAmount >= webConf.getMojo()) {
                        String title = conf.getBase().getTitle(user.getLanguage());
                        String content = conf.getBase().getDesc(user.getLanguage());
                        String formatContent = content.replace("$", String.valueOf(webConf.getMojo()));
                        sendAccumulateWebMail(user, title, formatContent, webConf.getBonusReward());
                    }
                }
            }
        }
    }

    public UserAccumulateWebPayActivity getUserAccumulateWebActivity(long userId, long activityId) {
        return ActivityService.instance.getUserActivityByActivityId(UserAccumulateWebPayActivity.class, userId, activityId);
    }

    private UserAccumulateWebPayActivity createUserAccumulateWebActivity(long userId, long activityId) {
        UserAccumulateWebPayActivity activity = new UserAccumulateWebPayActivity();
        activity.setUserId(userId);
        activity.setActivityId(activityId);
        activity.setLastPayAmount(0);
        activity.setPayAmount(0);
        ActivityService.instance.create(activity);
        return activity;
    }

    public void sendAccumulateWebMail(UserInfo user, String title, String content, List<Reward> rewards) {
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
