package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.WebPaymentInvitationActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserWebPaymentInvitationActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserWebPaymentInvitationRecord;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.WebPaymentInvitationActivityManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class ProcessWebPaymentInvitationEvent extends ScheduleEvent {

    private long activityId;

    public ProcessWebPaymentInvitationEvent(long activityId, long delay) {
        super(delay);
        this.activityId = activityId;
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + activityId;
    }

    @Override
    public void exec() {
        WebPaymentInvitationActivityConf conf = WebPaymentInvitationActivityManager.instance.getActById(activityId);
        if (Time.nowInt() < (conf.getBase().getEndTime() + 600)) {
            int point = conf.getPoint();
            Map<Long, Integer> addScore = Maps.newHashMap();
            List<UserWebPaymentInvitationRecord> userRecords = WebPaymentInvitationActivityManager.instance.queryUnprocessedRecord(activityId);
            for (UserWebPaymentInvitationRecord userRecord : userRecords) {
                if (addScore.containsKey(userRecord.getInviteByUserId())) {
                    addScore.put(userRecord.getInviteByUserId(), addScore.get(userRecord.getInviteByUserId()) + point);
                } else {
                    addScore.put(userRecord.getInviteByUserId(), point);
                }
            }
            addScore.forEach((k, v) -> {
                UserInfo user = AccountService.instance.getUserInfo(k);
                if (user != null) {
                    UserWebPaymentInvitationActivity activity = WebPaymentInvitationActivityManager.instance.getUserWebPaymentInvitationActivity(k, conf.getBase().getId());
                    if (activity == null) {
                        activity = WebPaymentInvitationActivityManager.instance.createUserWebPaymentInvitationActivity(k, conf.getBase().getId());
                    }
                    int beforeScore = activity.getCurrentPoint();
                    activity.setCurrentPoint(activity.getCurrentPoint() + v);
                    int afterScore = activity.getCurrentPoint();
                    Set<Integer> rewardPoint = sendRewardMail(user, conf, beforeScore, afterScore);
                    activity.addRewardPoint(rewardPoint);
                    ActivityService.instance.update(activity);
                }
            });
            for (UserWebPaymentInvitationRecord userRecord : userRecords) {
                userRecord.setProcessed(true);
                ActivityService.instance.update(userRecord);
            }
            ScheduleEventManager.instance.submit(new ProcessWebPaymentInvitationEvent(conf.getBase().getId(), 10 * Time.Second));
        }
    }

    private Set<Integer> sendRewardMail(UserInfo user, WebPaymentInvitationActivityConf conf, int beforeScore, int afterScore) {
        Set<Integer> rewardPoint = Sets.newHashSet();
        List<WebPaymentInvitationActivityConf.InvitationConf> invitationConfs = conf.getInvitationConfs();
        String title = conf.getBase().getTitle(user.getLanguage());
        String content = conf.getBase().getDesc(user.getLanguage());
        for (WebPaymentInvitationActivityConf.InvitationConf invitationConf : invitationConfs) {
            if (invitationConf.getPoint() > beforeScore && invitationConf.getPoint() <= afterScore) {
                String formatContent = content.replace("$0", String.valueOf(invitationConf.getPoint()));
                WebPaymentInvitationActivityManager.instance.sendWebPaymentInvitationMail(user, title, formatContent, invitationConf.getBonusReward());
                rewardPoint.add(invitationConf.getOrder());
            }
        }
        return rewardPoint;
    }
}
