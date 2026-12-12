package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.AccumulateConsumeConf;
import com.camelgames.doomsdayserver.bean.activity.common.AccumulateConsumeConf.AccumulateConsumeRuleConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserAccumulateConsumeActivity;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityAccumulateConsumeRuleMessage;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.FinishAccumulateConsumeActivityEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class AccumulateConsumeActivityManager extends SingleActivityManager<AccumulateConsumeConf> {
    public static AccumulateConsumeActivityManager instance;

    public static String textActDescription = "3";

    private ConcurrentHashMap<Long, AccumulateConsumeConf> confMap = new ConcurrentHashMap<Long, AccumulateConsumeConf>();

    public AccumulateConsumeActivityManager() {
        instance = this;
    }

    @Override
    public ActivityType getType() {
        return ActivityType.accumulateConsume;
    }

    @Override
    protected AccumulateConsumeConf createCustomActivityConf(ActivityBaseConf baseConf) {
        try {
            Element root = baseConf.getXml().getRootElement().element("task");
            List<Element> childElements = root.elements();
            List<AccumulateConsumeRuleConf> ruleList = new ArrayList<AccumulateConsumeRuleConf>();
            for (Element child : childElements) {
                Row row = new Row(child);
                ruleList.add(new AccumulateConsumeRuleConf(row));
            }
            AccumulateConsumeConf conf = new AccumulateConsumeConf();
            conf.setBase(baseConf);
            conf.setRuleList(ruleList);
            return conf;
        } catch (Exception e) {
            LoggerService.error("load AccumulateConsumeActivity cofn failed", e);
            return null;
        }
    }

    public List<AccumulateConsumeRuleConf> getRuleList() {
        return currentConf.getRuleList();
    }

    public String getDesc(GameLanguage language) {
        return currentConf.getBase().getl10nText(textActDescription, language);
    }

    public String getActivityName(GameLanguage language) {
        return currentConf.getBase().getTitle(language);
    }

    private String getMailText(AccumulateConsumeConf conf, String textId, GameLanguage language) {
        if (StringUtils.isEmpty(textId)) {
            return null;
        } else {
            return conf.getBase().getl10nText(textId, language);
        }
    }

    public void consumeMojo(long userId, int mojo) {
        try {
            if (currentConf == null || !currentConf.getBase().isValid()) {
                return;
            }

            Long activityId = currentConf.getBase().getId();
            UserAccumulateConsumeActivity accumulateAct = ActivityService.instance.getUserActivityByActivityId(UserAccumulateConsumeActivity.class, userId, activityId);
            if (accumulateAct == null) {
                accumulateAct = new UserAccumulateConsumeActivity();
                accumulateAct.setActivityId(activityId);
                accumulateAct.setEnterTime(Time.nowLong());
                accumulateAct.setUserId(userId);
                ActivityService.instance.createUserActivity(accumulateAct);
            }

            accumulateAct.addMojo(mojo);
            List<AccumulateConsumeRuleConf> ruleList = currentConf.getRuleList();
            boolean tips = false;
            for (AccumulateConsumeRuleConf r : ruleList) {
                if (accumulateAct.hasGotReward(r.getMojo())) {
                    continue;
                }

                if (accumulateAct.getMojo() >= r.getMojo()) {
                    accumulateAct.markReward(r.getMojo(), 0L);
                    tips = true;
                    //标记可以领奖
                    LoggerService.debug("mark-accumulate-consume-activity userId:" + userId + ",mojo:" + r.getMojo() + ",accumulateMojo:"
                            + accumulateAct.getMojo() + ",activityId:" + activityId);
                }
            }
            if (tips) {
                CommonResponse.getUpdate(userId).actTips = ActivityTipService.getTips(userId);
            }
            ActivityService.instance.update(accumulateAct);
        } catch (Exception e) {
            LoggerService.error("activityManager process error", e);
        }
    }

    public long getCurrentActId() {
        return currentConf == null ? 0 : currentConf.getBase().getId();
    }

    public List<Long> getActTips(long userId) {
        List<Long> list = Lists.newArrayList();
        if (this.getCurrentActivity() == null) {
            return list;
        }
        UserAccumulateConsumeActivity accumulateAct = ActivityService.instance.getUserActivityByActivityId(UserAccumulateConsumeActivity.class, userId,
                this.getCurrentActId());
        if (accumulateAct == null)
            return list;
        long count = accumulateAct.computeCanRewardCount();
        if (count > 0) {
            list.add(this.getCurrentActId());
            list.add(count);
        }
        return list;
    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newBaseConf) {
        boolean result = super.addActivityConf(newBaseConf);
        if (Time.nowLong() < newBaseConf.getEndTime() * 1000L + 7 * Time.Day) {
            AccumulateConsumeConf conf = createCustomActivityConf(newBaseConf);
            AccumulateConsumeConf oldConf = confMap.get(newBaseConf.getId());
            this.confMap.put(newBaseConf.getId(), conf);
            if (oldConf == null || oldConf.getBase().getEndTime() != newBaseConf.getEndTime()) {
                long delay = 3 * Time.Minute + Math.max(0L, newBaseConf.getEndTime() * 1000L - Time.nowLong());
                ScheduleEventManager.instance.submit(new FinishAccumulateConsumeActivityEvent(newBaseConf.getId(), null, delay));
            }
        }
        return result;
    }

    @Override
    public boolean removeActivityConf(long activityConfId) {
        boolean result = super.removeActivityConf(activityConfId);
        this.confMap.remove(activityConfId);
        return result;
    }

    @Override
    public int getActivityLeftProcess(long userId, long activityId) {
        List<AccumulateConsumeRuleConf> confRuleList = getRuleList();
        UserAccumulateConsumeActivity accumulateActOpt = ActivityService.instance.getUserActivityByActivityId(UserAccumulateConsumeActivity.class, userId,
                getCurrentActId());

        if (accumulateActOpt == null) {
            LoggerService.debug("UserAccumulateConsumeActivity:user,{} has reward can get:{}", userId, getCurrentActId());
            return 1;
        }

        int remain = 0;
        for (AccumulateConsumeRuleConf conf : confRuleList) {
            ActivityAccumulateConsumeRuleMessage currentMsg = new ActivityAccumulateConsumeRuleMessage();
            currentMsg.mojo = conf.getMojo();
            currentMsg.rewards = conf.getRewards();
            currentMsg.status = 0;
            if (accumulateActOpt.canReward(conf.getMojo())) {
                LoggerService.debug("UserAccumulateConsumeActivity:user,{} has reward can get:{}", userId, conf.getMojo());
            } else if (accumulateActOpt.hasGotReward(conf.getMojo())) {
                LoggerService.debug("UserAccumulateConsumeActivity:user,{} has getted reward :{}", userId, conf.getMojo());
            } else {
                LoggerService.debug("UserAccumulateConsumeActivity:user,{} not arriaved:{}", userId, conf.getMojo());
                remain += 1;
            }
        }
        return remain != 0 ? remain : GameEnums.ActivityLeftProcessValue.NoLeft.id();
    }

    public void finishActivity(long activityId, long userId) {
        if (!WorldUserManager.getInstance().isLocalUser(userId)) {
            LoggerService.error("finish accumulate consume activity, not local user! activityid={}, userid={}", activityId, userId);
            return;
        }
        AccumulateConsumeConf conf = this.confMap.get(activityId);
        if (conf == null) {
            LoggerService.error("finish accumulate consume activity, can not find conf! activityid={}, userid={}", activityId, userId);
            return;
        }
        UserAccumulateConsumeActivity accumulateAct = ActivityService.instance.getUserActivityByActivityId(UserAccumulateConsumeActivity.class, userId,
                activityId);
        List<AccumulateConsumeRuleConf> ruleList = conf.getRuleList();
        for (AccumulateConsumeRuleConf r : ruleList) {
            if (accumulateAct.canReward(r.getMojo())) {
                LoggerService.debug("send accumulate-consume-activity mail !activityId={}, userId={},mojo={}", activityId, userId, r.getMojo());
                UserInfo user = AccountService.instance.getUserInfo(userId);
                Mails.sendAccumulateRewardMail(user, conf.getBase().getTitle(user.getLanguage()), getMailText(conf, r.getTextId(), user.getLanguage()),
                        activityId, accumulateAct.getMojo(), r.getRewards());
                accumulateAct.markReward(r.getMojo(), Time.nowLong());
            }
        }
    }

}
