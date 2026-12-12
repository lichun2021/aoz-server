package com.camelgames.doomsdayserver.service;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerEnums.MailTextType;
import com.camelgames.doomsdayserver.bean.PaymentRecord;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.ContinuePayActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.ContinuePayActivityConf.AccumulatePayConf;
import com.camelgames.doomsdayserver.bean.activity.common.ContinuePayActivityConf.ContinuePayDayConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserContinueAccPayActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserContinuePayActivity;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.bean.mail.SysMail;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.FinishContinuePayActivityEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.ContinuePayActivityManager;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class ContinuePayService {

    public static ContinuePayService instance;

    private GameStorageManager storageManager;

    public ContinuePayService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createContinuePay(UserContinuePayActivity pay) {
        this.storageManager.create(pay);
    }

    public void updateContinuePay(UserContinuePayActivity pay) {
        this.storageManager.update(pay);
    }

    public void deleteContinuePay(UserContinuePayActivity pay) {
        this.storageManager.delete(pay);
    }

    public List<UserContinueAccPayActivity> findContinueAccPayActs(long userId) {
        return this.storageManager.query(UserContinueAccPayActivity.class, userId);
    }
    
    public List<UserContinuePayActivity> findContinuePayActs(long userId) {
        return this.storageManager.query(UserContinuePayActivity.class, userId);
    }
    

    public List<UserContinuePayActivity> findContinuePayActs(long userId, long activityId) {
        List<UserContinuePayActivity> ret = Lists.newArrayList();
        List<UserContinuePayActivity> list = this.storageManager.query(UserContinuePayActivity.class, userId);
        for (UserContinuePayActivity l : list) {
            if (l.getActivityId() == activityId) {
                ret.add(l);
            }
        }
        Collections.sort(ret, new Comparator<UserContinuePayActivity>() {
            @Override
            public int compare(UserContinuePayActivity o1, UserContinuePayActivity o2) {
                return Integer.compare(o1.getDays(), o2.getDays());
            }
        });
        return ret;
    }

    public UserContinuePayActivity findContinuePayAct(long userId, long activityId, int days) {
        List<UserContinuePayActivity> list = findContinuePayActs(userId, activityId);
        for (UserContinuePayActivity l : list) {
            if (l.getDays() == days) {
                return l;
            }
        }
        return null;
    }

    public void processLogin(UserInfo user) {
        refreshConitnuePay(user);
    }


	public void refreshConitnuePay(UserInfo user) {
        for (ContinuePayActivityConf cur : ContinuePayActivityManager.instance.getCurActs()) {
            refreshConitnuePay(user, cur);
        }
    }

    private void refreshConitnuePay(UserInfo user, ContinuePayActivityConf curAct) {
        long enterTime = Time.nowLong();
        for (ContinuePayDayConf conf : curAct.getDayConfs().values()) {
            UserContinuePayActivity pay = this.findContinuePayAct(user.getId(), curAct.getId(), conf.getDay());
            if (pay != null) {
                continue;
            }
            pay = new UserContinuePayActivity();
            pay.setUserId(user.getId());
            pay.setActivityId(curAct.getId());
            pay.setEnterTime(enterTime);
            pay.setDays(conf.getDay());
            pay.setStartTime(curAct.getStartTime() + (conf.getDay() - 1) * Time.Day);
            pay.setEndTime(pay.getStartTime() + Time.Day);
            pay.setCurPay(0);
            pay.setMaxPay(conf.getPay());
            pay.setRewardTime(0);
            pay.setReward(RewardUtil.toList(conf.getReward()));
            this.createContinuePay(pay);
        }
        if (curAct.isContinuePay()) { // 找到最近一个未完成的天数,然后修改靠后的时间
            boolean nopay = false;
            List<UserContinuePayActivity> pays = this.findContinuePayActs(user.getId(), curAct.getId());
            for (UserContinuePayActivity pay : pays) {
                if (Time.nowLong() >= pay.getEndTime() && !pay.isComplete()) {
                    nopay = true;
                }
            }
            if (nopay) {
                long startOfDay = Time.startOfDay(Time.nowLong()) / Time.Second * Time.Second;
                for (UserContinuePayActivity pay : pays) {
                    pay.setStartTime(startOfDay + (pay.getDays() - 1) * Time.Day);
                    pay.setEndTime(pay.getStartTime() + Time.Day);
                    pay.setCurPay(0);
                    pay.setRewardTime(0);
                    this.updateContinuePay(pay);
                }
            }
        } else {
            UserContinuePayActivity nopay = null;
            List<UserContinuePayActivity> pays = this.findContinuePayActs(user.getId(), curAct.getId());
            for (UserContinuePayActivity pay : pays) {
                if (Time.nowLong() >= pay.getEndTime() && !pay.isComplete()) {
                    nopay = pay;
                    break;
                }
            }
            if (nopay != null) {
                long startOfDay = Time.startOfDay(Time.nowLong()) / Time.Second * Time.Second;
                for (UserContinuePayActivity pay : pays) {
                    if (pay.getDays() >= nopay.getDays()) {
                        pay.setStartTime(startOfDay + (pay.getDays() - nopay.getDays()) * Time.Day);
                        pay.setEndTime(pay.getStartTime() + Time.Day);
                        pay.setCurPay(0);
                        pay.setRewardTime(0);
                        this.updateContinuePay(pay);
                    }
                }
            }
        }
        UserContinueAccPayActivity accPay = ActivityService.instance.getUserActivityByActivityId(UserContinueAccPayActivity.class, user.getId(), curAct.getId());
        if(accPay == null){
            accPay = new UserContinueAccPayActivity();
            accPay.setActivityId(curAct.getId());
            accPay.setEnterTime(Time.nowLong());
            accPay.setUserId(user.getId());
//            ContinuePayActivityConf conf = null;
//            if(ContinuePayActivityManager.instance.getCurActs().size() > 0){
//            	conf = ContinuePayActivityManager.instance.getCurActs().get(0);
//            }
//            if(conf != null){
//            	List<AccumulatePayConf> ruleList = curAct.getAccumulateConfs();
//            	for(AccumulatePayConf rule : ruleList){
//            		accPay.addRewardConf(rule.getRank(),RewardUtil.toList(rule.getReward()));
//            	}
//            }
            ActivityService.instance.createUserActivity(accPay);
        }
        
        FinishContinuePayActivityEvent event = new FinishContinuePayActivityEvent(user.getId(), curAct.getId(), curAct.getEndTime() - Time.nowLong() - 3 * Time.Second);
        if(!ScheduleEventManager.instance.hasFuture(event.getId())){
        	ScheduleEventManager.instance.submit(event);
        }
    }

    public void recordPay(PaymentRecord record) {
        for (ContinuePayActivityConf curAct : ContinuePayActivityManager.instance.getCurActs()) {
            recordPay(record, curAct);
        }
    }

    private void recordPay(PaymentRecord record, ContinuePayActivityConf curAct) {
        UserInfo user = AccountService.instance.getUserInfo(record.getUserId());
        int payMojo = record.getMojo();
        if (record.getPackageRewards() != null) {
            for (Reward rwd : record.getPackageRewards()) {
                if (rwd.getId() == GlobalType.mojo.id()) {
                    payMojo += rwd.getCount();
                }
            }
        }
        if (payMojo == 0) {
            return;
        }
        List<UserContinuePayActivity> pays = ContinuePayService.instance.findContinuePayActs(user.getId(), curAct.getId());
        for (UserContinuePayActivity pay : pays) {
            if (pay.isTodayAct()) {
                pay.addPay(payMojo);
                if (pay.isComplete() && !pay.isReward()) {
//                    this.sendContinuePayMail(user, curAct, pay);
//                    pay.setRewardTime(Time.nowInt());
                }
                this.updateContinuePay(pay);
            }
        }
        UserContinueAccPayActivity accPay = ActivityService.instance.getUserActivityByActivityId(UserContinueAccPayActivity.class, user.getId(), curAct.getId());
        if(accPay != null){
            accPay.addMojo(payMojo);
            List<AccumulatePayConf> ruleList = curAct.getAccumulateConfs();
            for (AccumulatePayConf r : ruleList) {
                if (accPay.hasGotReward(r.getRank())) {
                    continue;
                }

                if (accPay.getMojo() >= r.getPay()) {
                    accPay.markReward(r.getRank(), 0);//达成
                }
            }
            ActivityService.instance.update(accPay);
        }
        
        CommonResponse.getUpdate(record.getUserId()).actTips = ActivityTipService.getTips(record.getUserId());
    }

    private String getMailText(ContinuePayActivityConf curAct,String textId, GameLanguage language) {
        if (StringUtils.isEmpty(textId)) {
            return null;
        } else {
            return curAct.getBase().getl10nText(textId, language);
        }
    }
    
    public void addContinuePayLog(long userId, int day) {
        try {
            RewardLog log = new RewardLog(day, OperateLogService.instance.getDateId(Time.nowLong()), 0);
            log.setLogName("continue_pay");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add continue pay log error");
        }
    }

    public void sendContinuePayMail(UserInfo user, ContinuePayActivityConf curAct, UserContinuePayActivity pay) {
        ContinuePayDayConf conf = curAct.getDayConfs().get(pay.getDays());
        SysMail mail = new SysMail();
        mail.setReceiver(user.getId());
        mail.setUserId(user.getId());
        mail.setMailType(MailType.SysAnno);
        String title = curAct.getBase().getTitle(user.getLanguage());
        MailText titleText = TextService.instance.createMailText(MailTextType.Title, user.getLanguage(), title);
        mail.setTitle(titleText.getId());
        String content = curAct.getBase().getContent3(conf.getTextId(), user.getLanguage());
        MailText contentText = TextService.instance.createMailText(MailTextType.Content, user.getLanguage(), content);
        mail.setContent(contentText.getId());
        mail.setStart(0);
        mail.setEnd(0);
        mail.setReward(RewardUtil.toList(conf.getReward()));
        MailService.instance.createRewardMail(mail);

        addContinuePayLog(user.getId(), pay.getDays());
    }

    public void sendContinueAccPayMail(UserInfo user, ContinuePayActivityConf curAct, AccumulatePayConf pay) {
        SysMail mail = new SysMail();
        mail.setReceiver(user.getId());
        mail.setUserId(user.getId());
        mail.setMailType(MailType.SysAnno);
        String title = curAct.getBase().getTitle(user.getLanguage());
        MailText titleText = TextService.instance.createMailText(MailTextType.Title, user.getLanguage(), title);
        mail.setTitle(titleText.getId());
        String content = curAct.getBase().getContent3(pay.getTextId(), user.getLanguage());
        MailText contentText = TextService.instance.createMailText(MailTextType.Content, user.getLanguage(), content);
        mail.setContent(contentText.getId());
        mail.setStart(0);
        mail.setEnd(0);
        mail.setReward(RewardUtil.toList(pay.getReward()));
        MailService.instance.createRewardMail(mail);

    }
    
    
    public List<Long> getActTips(long userId) {
        List<Long> list = Lists.newArrayList();
        ContinuePayActivityConf curAct = null ;
        List<ContinuePayActivityConf> curActs = ContinuePayActivityManager.instance.getCurActs();
        if(curActs != null && curActs.size() > 0){
        	curAct = curActs.get(0);
        }
        if (curAct != null) {
            long cnt = 0;
            List<UserContinuePayActivity> infos = this.findContinuePayActs(userId, curAct.getId());
            for (UserContinuePayActivity info : infos) {
                if (info.isComplete() && !info.isReward()) {
                    cnt += 1;
                }
            }
            UserContinueAccPayActivity accInfo = ActivityService.instance.getUserActivityByActivityId(UserContinueAccPayActivity.class, userId, curAct.getId());
            if(!curAct.isClosePay() && accInfo != null){
            	List<AccumulatePayConf> ruleList = curAct.getAccumulateConfs();
                for (AccumulatePayConf r : ruleList) {
                    if (accInfo.canReward(r.getRank())) {
                    	cnt += 1;
                    }
                }
            }
            if (cnt > 0) {
                list.add(curAct.getId());
                list.add(cnt);
            }
        }
        return list;
    }
    
}
