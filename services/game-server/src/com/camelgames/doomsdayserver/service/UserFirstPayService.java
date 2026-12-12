package com.camelgames.doomsdayserver.service;

import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.PaymentRecord;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.FirstPayActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserFirstPayActivity;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.activity.common.FirstPayActivityManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class UserFirstPayService {

    public static UserFirstPayService instance;

    private GameStorageManager storageManager;

    public UserFirstPayService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createFirstPay(UserFirstPayActivity firstPay) {
        this.storageManager.create(firstPay);
    }

    public void updateFirstPay(UserFirstPayActivity firstPay) {
        this.storageManager.update(firstPay);
    }

    public List<UserFirstPayActivity> findFirstPays(long userId) {
        return this.storageManager.query(UserFirstPayActivity.class, userId);
    }

    public UserFirstPayActivity findFirstPay(long userId, long activityId) {
        List<UserFirstPayActivity> list = this.findFirstPays(userId);
        for (UserFirstPayActivity l : list) {
            if (l.getActivityId() == activityId) {
                return l;
            }
        }
        return null;
    }

    public void processLogin(UserInfo user) {
        refreshFirstPay(user);
    }

    public void refreshFirstPay(UserInfo user) {
        FirstPayActivityConf curAct = FirstPayActivityManager.instance.getCurrentActivity();
        if (curAct == null) {
            return;
        }
        UserFirstPayActivity firstPay = this.findFirstPay(user.getId(), curAct.getId());
        if (firstPay == null) {
            boolean isPay = PaymentService.instance.isPaid(user.getId());
            firstPay = new UserFirstPayActivity();
            firstPay.setUserId(user.getId());
            firstPay.setEnterTime(Time.nowLong());
            firstPay.setActivityId(curAct.getId());
            if (curAct.isHideFirstPayAct()) {
                firstPay.setPaymentType(0);
                firstPay.setRewardTime(0);
            } else {
                firstPay.setPaymentType(isPay ? 100 : 0);
                firstPay.setRewardTime(0);
            }
            this.createFirstPay(firstPay);
        } else {
            if (firstPay.getPaymentType() > 0) {
                CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
                return;
            }
            if (curAct.isHideFirstPayAct()) {
                CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
                return;
            }
            boolean isPay = PaymentService.instance.isPaid(user.getId());
            firstPay.setPaymentType(isPay ? 100 : 0);
            firstPay.setRewardTime(0);
            this.updateFirstPay(firstPay);
        }

        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
    }

    public void recordPaySucc(PaymentRecord record) {
        FirstPayActivityConf curAct = FirstPayActivityManager.instance.getCurrentActivity();
        if (curAct != null && !curAct.isHideFirstPayAct()) {
            UserFirstPayActivity firstPay = this.findFirstPay(record.getUserId(), curAct.getId());
            if (firstPay != null && !firstPay.canRewardFirstPay() && !firstPay.hasRewardFirstPay()) {
                firstPay.setPaymentType(record.getType());
                this.updateFirstPay(firstPay);
            }
        }
        CommonResponse.getUpdate(record.getUserId()).actTips = ActivityTipService.getTips(record.getUserId());
    }

    public List<Long> getActTips(long userId) {
        List<Long> ret = Lists.newArrayList();
        FirstPayActivityConf curAct = FirstPayActivityManager.instance.getCurrentActivity();
        if (curAct != null) {
            UserFirstPayActivity firstPay = this.findFirstPay(userId, curAct.getId());
            if (firstPay != null) {
                if (!curAct.isHideFirstPayAct() && firstPay.canRewardFirstPay() && !firstPay.hasRewardFirstPay()) {
                    ret.add(curAct.getId());
                    ret.add(1l);
                }
                if (ret.isEmpty()) {
                    if (FadeCardService.instance.hasBuyMonthCard(userId) && !firstPay.hasRewardMonthCard()) {
                        ret.add(curAct.getId());
                        ret.add(1l);
                    }
                }
                if (ret.isEmpty()) {
                    if (FadeCardService.instance.hasBuyFadeCard(userId) && !firstPay.hasRewardFadeCard()) {
                        ret.add(curAct.getId());
                        ret.add(1l);
                    }
                }
            }
        }
        return ret;
    }

    public void tryDeleteFirstPayAct(long userId) {
        FirstPayActivityConf curAct = FirstPayActivityManager.instance.getCurrentActivity();
        if (curAct != null) {
            UserFirstPayActivity firstPay = this.findFirstPay(userId, curAct.getId());
            if (curAct.isHideFirstPayAct()) {
                if (firstPay.hasRewardMonthCard() && firstPay.hasRewardFadeCard()) {
                    CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, curAct.getId());
                }
            } else {
                if (firstPay.hasRewardFirstPay() && firstPay.hasRewardMonthCard() && firstPay.hasRewardFadeCard()) {
                    CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, curAct.getId());
                }
            }
        }
    }

}
