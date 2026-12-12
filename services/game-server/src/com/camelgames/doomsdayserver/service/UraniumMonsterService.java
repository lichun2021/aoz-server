package com.camelgames.doomsdayserver.service;

import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.schedule.UraniumMonsterCreateEvent;
import com.camelgames.storage.EntryObject;
import com.google.common.collect.Lists;

public class UraniumMonsterService {
    public static UraniumMonsterService instance;
    protected GameStorageManager storageManager;

    public List<Long> monsterNodeIds = Lists.newArrayList();
    public UraniumMonsterService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public <T extends EntryObject> T findById(Class<T> clazz, long id) {
        return this.storageManager.getCross(clazz, id);
    }

    public <T extends EntryObject> List<T> findByOwnerId(Class<T> clazz, long userId) {
        return this.storageManager.query(clazz, userId);
    }

    

    public void onBootstrap() {
    	int maxLevel = storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForInt("SELECT max(level)+1 FROM " + Building.EntryTableName + " where gid = "+ GlobalType.cityMajorCity.id());
    	if(maxLevel >= GlobalConf.instance.getUraniumMonsterCityLevel()) {
    		LoggerService.debug("UraniumMonsterService onBootstrap");
    		UraniumMonsterCreateEvent event = new UraniumMonsterCreateEvent();
            if (!ScheduleEventManager.instance.hasFuture(event.getId())) {
                ScheduleEventManager.instance.submit(event);
            }
    		
    	}
    }

    public void processLogin(UserInfo user) {
    	
    }
    
	
}
