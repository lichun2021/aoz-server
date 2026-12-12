package com.camelgames.doomsdayserver.service.noviceguidance;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.SystemConfig;
import com.camelgames.doomsdayserver.bean.noviceguidance.UserNoviceGuidanceStatusData;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.storage.EntryObject;
import com.camelgames.tools.Time;

import java.util.List;

/**
 * @Title: NoviceGuidanceStatusService
 * @ClassName: com.camelgames.doomsdayserver.service.noviceguidance.NoviceGuidanceStatusService.java
 * @Description: 新手教程进度服务(城内战 / 组队)
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-11-16
 */
public class NoviceGuidanceStatusService {
    public static NoviceGuidanceStatusService instance;

    protected GameStorageManager storageManager;

    public NoviceGuidanceStatusService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserNoviceGuidanceStatusData userData) {
        storageManager.create(userData);
    }

    public void update(UserNoviceGuidanceStatusData userData) {
        storageManager.update(userData);
    }

    public void delete(UserNoviceGuidanceStatusData userData) {
        storageManager.delete(userData);
    }

    public void delete(SystemConfig systemConf) {
        storageManager.delete(systemConf);

    }

    public UserNoviceGuidanceStatusData getUserNoviceGuidanceStatusDataByActType(long userId, int actType) {
        List<UserNoviceGuidanceStatusData> userNoviceGuidanceStatusDataList = this.storageManager.query(UserNoviceGuidanceStatusData.class, userId);
        for (UserNoviceGuidanceStatusData userData : userNoviceGuidanceStatusDataList) {
            if (userData.getActType() == actType) {
                return userData;
            }
        }
        return null;
    }

    public UserNoviceGuidanceStatusData getUserNoviceGuidanceStatusData(long userId, long activityId) {
        return findUserNoviceGuideDataByUserId(userId).stream().filter(g -> g.getActivityId() == activityId).findFirst().orElse(null);
    }

    public List<UserNoviceGuidanceStatusData> findUserNoviceGuideDataByUserId(long userId) {
        return this.storageManager.query(UserNoviceGuidanceStatusData.class, userId);
    }

    public void recordGuide(long userId, int actType, long activityId) {
        UserNoviceGuidanceStatusData userData = getUserNoviceGuidanceStatusData(userId, activityId);
        if (userData == null) {
            userData = new UserNoviceGuidanceStatusData();
            userData.setUserId(userId);
            userData.setActType(actType);
            userData.setActivityId(activityId);
            userData.setStatus(1);
            userData.setUpdateTimeInt(Time.nowInt());
            NoviceGuidanceStatusService.instance.create(userData);
        }
    }

    public void recordGuide(long userId, int actType) {
        UserNoviceGuidanceStatusData userData = getUserNoviceGuidanceStatusDataByActType(userId, actType);
        if (userData == null) {
            userData = new UserNoviceGuidanceStatusData();
            userData.setUserId(userId);
            userData.setActType(actType);
            userData.setActivityId(0);
            userData.setStatus(1);
            userData.setUpdateTimeInt(Time.nowInt());
            NoviceGuidanceStatusService.instance.create(userData);
        } else {
            LoggerService.debug("NoviceGuidanceUpload upload more than once, uid:{}, actType:{}", userId, actType);
        }
    }

    public void setCatchFishGuideStatus(long userId, int actType, int status) {
        UserNoviceGuidanceStatusData userData = NoviceGuidanceStatusService.instance.getUserNoviceGuidanceStatusDataByActType(userId, actType);
        if (userData == null) {
            userData = new UserNoviceGuidanceStatusData();
            userData.setUserId(userId);
            userData.setActType(actType);
            userData.setStatus(status);
            userData.setUpdateTimeInt(Time.nowInt());
            create(userData);
            return;
        }
        if (userData.getStatus() == 2 && (status == 0 || status == 1)) {
            // 引导已完成,不支持修改引导状态
            return;
        }
        userData.setStatus(status);
        userData.setUpdateTimeInt(Time.nowInt());
        update(userData);
    }

    public Integer status(long userId, ActivityType type) {
        UserNoviceGuidanceStatusData statusData = getUserNoviceGuidanceStatusDataByActType(userId, type.id());
        return statusData == null ? 0 : statusData.getStatus();
    }
    
    public Integer status(long userId, long activityId) {
        UserNoviceGuidanceStatusData statusData = getUserNoviceGuidanceStatusData(userId, activityId);
        return statusData == null ? 0 : statusData.getStatus();
    }
}
