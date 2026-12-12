package com.camelgames.doomsdayserver.service;

import java.util.List;
import java.util.Set;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.OpenWishActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.OpenWishActivityConf.OpenWishActivityRewardConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenWishActivity;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWish;
import com.camelgames.doomsdayserver.service.activity.common.OpenWishActivityManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Sets;

public class OpenWishActivityService {

    public static OpenWishActivityService instance;

    protected GameStorageManager storageManager;

    public OpenWishActivityService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createWish(UserOpenWishActivity wish) {
        this.storageManager.create(wish);
    }

    public void updateWish(UserOpenWishActivity wish) {
        this.storageManager.update(wish);
    }

    public void deleteWish(UserOpenWishActivity wish) {
        this.storageManager.delete(wish);
    }

    public List<UserOpenWishActivity> findWishs(long userId) {
        return this.storageManager.query(UserOpenWishActivity.class, userId);
    }

    public void processLogin(UserInfo user) {
        OpenWishActivityConf currentAct = OpenWishActivityManager.instance.getActByCreateTime(user.getCreateTime());
        if (currentAct != null) {
            Set<Integer> exists = Sets.newHashSet();
            List<UserOpenWishActivity> wishes = this.findWishs(user.getId());
            for (UserOpenWishActivity wish : wishes) {
                exists.add(wish.getLevel());
            }
            for (OpenWishActivityRewardConf rule : currentAct.getRulesList()) {
                if (exists.contains(rule.getLevel()))
                    continue;
                UserOpenWishActivity wish = new UserOpenWishActivity();
                wish.setActivityId(currentAct.getId());
                wish.setUserId(user.getId());
                wish.setEnterTime(Time.nowLong());
                wish.setLevel(rule.getLevel());
                this.createWish(wish);
            }
        }
    }

    public ViewWish getCurrentView(long userId) {
        List<UserOpenWishActivity> wishes = OpenWishActivityService.instance.findWishs(userId);
        Assertion.isTrue(wishes.size() > 0, RPCErrorType.ErrorDataError, "user %d wish activity is null", userId);

        long actId = wishes.get(0).getActivityId();
        OpenWishActivityConf conf = OpenWishActivityManager.instance.getActById(actId);
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "user %d wish activity %d is null", userId, actId);

        OpenWishActivityRewardConf currentRule = null;
        for (OpenWishActivityRewardConf rule : conf.getRulesList()) {
            if (!isFinish(actId, rule, wishes)) {
                currentRule = rule;
                break;
            }
        }
        ViewWish view = new ViewWish();
        if (currentRule == null) {
            view.level = -1;
        } else {
            view.level = currentRule.getLevel();
            view.cost = currentRule.getCost();
            view.min = currentRule.min();
            view.max = currentRule.max();
        }
        view.total = conf.getRulesList().size();
        return view;
    }

    public boolean isFinish(long activityId, OpenWishActivityRewardConf rule, List<UserOpenWishActivity> wishes) {
        for (UserOpenWishActivity wish : wishes) {
            if (wish.getLevel() == rule.getLevel() && wish.getActivityId() == activityId && wish.isFinish()) {
                return true;
            }
        }
        return false;
    }

}
