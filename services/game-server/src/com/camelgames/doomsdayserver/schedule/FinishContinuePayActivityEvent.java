package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.ContinuePayActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.ContinuePayActivityConf.AccumulatePayConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserContinueAccPayActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserContinuePayActivity;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ContinuePayService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.ContinuePayActivityManager;
import com.camelgames.tools.Time;

public class FinishContinuePayActivityEvent extends ScheduleEvent {
    long activityId;
    long userId;

    public FinishContinuePayActivityEvent(long userId,long activityId, long delay) {
        super(delay);
        LoggerService.debug("user {} activity {} FinishContinuePayActivityEvent Time : {}",userId, activityId,Time.nowLong() + delay);
        this.activityId = activityId;
        this.userId = userId;
    }

    @Override
    public String getId() {
        return String.format("%s%d%d", this.getClass().getName(), activityId, userId);
    }

    @Override
    public void exec() {
    	ContinuePayActivityConf curAct = null;
    	List<ContinuePayActivityConf> curActs = ContinuePayActivityManager.instance.getCurActs();
    	if(curActs.size() > 0){
    		curAct = curActs.get(0);
    	}
    	if(curAct == null)
    		return;
    	
       List<UserContinuePayActivity> userContinuePayActivities = ContinuePayService.instance.findContinuePayActs(userId, activityId);
       UserInfo user = AccountService.instance.getUserInfo(userId);
       if(!user.isLocalUser())
    	   return;
       for(UserContinuePayActivity userContinuePayActivity : userContinuePayActivities){
    	   if(!userContinuePayActivity.isReward() && userContinuePayActivity.isComplete()){
    		   ContinuePayService.instance.sendContinuePayMail(user, curAct, userContinuePayActivity);
    		   userContinuePayActivity.setRewardTime(Time.nowLong());
    		   
    		   ContinuePayService.instance.updateContinuePay(userContinuePayActivity);
    		   LoggerService.debug("FinishContinuePayActivityEvent sendContinuePayMail user: {}",userId);
    	   }
       }
       
       if (!curAct.isClosePay()) {
           UserContinueAccPayActivity accPay = ActivityService.instance.getUserActivityByActivityId(UserContinueAccPayActivity.class, user.getId(), curAct.getId());
           if (accPay != null) {
               List<AccumulatePayConf> ruleList = curAct.getAccumulateConfs();
               for (AccumulatePayConf r : ruleList) {
                   if (accPay.hasGotReward(r.getRank())) {
                       continue;
                   }
                   if (accPay.canReward(r.getRank())) {
                       accPay.markReward(r.getRank(), Time.nowLong());
                       // 发送邮件奖励
                       LoggerService.debug("reach-continue-accumulate-payment-activity userId:" + user.getId() + ",mojo:" + r.getPay() + ",accumulateMojo:" + accPay.getMojo() + ",activityId:" + curAct.getId());
                       ContinuePayService.instance.sendContinueAccPayMail(user, curAct, r);
                   }
               }
               ActivityService.instance.update(accPay);
           }
       }

    }
}
