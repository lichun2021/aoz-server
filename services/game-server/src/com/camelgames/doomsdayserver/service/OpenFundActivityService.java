package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.OpenFundActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.OpenFundActivityConf.OpenFundActivityRewardConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenFundActivity;
import com.camelgames.doomsdayserver.configs.PaymentConfManager;
import com.camelgames.doomsdayserver.service.activity.common.OpenFundActivityManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.List;

public class OpenFundActivityService {

    public static OpenFundActivityService instance;

    protected GameStorageManager storageManager;

    public OpenFundActivityService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createFund(UserOpenFundActivity fund) {
        this.storageManager.create(fund);
    }

    public void updateFund(UserOpenFundActivity fund) {
        this.storageManager.update(fund);
    }

    public void deleteFund(UserOpenFundActivity fund) {
        this.storageManager.delete(fund);
    }

    public List<UserOpenFundActivity> findFunds(long userId) {
        return this.storageManager.query(UserOpenFundActivity.class, userId);
    }

    public UserOpenFundActivity findFund(long userId) {
        List<UserOpenFundActivity> list = this.findFunds(userId);
        for (UserOpenFundActivity l : list) {
            return l;
        }
        return null;
    }

    public void processLogin(UserInfo user) {
        OpenFundActivityConf currentAct = OpenFundActivityManager.instance.getActByCreateTime(user.getCreateTime());
        if (currentAct == null) {
            currentAct = OpenFundActivityManager.instance.getCurrConf();
        }
        if (currentAct != null) {
            UserOpenFundActivity fund = this.findFund(user.getId());
            if (fund == null) {
                fund = new UserOpenFundActivity();
                fund.setActivityId(currentAct.getId());
                fund.setUserId(user.getId());
                fund.setEnterTime(Time.nowLong());
                this.createFund(fund);
            }
        }

        tryRefreshFundData(user.getId());
    }

    public void tryRefreshFundData(long userId) {
        UserOpenFundActivity fund = this.findFund(userId);
        if (fund == null || fund.getGid() > 0)
            return;
        List<Integer> buys = this.storageManager.getDbTool().getJdbcTemplate().queryForList("select gid from payment_record where gid in (" + GameUtility.convertListToString(
                PaymentConfManager.instance.getFundGids()) + ") and user_id=" + userId, Integer.class);
        int gid = buys.size() == 0 ? 0 : buys.get(0);
        if (fund.getGid() != gid) {
            fund.setGid(gid);
            this.updateFund(fund);
        }

    }

    public List<Long> getActTips(long userId) {
        List<Long> list = Lists.newArrayList();
        UserOpenFundActivity fund = OpenFundActivityService.instance.findFund(userId);
        if (fund == null || fund.getGid() == 0)
            return list;
        OpenFundActivityConf currentAct = OpenFundActivityManager.instance.getActById(fund.getActivityId());
        if (currentAct == null)
            return list;

        long size = 0;
        int cityLevel = CityService.instance.getCityLevel(userId);
        for (OpenFundActivityRewardConf conf : currentAct.getRulesList()) {
            if (!fund.getLevels().contains(conf.getLevel()) && cityLevel >= conf.getLevel()) {
                size += 1;
            }
        }
        list.add(fund.getActivityId());
        list.add(size);
        return list;
    }

}
