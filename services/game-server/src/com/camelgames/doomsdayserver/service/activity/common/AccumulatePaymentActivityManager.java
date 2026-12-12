package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.AccumulatePaymentRuleConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserAccumulatePaymentActivity;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.FinishAccumulatePaymentActivityEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewPaymentResult;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class AccumulatePaymentActivityManager extends ActivityManager {
    public static AccumulatePaymentActivityManager instance;
    public static String mailTitle = "1";
    public static String mailContent = "2";
    public static String textActDescription = "3";
    public static String textActName = "4";

    public AccumulatePaymentActivityConf actConf;
    AccumulatePaymentActivityConf update;
    private AccumulatePaymentActivityConf delete;
    private AccumulatePaymentActivityConf create;
    
    private ConcurrentHashMap<Long, AccumulatePaymentActivityConf> confMap = new ConcurrentHashMap<Long, AccumulatePaymentActivityConf>();

    public AccumulatePaymentActivityManager() {
        instance = this;
    }

    public static class AccumulatePaymentActivityConf {
        public ActivityBaseConf baseConf;
        public List<AccumulatePaymentRuleConf> ruleList;
    }

    @Override
    public ActivityType getType() {
        return ActivityType.accumulatePayment;
    }

    @Override
    public void checkStatus() {
        if (isChanged()) {
            // syncAccumulateData();

            if (create != null) {
                syncCreateActivityExhibition(actConf);
            } else if (delete != null) {
                syncDeleteActivityExhibition(delete);
            } else if (update != null) {
                // 生效到不生效
                if (!actConf.baseConf.isValid() && update.baseConf.isValid()) {
                    syncDeleteActivityExhibition(actConf);
                } else if (!update.baseConf.isValid() && actConf.baseConf.isValid()) {
                    // 不生效到生效
                    syncCreateActivityExhibition(actConf);
                } else if (actConf.baseConf.isValid()) {
                    syncUpdateActivityExhibition(actConf);
                }
            }

        }

        create = null;
        update = null;
        delete = null;
    }

    private boolean isChanged() {
        return create != null || update != null || delete != null;
    }

    private void syncCreateActivityExhibition(AccumulatePaymentActivityConf conf) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu == null) {
                continue;
            }
            ActivityExhibitionItem item = actConf.baseConf.toExhibitonItem(wu.getLanguage());
            if (item != null) {
                CommonResponse.addCreateView(userId, item);
            }
        }
    }

    private void syncUpdateActivityExhibition(AccumulatePaymentActivityConf conf) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu == null) {
                continue;
            }
            ActivityExhibitionItem item = actConf.baseConf.toExhibitonItem(wu.getLanguage());
            if (item != null) {
                CommonResponse.addUpdateView(userId, item);
            }
        }

    }

    private void syncDeleteActivityExhibition(AccumulatePaymentActivityConf deleteConf) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, deleteConf.baseConf.getId());
        }
    }

    public int getCurrentActLeftTime() {
        if (actConf == null || !actConf.baseConf.isViewValid()) {
            return 0;
        } else {
            int timeLeft = actConf.baseConf.getEndTime() - Time.nowInt();
            return timeLeft < 0 ? 0 : timeLeft;
        }
    }

    private List<AccumulatePaymentRuleConf> createRuleConf(ActivityBaseConf baseConf) {
        Element root = baseConf.getXml().getRootElement().element("task");
        List<Element> childElements = root.elements();
        List<AccumulatePaymentRuleConf> ruleList = new ArrayList<AccumulatePaymentRuleConf>();
        for (Element child : childElements) {
            Row row = new Row(child);
            ruleList.add(new AccumulatePaymentRuleConf(row));
        }
        return ruleList;
    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newBaseConf) {
        boolean res = updateActivityConf(newBaseConf);
        if (res) {
            create = actConf;
            
	        if (Time.nowLong() < newBaseConf.getEndTime() * 1000L + 7 * Time.Day) {
	            AccumulatePaymentActivityConf oldConf = confMap.get(newBaseConf.getId());
	            this.confMap.put(newBaseConf.getId(), create);
	            if (oldConf == null || oldConf.baseConf.getEndTime() != newBaseConf.getEndTime()) {
	                long delay = 3 * Time.Minute + Math.max(0L, newBaseConf.getEndTime() * 1000L - Time.nowLong());
	                ScheduleEventManager.instance.submit(new FinishAccumulatePaymentActivityEvent(newBaseConf.getId(), null, delay));
	            }
	        }
        }
        return res;
    }

    @Override
    public boolean removeActivityConf(long activityConfId) {
        if (actConf != null && actConf.baseConf.getId() == activityConfId) {
            delete = actConf;
            actConf = null;
        }
        return true;
    }

    // 严格限制更新的条件
    // 当前活动为null,或者当前活动失效才能更新活动
    @Override
    public boolean updateActivityConf(ActivityBaseConf newBaseConf) {
        // 有新增活动
        boolean canModiftyConf = false;
        if (actConf == null) {
            canModiftyConf = newBaseConf.isViewValid();
        } else {
            canModiftyConf = (!actConf.baseConf.isViewValid() && newBaseConf.isViewValid()) || newBaseConf.getId().equals(actConf.baseConf.getId());
        }

        if (!canModiftyConf) {
            // LoggerService.error("activityType:" + newBaseConf.getType() + ",id:" + newBaseConf.getId() + ",oldConfId:" + (actConf == null ? "null" : actConf.baseConf.getId()) + " cannot load");
            return false;
        } else {
            LoggerService.debug("loadnewActivity activityType:" + newBaseConf.getType() + ",id:" + newBaseConf.getId() + ",oldConfId:" + (actConf == null ? "null" : actConf.baseConf.getId())
                    + " load");
            AccumulatePaymentActivityConf newConf = new AccumulatePaymentActivityConf();
            newConf.baseConf = newBaseConf;
            newConf.ruleList = Collections.unmodifiableList(createRuleConf(newBaseConf));
            actConf = newConf;
            update = newConf;
            return true;
        }
    }

    @Override
    public int getActivityLeftProcess(long userId, long activityId) {
        UserAccumulatePaymentActivity userAccumulatePaymentActivity = ActivityService.instance.getUserActivityByActivityId(UserAccumulatePaymentActivity.class,
                userId, getCurrentActId());
        if (userAccumulatePaymentActivity == null) {
            LoggerService.debug("UserAccumulatePaymentActivity:user:{} has no UserAccumulatePaymentActivity data:{}", userId, getCurrentActId());
            return GameEnums.ActivityLeftProcessValue.HaveLeft.id();
        }
        List<AccumulatePaymentRuleConf> confRuleList = AccumulatePaymentActivityManager.instance.getRuleList();
        for (AccumulatePaymentRuleConf conf : confRuleList) {
            if (userAccumulatePaymentActivity.hasGotReward(conf.getMojo())) {
                continue;
            } else {
                return GameEnums.ActivityLeftProcessValue.HaveLeft.id();
            }
        }
        return GameEnums.ActivityLeftProcessValue.NoLeft.id();
    }

    public boolean hasValidAct() {
        return actConf != null && actConf.baseConf.isViewValid();
    }

    public void checkActivity() {
        Assertion.isFalse(!hasValidAct(), RPCErrorType.ErrorActivityNoExists, "no accumulate activity");
    }

    public List<AccumulatePaymentRuleConf> getRuleList() {
        checkActivity();
        return actConf.ruleList;
    }

    public long getCurrentActId() {
        checkActivity();
        return actConf.baseConf.getId();
    }

    public String getDesc(GameLanguage language) {
        checkActivity();
        return actConf.baseConf.getl10nText(textActDescription, language);
    }

    public String getActivityName(GameLanguage language) {
        checkActivity();
        return actConf.baseConf.getTitle(language);
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        List<ActivityExhibitionItem> retList = new ArrayList<ActivityExhibitionItem>();
        if (hasValidAct()) {
            ActivityExhibitionItem item = actConf.baseConf.toExhibitonItem(language);
            if (item != null) {
                retList.add(item);
            }
        }
        return retList;
    }

    public void paySuccess(ViewPaymentResult paymentResult) {
        try {
            if (actConf == null) {
                return;
            }
            // 防止支付延迟 给120秒的容错
            int actEndTime = actConf.baseConf.getEndTime() + 2 * 60;
            if (Time.nowInt() > actEndTime) {
                return;
            }

            long userId = paymentResult.userId;
            Long activityId = actConf.baseConf.getId();
            UserAccumulatePaymentActivity accumulateAct = ActivityService.instance.getUserActivityByActivityId(UserAccumulatePaymentActivity.class, userId, activityId);
            if (accumulateAct == null) {
                accumulateAct = new UserAccumulatePaymentActivity();
                accumulateAct.setActivityId(activityId);
                accumulateAct.setEnterTime(Time.nowLong());
                accumulateAct.setUserId(userId);
                ActivityService.instance.createUserActivity(accumulateAct);
                
            }

            accumulateAct.addMojo(paymentResult.mojo);
            List<AccumulatePaymentRuleConf> ruleList = actConf.ruleList;
            UserInfo user = AccountService.instance.getUserInfo(userId);
            for (AccumulatePaymentRuleConf r : ruleList) {
                if (accumulateAct.hasGotReward(r.getMojo())) {
                    continue;
                }

                if (accumulateAct.getMojo() >= r.getMojo()) {
                    accumulateAct.markReward(r.getMojo(),0);
                    // 标记可领奖
                    LoggerService.debug("mark-accumulate-payment-activity userId:" + user.getId() + ",mojo:" + r.getMojo() + ",accumulateMojo:" + accumulateAct.getMojo() + ",activityId:" + activityId);
//                    Mails.sendAccumulateRewardMail(user, actConf.baseConf.getTitle(user.getLanguage()), getMailText(r.getTextId(), user.getLanguage()), activityId, accumulateAct.getMojo(), r
//                            .getRewards());
                }
            }

            ActivityService.instance.update(accumulateAct);
            
            CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        } catch (Exception e) {
            LoggerService.error("activityManager process error", e);
        }
    }

    public String getMailText(String textId, GameLanguage language) {
        if (StringUtils.isEmpty(textId)) {
            return null;
        } else {
            return actConf.baseConf.getl10nText(textId, language);
        }
    }

    
    
    public List<Long> getActTips(long userId) {
        List<Long> list = Lists.newArrayList();
        if(actConf == null)
        	return list;
        UserAccumulatePaymentActivity accumulateAct = ActivityService.instance.getUserActivityByActivityId(UserAccumulatePaymentActivity.class, userId, actConf.baseConf.getId());
        if(accumulateAct == null)
        	return list;
        List<AccumulatePaymentRuleConf> ruleList = actConf.ruleList;
        long tips = 0;
        for (AccumulatePaymentRuleConf r : ruleList) {
            if (accumulateAct.canReward(r.getMojo())) {
            	tips ++;
            }

        }
        
        if(tips > 0){
        	list.add(actConf.baseConf.getId());
        	list.add(tips);
        }
        return list;
    }
    
    public void finishActivity(long activityId, long userId) {
        if (!WorldUserManager.getInstance().isLocalUser(userId)) {
            LoggerService.error("finish accumulate  activity, not local user! activityid={}, userid={}", activityId, userId);
            return;
        }
        AccumulatePaymentActivityConf conf = this.confMap.get(activityId);
        if (conf == null) {
            LoggerService.error("finish accumulate payment activity, can not find conf! activityid={}, userid={}", activityId, userId);
            return;
        }
        UserAccumulatePaymentActivity accumulateAct = ActivityService.instance.getUserActivityByActivityId(UserAccumulatePaymentActivity.class, userId,
                activityId);
        List<AccumulatePaymentRuleConf> ruleList = conf.ruleList;
        for (AccumulatePaymentRuleConf r : ruleList) {
            if (accumulateAct.canReward(r.getMojo())) {
                LoggerService.debug("send accumulate-payment-activity mail !activityId={}, userId={},mojo={}", activityId, userId, r.getMojo());
                UserInfo user = AccountService.instance.getUserInfo(userId);
                Mails.sendAccumulateRewardMail(user, conf.baseConf.getTitle(user.getLanguage()), AccumulatePaymentActivityManager.instance.getMailText(r.getTextId(), user.getLanguage()), activityId, accumulateAct.getMojo(), r
                        .getRewards());
                accumulateAct.markReward(r.getMojo(), Time.nowLong());
            }
        }
    }
    
}
