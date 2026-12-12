package com.camelgames.doomsdayserver.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.LabaActivityData;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserLabaActivityData;
import com.camelgames.doomsdayserver.bean.UserLabaActivityReward;
import com.camelgames.doomsdayserver.bean.activity.item.LabaActivityConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLabaPlayDada;
import com.camelgames.doomsdayserver.service.activity.common.LabaActivityManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.EntryObject;
import com.camelgames.tools.Time;

public class LabaService {
    public static LabaService instance;

    protected GameStorageManager storageManager;

    public LabaService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public <T extends EntryObject> void create(T t) {
        this.storageManager.create(t);
    }

    public <T extends EntryObject> void delete(T t) {
        this.storageManager.delete(t);
    }

    public <T extends EntryObject> void update(T t) {
        this.storageManager.update(t);
    }

    public <T extends EntryObject> T findById(Class<T> clazz, long id) {
        return this.storageManager.get(clazz, id);
    }

    public <T extends EntryObject> List<T> findByOwnerId(Class<T> clazz, long userId) {
        return this.storageManager.query(clazz, userId);
    }

    public void initLabaActivity(long activityId, int initMojo) {
        LabaActivityData labaActivity = this.findById(LabaActivityData.class, activityId);
        if (labaActivity == null) {
            labaActivity = new LabaActivityData();
            labaActivity.setActivityId(activityId);
            labaActivity.setMojo(initMojo);
            labaActivity.setHistroyReward(0);
            this.create(labaActivity);
        }

    }

    public LabaActivityData getLabaActivity(long activityId) {
        return this.findById(LabaActivityData.class, activityId);

    }

    private List<UserLabaActivityData> queryUserLabaActivityData(long userId) {
        return this.findByOwnerId(UserLabaActivityData.class, userId);
    }

    public UserLabaActivityData getUserLabaActivityData(long userId, long actvityId) {
        List<UserLabaActivityData> list = queryUserLabaActivityData(userId);
        for (UserLabaActivityData data : list) {
            if (data.getActivityId() == actvityId) {
                return data;
            }
        }
        return null;
    }

     public List<UserLabaActivityData> getlastMojoRewardUser(long activityId) {
        List<UserLabaActivityData> list = this.storageManager.getDbTool().queryList(
                "select * from " + UserLabaActivityData.EntryTableName + " where activity_id=? and reward_count>0 order by reward_time desc limit 3", UserLabaActivityData.class,
                new Object[] { activityId });
        return list;

    }
     
     public  ViewLabaPlayDada  playLaba(UserInfo user, long activityId, boolean useMojo){
         LabaActivityConf conf = LabaActivityManager.instance.getActivity(activityId);

         UserLabaActivityData userData = LabaService.instance.getUserLabaActivityData(user.getId(), activityId);
         Assertion.notNull(userData, RPCErrorType.ErrorDataError, "user %d play laba user activity data is null", user.getId());
         if(!GameUtility.isIntTimeSameDate(userData.getLastTime(),Time.nowInt())){
             userData.setDayCount(0);
         }
         Assertion.isTrue(conf.getDayPlayMaxCount() > userData.getDayCount(), RPCErrorType.ErrorDataError, "user %d play laba day max count is out count=%d", user.getId(),userData.getDayCount());
        
         LabaActivityData activityData = LabaService.instance.getLabaActivity(activityId);
         if (useMojo) {
             RewardService.getInstance().pay(user, GlobalType.mojo.getId(), conf.getPayMojo());
             activityData.setMojo(activityData.getMojo() + (int)(conf.getPayMojo() * conf.getRate()));
         } else {
             RewardService.getInstance().pay(user, conf.getGid(), conf.getPayCount());
         }
         ViewLabaPlayDada rewardData = LabaActivityManager.instance.getRandomReward(activityId);
         if (rewardData.count > 0) {
             Reward reward = rewardData.reward.clone();
             if (reward.getId() == GlobalType.labaGemAward.getId()) {
                 int trueCount = (int) (activityData.getMojo() * (reward.getCount() / 100.0));
                 rewardData.reward = new Reward(GlobalType.freeMojo.getId(), 0, trueCount);
                 int totalMojoCount = trueCount * rewardData.count;
                 RewardService.getInstance().giveReward(user, new Reward(GlobalType.freeMojo.getId(), 0, totalMojoCount));
                 activityData.setMojo(activityData.getMojo() - trueCount * rewardData.count);

                 userData.setRewardId(rewardData.reward.getId());
                 userData.setRewardTime(Time.nowInt());
                 userData.setRewrdCount(rewardData.reward.getCount());
                 userData.setRate(rewardData.count);
                 TickerNoticeService.instance.addLabaGemAward(user.getName(), totalMojoCount);
                 activityData.setHistroyReward(0);
             } else {
                 RewardService.getInstance().giveReward(user, new Reward(reward.getId(), reward.getLevel(), reward.getCount() * rewardData.count));
                 activityData.setHistroyReward(activityData.getHistroyReward() + 1);
             }
         }
         LabaService.instance.update(activityData);
         List<Integer> showRewardIdList = new ArrayList<Integer>();
         if (rewardData.reward != null) {
             int showCount = LabaActivityManager.instance.getShowCountByRewardCount(rewardData.count);
             for (int i = 0; i < showCount; i++) {
                 showRewardIdList.add(rewardData.rewardId);
             }
         }
         showRewardIdList = LabaActivityManager.instance.getViewRewardList(activityId, showRewardIdList);
         Collections.shuffle(showRewardIdList);
         userData.setDayCount(userData.getDayCount() + 1);
         userData.setTotalCount(userData.getTotalCount() + 1);
         userData.setLastTime(Time.nowInt());
         userData.setLastReward(showRewardIdList);
         LabaService.instance.update(userData);
         return rewardData;
         
     }

    public void logReward(long userId, long activityId, Reward rwd) {
        if (rwd.getId() == 0) {
            return;
        }
        UserLabaActivityReward log = new UserLabaActivityReward();
        log.setUserId(userId);
        log.setActivityId(activityId);
        log.setRewardTime(Time.nowInt());
        log.setGid(rwd.getId());
        log.setLevel(rwd.getLevel());
        log.setCount(rwd.getCount());
        this.storageManager.create(log);
    }

}
