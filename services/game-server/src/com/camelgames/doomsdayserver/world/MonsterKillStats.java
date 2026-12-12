package com.camelgames.doomsdayserver.world;

import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.JsonUtils;

/**
 * 各种区域怪物的历史击杀记录，用来做刷怪概率辅助计算
 * 
 * @author ocean
 *
 */
public class MonsterKillStats {
    private Map<Long, Integer> currentkillMap = new HashMap<Long, Integer>();
    private Map<Long, Integer> validKillMap = new HashMap<Long, Integer>();
    private String activityKey;
    private long lastRefreshTime;
    private int zoneId;
    private String name;

    public MonsterKillStats(int zoneId, String name) {
        this.zoneId = zoneId;
        this.name = name;
    }

    public synchronized void checkActivity(String newActivityKey, boolean forceRefresh) {
        if (!StringUtils.equals(activityKey, newActivityKey)) {
            this.activityKey = newActivityKey;
            lastRefreshTime = System.currentTimeMillis();
            currentkillMap = new HashMap<Long, Integer>();
            validKillMap = new HashMap<Long, Integer>();
            LoggerService.debug("zone {} , monster {} key {} clear all stats!", zoneId, name, this.activityKey);
        } else if (forceRefresh || lastRefreshTime + GlobalConf.instance.getActivityMonsterRefreshTimeInMills() < System.currentTimeMillis()) {
            validKillMap = new HashMap<Long, Integer>(currentkillMap);
            lastRefreshTime = System.currentTimeMillis();
            LoggerService.debug("zone {} , monster {} newStats {}", zoneId, name, JsonUtils.toString(validKillMap));
        }
    }
    public synchronized void addKillCount(long key, int count) {
        Integer oldCount = currentkillMap.get(key);
        currentkillMap.put(key, count + (oldCount != null ? oldCount.intValue() : 0));
    }

    public Map<Long, Integer> getCurrentkillMap() {
        return currentkillMap;
    }

    public Map<Long, Integer> getValidKillMap() {
        return validKillMap;
    }

    public long getLastRefreshTime() {
        return lastRefreshTime;
    }

    public void setLastRefreshTime(long lastRefreshTime) {
        this.lastRefreshTime = lastRefreshTime;
    }

}
