package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.RankBoardDailyReward;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;

public class RankBoardDailyRewardService {
    public static RankBoardDailyRewardService instance;
    protected GameStorageManager storageManager;
    
    public RankBoardDailyRewardService() {
        instance = this;
    }
    
    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }
    
    public RankBoardDailyReward findByUserId(long userId) {
        return this.storageManager.getCross(RankBoardDailyReward.class, userId);
    }
    
    public Boolean getStarRewardStatus(long userId) {
        RankBoardDailyReward row = findByUserId(userId);
        boolean status = row == null ? true : row.getStarRewardStatus();
        if (GSService.instance.isCNGroup(ConstantConfig.server_id)) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu.getCityLevel() < GlobalConf.instance.getCnGlobalRankRewardNeedLevel()) {
                status = false;
            }
        }
        return status;
    }
    
    public Boolean getWorldRewardStatus(long userId) {
        RankBoardDailyReward row = findByUserId(userId);
        return row == null ? true : row.getWorldRewardStatus();
    }
    
    public Boolean getRewardStatus(long userId) {
        return getStarRewardStatus(userId) || getWorldRewardStatus(userId);
    }
    
    public void updateStarRewardStatus(long userId) {
        RankBoardDailyReward row = findByUserId(userId);
        if (row == null) {
            RankBoardDailyReward obj = new RankBoardDailyReward();
            obj.setUserId(userId);
            obj.setLastStarRewardTime(Time.nowLong());
            obj.setStarRewardStatus(false);
            obj.setWorldRewardStatus(true);
            this.storageManager.create(obj);
        } else {
            row.setLastStarRewardTime(Time.nowLong());
            row.setStarRewardStatus(false);
            this.storageManager.update(row);
        }
        CommonResponse.getUpdate(userId).rankListDailyReward = getRewardStatus(userId);
    }
    
    public void updateWorldRewardStatus(long userId) {
        RankBoardDailyReward row = findByUserId(userId);
        if (row == null) {
            RankBoardDailyReward obj = new RankBoardDailyReward();
            obj.setUserId(userId);
            obj.setLastWorldRewardTime(Time.nowLong());
            obj.setWorldRewardStatus(false);
            obj.setStarRewardStatus(true);
            this.storageManager.create(obj);
        } else {
            row.setLastWorldRewardTime(Time.nowLong());
            row.setWorldRewardStatus(false);
            this.storageManager.update(row);
        }
        CommonResponse.getUpdate(userId).rankListDailyReward = getRewardStatus(userId);
    }
}
