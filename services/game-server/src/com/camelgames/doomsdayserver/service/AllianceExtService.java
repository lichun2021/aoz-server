package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceInfoExt;

import java.util.List;
import java.util.Map;

public class AllianceExtService {
    
    public static AllianceExtService instance;
    
    private GameStorageManager storageManager;
    
    public AllianceExtService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }
    
    public void create(AllianceInfoExt allianceInfoExt) {
        this.storageManager.create(allianceInfoExt);
    }
    
    public void delete(AllianceInfoExt allianceInfoExt) {
        this.storageManager.delete(allianceInfoExt);
    }
    
    public AllianceInfoExt find(long allianceId) {
        return this.storageManager.getCross(AllianceInfoExt.class, allianceId);
    }
    
    public void update(AllianceInfoExt allianceInfoExt) {
        this.storageManager.update(allianceInfoExt);
    }

    public List<Long> getPopularityFirstRewardId() {
        String sql = "select id from " + AllianceInfoExt.EntryTableName + " where send_popu_first_reward > 0";
        return this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList(sql, Long.class);
    }
}
