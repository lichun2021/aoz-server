package com.camelgames.doomsdayserver.service;

import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.RealmTaskType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerEnums.MailTextType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.LoopMojoActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.LoopMojoActivityConf.LoopMojoActivityRewardConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserLoopMojoActivity;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.bean.mail.SysMail;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.activity.common.LoopConsumeActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.LoopPaymentActivityManager;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class LoopMojoActivityService {

    public static LoopMojoActivityService instance;

    protected GameStorageManager storageManager;

    public LoopMojoActivityService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserLoopMojoActivity act) {
        this.storageManager.create(act);
    }

    public void update(UserLoopMojoActivity act) {
        this.storageManager.update(act);
    }

    public List<UserLoopMojoActivity> findActs(long userId, long activityId) {
        List<UserLoopMojoActivity> ret = Lists.newArrayList();
        List<UserLoopMojoActivity> list = this.storageManager.query(UserLoopMojoActivity.class, userId);
        for (UserLoopMojoActivity l : list) {
            if (l.getActivityId() == activityId) {
                ret.add(l);
            }
        }
        return ret;
    }

    public UserLoopMojoActivity findAct(long userId, long activityId, int level) {
        List<UserLoopMojoActivity> list = this.findActs(userId, activityId);
        for (UserLoopMojoActivity l : list) {
            if (l.getLevel() == level)
                return l;
        }
        return null;
    }

    public void processLogin(UserInfo user) {
        refresh(user.getId());
    }

    public void refresh(long userId) {
        for (LoopMojoActivityConf conf : LoopPaymentActivityManager.instance.getCurrentActivityList()) {
            checkAndInitAct(userId, conf);
        }
        for (LoopMojoActivityConf conf : LoopConsumeActivityManager.instance.getCurrentActivityList()) {
            checkAndInitAct(userId, conf);
        }
        recordLoopMojo(userId, 0, ActivityType.LoopConsume);
        recordLoopMojo(userId, 0, ActivityType.LoopPayment);
    }

    private void checkAndInitAct(long userId, LoopMojoActivityConf conf) {
        int total = 0;
        long enterTime = Time.nowLong();
        List<UserLoopMojoActivity> flags = this.findActs(userId, conf.getId());
        if (flags.size() > 0) {
            enterTime = flags.get(0).getEnterTime();
            total = flags.get(0).getTotal();
        } else {
            total = this.getTotalRechargeMojo(userId, enterTime);
        }

        for (LoopMojoActivityRewardConf rule : conf.getRules()) {
            UserLoopMojoActivity flag = this.findAct(userId, conf.getId(), rule.getLevel());
            if (flag == null) {
                flag = new UserLoopMojoActivity();
                flag.setUserId(userId);
                flag.setActivityId(conf.getId());
                flag.setEnterTime(enterTime);
                flag.setLevel(rule.getLevel());
                flag.setTotal(total);
                flag.setCurrent(total);
                this.create(flag);
            } else {
                if (flag.getTotal() != total) {
                    int add = flag.getTotal() - total;
                    flag.setTotal(total);
                    flag.setCurrent(flag.getCurrent() + add);
                    this.update(flag);
                }
            }
        }
    }

    public void recordLoopMojo(long userId, int mojo, ActivityType type) {
        mojo = Math.abs(mojo);
        UserInfo user = AccountService.instance.getUserInfo(userId);
        List<LoopMojoActivityConf> confs = Lists.newArrayList();
        if (type == ActivityType.LoopConsume) {
            confs = LoopConsumeActivityManager.instance.getCurrentActivityList();
        } else if (type == ActivityType.LoopPayment) {
            confs = LoopPaymentActivityManager.instance.getCurrentActivityList();
        }
        for (LoopMojoActivityConf conf : confs) {
            List<Reward> rewards = Lists.newArrayList();
            for (LoopMojoActivityRewardConf rule : conf.getRules()) {
                UserLoopMojoActivity flag = this.findAct(userId, conf.getId(), rule.getLevel());
                if (flag != null) {
                    int ratio = Math.min((flag.getCurrent() + mojo) / rule.getMojo(), rule.getCount() - flag.getTimes());
                    List<Reward> tempRewards = Lists.newArrayList();
                    if (ratio > 0) { // 发送邮件奖励
                        tempRewards = RewardUtil.multiRewards(rule.getRewards(), ratio);
                        rewards.addAll(tempRewards);
                    }
                    flag.setCurrent(flag.getCurrent() + mojo - ratio * rule.getMojo());
                    flag.setTotal(flag.getTotal() + mojo);
                    flag.setTimes(flag.getTimes() + ratio);
                    this.update(flag);

                    if (ratio > 0) {
                        addLoopMojoLog(flag, tempRewards);
                    }
                }
            }
            if (rewards.size() > 0) {
                String title = conf.getMailTitle(user.getLanguage());
                String content = conf.getMailContent(user.getLanguage());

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
                mail.setReward(RewardUtil.toList(rewards));
                MailService.instance.createRewardMail(mail);
            }
        }
    }

    public int getTotalRechargeMojo(long userId, long enterTime) {
        return this.storageManager.getDbTool().getJdbcTemplate().queryForInt("select sum(mojo+free_mojo) from payment_record where create_time>" + enterTime + " and user_id=" + userId);
    }

    public void addLoopMojoLog(UserLoopMojoActivity flag, List<Reward> rewards) {
        try {
            for (Reward reward : rewards) {
                RewardLog log = new RewardLog(reward.getId(), reward.getLevel(), reward.getCount(), String.valueOf(flag.getActivityId()), String.valueOf(flag.getLevel()), String.valueOf(flag
                        .getTimes()));
                log.setLogName("loop_mojo");
                RequestContext.addRewardLog(flag.getUserId(), log);
            }
        } catch (Exception e) {
            LoggerService.error("add loop mojo act log error");
        }
    }

    public void recordCustomPaymentToLoop(long userId, List<Reward> rewards) {
        int mojo = 0;
        for (Reward r : rewards) {
            if (r.getId() == GlobalType.mojo.id()) {
                mojo += r.getCount();
            }
        }
        if (mojo > 0) {
            recordLoopMojo(userId, mojo, ActivityType.LoopPayment);
            UserRealmTaskService.instance.recordLog(userId, RealmTaskType.BuyMojo, mojo);
        }
    }

}
