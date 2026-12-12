package com.camelgames.doomsdayserver.service;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.OpenCustomActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenCustomActivity;
import com.camelgames.doomsdayserver.configs.CustomPaymentConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.activity.common.OpenCustomActivityManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class OpenCustomActivityService {

    public static OpenCustomActivityService instance;

    protected GameStorageManager storageManager;

    public OpenCustomActivityService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createCustom(UserOpenCustomActivity custom) {
        this.storageManager.create(custom);
    }

    public void updateCustom(UserOpenCustomActivity custom) {
        this.storageManager.update(custom);
    }

    public void deleteCustom(UserOpenCustomActivity custom) {
        this.storageManager.delete(custom);
    }

    public List<UserOpenCustomActivity> findCustoms(long userId) {
        List<UserOpenCustomActivity> list = this.storageManager.query(UserOpenCustomActivity.class, userId);
        Collections.sort(list, new Comparator<UserOpenCustomActivity>() {
            @Override
            public int compare(UserOpenCustomActivity o1, UserOpenCustomActivity o2) {
                if (o1.getPack() == o2.getPack()) {
                    return Long.compare(o1.getId(), o2.getId());
                }
                return Integer.compare(o1.getPack(), o2.getPack());
            }
        });
        return list;
    }

    public List<UserOpenCustomActivity> findCustoms(long userId, int pack) {
        List<UserOpenCustomActivity> ret = Lists.newArrayList();
        List<UserOpenCustomActivity> list = this.findCustoms(userId);
        for (UserOpenCustomActivity act : list) {
            if (pack == act.getPack()) {
                ret.add(act);
            }
        }
        return ret;
    }

    public UserOpenCustomActivity findCustom(long userId, int packGid, int rewardGid, int rewardLevel) {
        List<UserOpenCustomActivity> list = this.findCustoms(userId);
        for (UserOpenCustomActivity act : list) {
            if (act.getPack() == packGid && act.getGid() == rewardGid && act.getLevel() == rewardLevel) {
                return act;
            }
        }
        return null;
    }

    public void processLogin(UserInfo user) {
        List<UserOpenCustomActivity> customs = this.findCustoms(user.getId());
        for (UserOpenCustomActivity custom : customs) {
            if (custom.hasRewarded()) {
                continue;
            }
            OpenCustomActivityConf currentAct = OpenCustomActivityManager.instance.getActById(custom.getActivityId());
            if (currentAct == null) {
                continue;
            }
            boolean delete = true;
            for (CustomPaymentConf ruleConf : currentAct.getRuleList()) {
                for (int idx = 0; idx < ruleConf.getRewards().size(); idx += 4) {
                    int rewardGid = ruleConf.getRewards().get(idx);
                    int rewardLevel = ruleConf.getRewards().get(idx + 1);
                    int rewardCount = ruleConf.getRewards().get(idx + 2);
                    int rewardMax = ruleConf.getRewards().get(idx + 3);
                    if (custom.getActivityId() == currentAct.getId() && rewardGid == custom.getGid() && rewardLevel == custom.getLevel() && rewardCount == custom.getCount() && custom
                            .getMax() == rewardMax && custom.getTotal() == ruleConf.getMax()) {
                        delete = false;
                    }
                }
            }
            if (delete) {
                this.deleteCustom(custom);
            }
        }

        long enterTime = Time.nowLong();
        OpenCustomActivityConf currentAct = OpenCustomActivityManager.instance.getActByCreateTime(user.getCreateTime());
        if (currentAct != null) {
            for (CustomPaymentConf ruleConf : currentAct.getRuleList()) {
                for (int idx = 0; idx < ruleConf.getRewards().size(); idx += 4) {
                    int rewardGid = ruleConf.getRewards().get(idx);
                    int rewardLevel = ruleConf.getRewards().get(idx + 1);
                    int rewardCount = ruleConf.getRewards().get(idx + 2);
                    int rewardMax = ruleConf.getRewards().get(idx + 3);

                    UserOpenCustomActivity custom = this.findCustom(user.getId(), ruleConf.getGid(), rewardGid, rewardLevel);
                    if (custom == null) {
                        custom = new UserOpenCustomActivity();
                        custom.setUserId(user.getId());
                        custom.setActivityId(currentAct.getId());
                        custom.setEnterTime(enterTime);
                        custom.setPack(ruleConf.getGid());
                        custom.setGid(rewardGid);
                        custom.setLevel(rewardLevel);
                        custom.setCount(rewardCount);
                        custom.setMax(rewardMax);
                        custom.setTotal(ruleConf.getMax());
                        this.createCustom(custom);
                    }
                }
            }
        }
    }

    public void tryUpdateAct(long userId) {
        long activityId = 0;
        List<UserOpenCustomActivity> customs = OpenCustomActivityService.instance.findCustoms(userId);
        for (UserOpenCustomActivity custom : customs) {
            if (custom.hasRewarded())
                continue;
            activityId = custom.getActivityId();
        }
        if (activityId > 0)
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, activityId);
    }

    public boolean hasExistCustomPack(long userId, int gid) {
        List<UserOpenCustomActivity> customs = this.findCustoms(userId, gid);
        for (UserOpenCustomActivity custom : customs) {
            if (custom.hasRewarded())
                return true;
        }
        return false;
    }

}
