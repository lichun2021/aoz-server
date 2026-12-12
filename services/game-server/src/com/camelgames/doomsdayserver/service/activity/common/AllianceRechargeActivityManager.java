package com.camelgames.doomsdayserver.service.activity.common;

import java.util.List;
import java.util.Map.Entry;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.ServerEnums.MailTextType;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.alliance.AllianceRechargeActivity;
import com.camelgames.doomsdayserver.bean.activity.common.AllianceRechargeActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.AllianceRechargeActivityConf.TaskRewardConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserAllianceRechargeActivity;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.bean.mail.SysMail;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.TextService;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class AllianceRechargeActivityManager extends ActivityManager {

    public static AllianceRechargeActivityManager instance;

    public AllianceRechargeActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<AllianceRechargeActivityConf> activityList = new CopyOnWriteArrayList<AllianceRechargeActivityConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.AllianceGiftGiving;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        AllianceRechargeActivityConf conf = new AllianceRechargeActivityConf(newConf);

        boolean isExist = false;
        for (int i = 0; i < activityList.size(); i++) {
            if (activityList.get(i).getId() == newConf.getId()) {
                activityList.set(i, conf);
                isExist = true;
                break;
            }
        }
        if (!isExist) {
            activityList.add(conf);
        }
        sendActivity(conf);
        return true;
    }

    @Override
    public boolean removeActivityConf(long activityConfId) {
        AllianceRechargeActivityConf removeConf = null;
        for (AllianceRechargeActivityConf conf : activityList) {
            if (conf.getId() == activityConfId) {
                removeConf = conf;
                activityList.remove(removeConf);
                removeActivity(removeConf);
                break;
            }
        }
        return true;
    }

    @Override
    public boolean updateActivityConf(ActivityBaseConf newConf) {
        return addActivityConf(newConf);
    }


    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        return Lists.newArrayList();
    }

    protected void sendActivity(AllianceRechargeActivityConf activity) {
        if (activity.getBase().isFinished() || !activity.getBase().isVisible()) {
            return;
        }

        //TODO: 活动上线的时候是否需要给所有人发圣诞老人到了的消息，还是让玩家自己登录去看？
    }

    public AllianceRechargeActivityConf getCurrentActivity() {
        for (AllianceRechargeActivityConf conf : activityList) {
            if (conf.getBase().isValid())
                return conf;
        }
        return null;
    }

    protected void removeActivity(AllianceRechargeActivityConf removeConf) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            //TODO: 下线的时候，是否要给所有人发消息，把圣诞老人去掉？
        }
    }

    public AllianceRechargeActivityConf getActivity(long activityId) {
        for (AllianceRechargeActivityConf conf : activityList) {
            if (conf.getId() == activityId) {
                return conf;
            }
        }
        return null;
    }
    
    public boolean activityOpenState(long allianceId){
        AllianceRechargeActivityConf actConf = getCurrentActivity();
        if (actConf == null) {
            return false;
        }
        
        AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(allianceId);
        if(allianceInfo == null){
            return false;
        }
        if(allianceInfo.getCreateTime() < actConf.getBase().getBeginTime()){
            return false;
        }
        if(Time.nowInt() <= (allianceInfo.getCreateTime() + actConf.getValidTime())){
            return true;
        }
        
        return false;
    }
    
    public void paySuccess(long userId) {
        AllianceRechargeActivityConf actConf = getCurrentActivity();
        try {
            if (actConf == null) {
                return;
            }
            
            UserInfo user = AccountService.instance.getUserInfo(userId);
            AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(user.getAllianceId());
            if(allianceInfo == null){
                return;
            }
            if(allianceInfo.getCreateTime() < actConf.getBase().getBeginTime()){
                return;
            }
            // 防止支付延迟 给120秒的容错
            int actEndTime = allianceInfo.getCreateTime() + actConf.getValidTime() + 2 * 60;
            if (Time.nowInt() > actEndTime) {
                return;
            }
            Long activityId = actConf.getId();
            AllianceRechargeActivity allianceRechargeActivity = ActivityService.instance.getAllianceRechargeActivity(user.getAllianceId(), activityId);
            if(allianceRechargeActivity == null){
                allianceRechargeActivity = new AllianceRechargeActivity();
                allianceRechargeActivity.setAllianceId(user.getAllianceId());
                allianceRechargeActivity.setActivityId(activityId);
                allianceRechargeActivity.setRechargeCount(0);
                allianceRechargeActivity.setCreateTime(Time.nowInt());
                ActivityService.instance.create(allianceRechargeActivity);
            }
            if(allianceRechargeActivity.isRecharge(user.getId())){
                return;
            }
            allianceRechargeActivity.addRechargeCount(1);
            ActivityService.instance.update(allianceRechargeActivity);
            allianceRechargeActivity.addRechargeLogs(user.getId());
            
            for (Entry<Integer, TaskRewardConf> entry : actConf.getTasks().entrySet()) {
                TaskRewardConf task = entry.getValue();
                if(allianceRechargeActivity.isReward(task.getId())){
                    continue;
                }
                if(allianceRechargeActivity.getRechargeCount() >= task.getCount()){
                    List<AllianceMember> memberList = AllianceService.instance.getAllianceMembers(user.getAllianceId());
                    for(AllianceMember member:memberList){
                        UserAllianceRechargeActivity userAllianceRechargeActivity = ActivityService.instance.findOrCreateUserAllianceRechargeActivity(member.getUserId(), activityId);
                        if(userAllianceRechargeActivity.reward(task.getId()) == 1){
                            continue;
                        }
                        userAllianceRechargeActivity.addRewardLogs(task.getId());
                        ActivityService.instance.update(userAllianceRechargeActivity);
                        sendRewardMail(actConf,member.getUserId(),task);
                    }
                    allianceRechargeActivity.addReward(task.getId());
                    ActivityService.instance.update(allianceRechargeActivity);
                }
            }
        } catch (Exception e) {
            LoggerService.error("activityManager process error", e);
        }
    }
    
    public void sendRewardMail(AllianceRechargeActivityConf actConf,long userId,TaskRewardConf task){
        // 发送邮件奖励
        UserInfo user = AccountService.instance.getUserInfo(userId);
        String title = actConf.getMailTitle(user.getLanguage());
        String content = actConf.getMailContent(user.getLanguage(),String.valueOf(task.getCount()));

        SysMail mail = new SysMail();
        mail.setReceiver(user.getId());
        mail.setUserId(user.getId());
        mail.setMailType(MailType.SysAnno);

        MailText titleText = TextService.instance.createMailText(MailTextType.Title, user.getLanguage(), title);
        mail.setTitle(titleText.getId());

        MailText contentText = TextService.instance.createMailText(MailTextType.Content, user.getLanguage(), content);
        mail.setContent(contentText.getId());

        mail.setStart(0);
        mail.setEnd(0);
        mail.setReward(RewardUtil.toList(task.getRewards()));
        MailService.instance.createRewardMail(mail);
    }
}
