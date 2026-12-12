package com.camelgames.doomsdayserver.service;

import java.util.UUID;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserInCityTDInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.ArriveInCityWarEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.storage.EntryObject;
import com.camelgames.tools.Time;

public class InCityTDService {
    public static InCityTDService instance;
    public GameStorageManager storageManager;

    public InCityTDService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }
    
    public void create(EntryObject entry) {
        this.storageManager.create(entry);
    }

    public void update(UserInCityTDInfo info) {
        this.storageManager.update(info);
    }

    public void delete(UserInCityTDInfo info) {
        this.storageManager.delete(info);
    }

    public UserInCityTDInfo findById(long id) {
        return this.storageManager.getCross(UserInCityTDInfo.class, id);
    }
    
    public int getNextStartTime(long userId){
        UserInCityTDInfo info = this.findById(userId);
        if(info != null){
            return info.getNextStartTime();
        }
        return -1;
    }
    
    public int getCurLevel(long userId){
        UserInCityTDInfo info = this.findById(userId);
        if(info != null){
            return info.getCurLevel();
        }
        return 0;
    }
    
    public String createFightKey(UserInfo user) {
        UserInCityTDInfo info = this.findById(user.getId());
        String key = UUID.randomUUID().toString().replaceAll("-", "");
        info.setKey(key);
        InCityTDService.instance.update(info);
        return key;
    }
    
    public void processLogin(UserInfo user){
        if (!SystemConfigService.instance.isCityWarOpen() && !SystemConfigService.instance.isCityWarABTest()) {
            return;
        }
        int requiredLevel = SystemConfigService.instance.isCityWarOpen() ? GlobalConf.instance.getInCityWarOpenLevel()
                : GlobalConf.instance.getInCityWarABTestOpenLevel(user.getId());

        if (CityService.instance.getCityLevel(user.getId()) >= requiredLevel) {
            UserInCityTDInfo info = InCityTDService.instance.findById(user.getId());
            if(info == null){
                info = new UserInCityTDInfo();
                info.setUserId(user.getId());
                info.setCount(0);
                info.setNextStartTime((int) ((Time.nowLong() + (GlobalConf.instance.getInCityWarTime(info.getCount())*Time.Minute))/Time.Second));
                info.setCurLevel(0);
                InCityTDService.instance.create(info);
                int delay = info.getNextStartTime()-Time.nowInt();
                ScheduleEventManager.instance.submit(new ArriveInCityWarEvent(info.getUserId(),delay*Time.Second));
            }
        }
    }
    
    public void majorCityUpgrade(long userId,int level){
        if (!SystemConfigService.instance.isCityWarOpen() && !SystemConfigService.instance.isCityWarABTest()) {
            return;
        }

        int requiredLevel = SystemConfigService.instance.isCityWarOpen() ? GlobalConf.instance.getInCityWarOpenLevel()
                : GlobalConf.instance.getInCityWarABTestOpenLevel(userId);
        if (level == requiredLevel) {
            UserInCityTDInfo info = InCityTDService.instance.findById(userId);
            if(info == null){
                info = new UserInCityTDInfo();
                info.setUserId(userId);
                info.setCount(0);
                info.setNextStartTime((int) ((Time.nowLong() + (GlobalConf.instance.getInCityWarTime(info.getCount())*Time.Minute))/Time.Second));
                info.setCurLevel(0);
                InCityTDService.instance.create(info);
                int delay = info.getNextStartTime()-Time.nowInt();
                ScheduleEventManager.instance.submit(new ArriveInCityWarEvent(info.getUserId(),delay*Time.Second));
                CommonResponse.getUpdate(userId).cityTDNextStartTime = InCityTDService.instance.getNextStartTime(userId);
                CommonResponse.getUpdate(userId).cityWarOpen = true;
            }
        }
        
    }
    
}
