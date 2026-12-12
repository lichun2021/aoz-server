package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.ServerEnums;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.WebPaymentInvitationActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserWebPaymentInvitationActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserWebPaymentInvitationByInfo;
import com.camelgames.doomsdayserver.bean.activity.user.UserWebPaymentInvitationRecord;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.bean.mail.SysMail;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGsWebPaymentInvitation;
import com.camelgames.doomsdayserver.schedule.ProcessWebPaymentInvitationEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.SSOService;
import com.camelgames.doomsdayserver.service.TextService;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.messages.internalrpc.RPCSSOInviteByUser;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.List;

public class WebPaymentInvitationActivityManager extends CommonActivityManager {

    public static WebPaymentInvitationActivityManager instance;

    public WebPaymentInvitationActivityManager() {
        instance = this;
    }

    @Override
    public GameEnums.ActivityType getType() {
        return GameEnums.ActivityType.WebPaymentInvitation;
    }

    @Override
    protected WebPaymentInvitationActivityConf createConf(ActivityBaseConf newConf) {
        return new WebPaymentInvitationActivityConf();
    }

    public WebPaymentInvitationActivityConf getCurrentActConf() {
        for (CommonActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                return (WebPaymentInvitationActivityConf) conf;
            }
        }
        return null;
    }

    public WebPaymentInvitationActivityConf getActById(long activityId) {
        for (CommonActivityConf act : this.activityList) {
            if (act.getBase().getId() == activityId) {
                return (WebPaymentInvitationActivityConf) act;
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

    @Override
    protected void onAddOrUpdateConf(CommonActivityConf conf) {
        ProcessWebPaymentInvitationEvent event = new ProcessWebPaymentInvitationEvent(conf.getBase().getId(), Time.Minute);
        if (!ScheduleEventManager.instance.hasFuture(event.getId())) {
            ScheduleEventManager.instance.submit(event);
        }
    }

    public void processInvitation(UserInfo user, String invitationCode) {
        if (invitationCode != null) {
            WebPaymentInvitationActivityConf conf = WebPaymentInvitationActivityManager.instance.getCurrentActConf();
            if (conf != null) {
                try {
                    RPCSSOInviteByUser.Request request = new RPCSSOInviteByUser.Request();
                    request.userId = user.getId();
                    request.inviteCode = invitationCode;
                    RPCSSOInviteByUser.Response response = SSOService.instance.callSSO(request, RPCSSOInviteByUser.Response.class);
                    if (response.success) {
                        if (response.serverId != null && response.inviteByUserId != null && response.inviteByUserId != user.getId()) {
                            createWebPaymentByInfo(user.getId(), invitationCode, response.inviteByUserId);
                            if (response.serverId != ConstantConfig.server_id) {
                                RPCGsWebPaymentInvitation.Request gsRequest = new RPCGsWebPaymentInvitation.Request();
                                gsRequest.userId = user.getId();
                                gsRequest.inviteByUserId = response.inviteByUserId;
                                GSService.instance.tryForwardRequest(response.serverId, gsRequest, RPCGsWebPaymentInvitation.Response.class);
                            } else {
                                UserWebPaymentInvitationRecord record = new UserWebPaymentInvitationRecord();
                                record.setActivityId(conf.getBase().getId());
                                record.setUserId(request.userId);
                                record.setInviteByUserId(response.inviteByUserId);
                                record.setProcessed(false);
                                ActivityService.instance.create(record);
                            }
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    LoggerService.error("user " + user.getId() + " invite by user code " + invitationCode + "  error.");
                }
            }
            LoggerService.debug("process invitation. userId: {}, invitationCode: {}", user.getId(), invitationCode);
        }
    }

    private void createWebPaymentByInfo(long userId, String code, long inviteByUserId) {
        UserWebPaymentInvitationByInfo info = new UserWebPaymentInvitationByInfo();
        info.setUserId(userId);
        info.setInviteByUserCode(code);
        info.setInviteByUserId(inviteByUserId);
        ActivityService.instance.create(info);
    }

    public UserWebPaymentInvitationActivity getUserWebPaymentInvitationActivity(long userId, long activityId) {
        UserWebPaymentInvitationActivity activity = ActivityService.instance.getUserActivityByActivityId(UserWebPaymentInvitationActivity.class, userId, activityId);
        return activity;
    }

    public UserWebPaymentInvitationActivity createUserWebPaymentInvitationActivity(long userId, long activityId) {
        UserWebPaymentInvitationActivity activity = new UserWebPaymentInvitationActivity();
        activity.setUserId(userId);
        activity.setActivityId(activityId);
        activity.setCurrentPoint(0);
        ActivityService.instance.create(activity);
        return activity;
    }

    public void sendWebPaymentInvitationMail(UserInfo user, String title, String content, List<Reward> rewards) {
        if (!user.isLocalUser()) {
            return;
        }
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

    public List<UserWebPaymentInvitationRecord> queryUnprocessedRecord(long activityId) {
        WebPaymentInvitationActivityConf conf = getActById(activityId);
        if (conf != null) {
            String sql = "select * from " + UserWebPaymentInvitationRecord.EntryTableName + " where activity_id=? and processed=0 limit 100;";
            return ActivityService.instance.getStorageManager().getDbTool().queryList(sql, UserWebPaymentInvitationRecord.class, new Object[] { activityId });
        }
        return Lists.newArrayList();
    }
}
