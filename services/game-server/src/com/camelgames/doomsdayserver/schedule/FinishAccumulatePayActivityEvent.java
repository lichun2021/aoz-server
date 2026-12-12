package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.AccumulatePaymentRuleConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserAccumulatePaymentActivity;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.AccumulatePaymentActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.AccumulatePaymentActivityManager.AccumulatePaymentActivityConf;
import com.camelgames.tools.Time;

public class FinishAccumulatePayActivityEvent extends ScheduleEvent {
    long activityId;
    long userId;

    public FinishAccumulatePayActivityEvent(long userId,long activityId, long delay) {
        super(delay);
        LoggerService.debug("user {} activity {} FinishAccumulatePayActivityEvent Time : {}",userId, activityId,Time.nowLong() + delay);
        this.activityId = activityId;
        this.userId = userId;
    }

    @Override
    public String getId() {
        return String.format("%s%d%d", this.getClass().getName(), activityId, userId);
    }

    @Override
    public void exec() {
    	AccumulatePaymentActivityConf curAct = AccumulatePaymentActivityManager.instance.actConf;
    	if(curAct == null)
    		return;
    	
    	  List<AccumulatePaymentRuleConf> ruleList = curAct.ruleList;
          UserInfo user = AccountService.instance.getUserInfo(userId);
          if(!user.isLocalUser())
       	   	  return;
          
          UserAccumulatePaymentActivity accumulateAct = ActivityService.instance.getUserActivityByActivityId(UserAccumulatePaymentActivity.class, userId, activityId);
          if(accumulateAct == null)
        	  return;
          for (AccumulatePaymentRuleConf r : ruleList) {
              if (accumulateAct.canReward(r.getMojo())) {
            	  LoggerService.debug("send-accumulate-payment-activity userId:" + user.getId() + ",mojo:" + r.getMojo() + ",accumulateMojo:" + accumulateAct.getMojo() + ",activityId:" + activityId);
            	  Mails.sendAccumulateRewardMail(user, curAct.baseConf.getTitle(user.getLanguage()), AccumulatePaymentActivityManager.instance.getMailText(r.getTextId(), user.getLanguage()), activityId, accumulateAct.getMojo(), r
                        .getRewards());
            	  accumulateAct.markReward(r.getMojo(), Time.nowLong());
              }
          }
          
          ActivityService.instance.update(accumulateAct);
    }
}
