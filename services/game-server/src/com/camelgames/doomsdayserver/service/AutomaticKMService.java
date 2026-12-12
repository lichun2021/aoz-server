package com.camelgames.doomsdayserver.service;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameEnums.AutomaticKillMonsterEnum;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AutomaticKillMonster;
import com.camelgames.doomsdayserver.bean.AutomaticKillMonsterLog;
import com.camelgames.doomsdayserver.bean.AutomaticKillMonsterLogGmt;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import org.apache.commons.lang.StringUtils;

public class AutomaticKMService {
    public static AutomaticKMService instance;
    private GameStorageManager storageManager;

    public AutomaticKMService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public AutomaticKillMonster getAutomaticKillMonster(long userId) {
        return this.storageManager.getCross(AutomaticKillMonster.class, userId);
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    public List<AutomaticKillMonsterLog> getAutomaticKillMonsterLog(long userId, int num) {
        List<Map> listMap= GameStorageManager.getInstance().getDbTool().getJdbcTemplate().queryForList("select * from " + AutomaticKillMonsterLog.EntryTableName + " where user_id = " + userId
                + " order by battle_time DESC limit " + num, new Object[] {});
        List<AutomaticKillMonsterLog> list = Lists.newArrayList();
        for(Map map:listMap) {
            AutomaticKillMonsterLog log = new AutomaticKillMonsterLog();
            log.setAutoState(((Number)map.get("auto_state")).intValue());
            log.setBattleTime(((Number)map.get("battle_time")).intValue());
            log.setMonsterLv(((Number)map.get("monster_lv")).intValue()); 
            list.add(log);
        }
        return list;
    }

    public void create(AutomaticKillMonster akm) {
        this.storageManager.create(akm);
    }

    public void update(AutomaticKillMonster akm) {
        this.storageManager.update(akm);
    }

    public void create(AutomaticKillMonsterLog akm) {
        this.storageManager.create(akm);
        AutomaticKillMonsterLogGmt  gmt=  new AutomaticKillMonsterLogGmt();
        gmt.copy(akm);
        this.storageManager.create(gmt);
    }
    
    public void update(AutomaticKillMonsterLog akm) {
        this.storageManager.update(akm);
    }
    
    public void delete(AutomaticKillMonsterLog akm) {
        this.storageManager.delete(akm);
    }

    public void fillAutomaticKillMonsterLog(long userId, int state) {
        fillAutomaticKillMonsterLog(userId, new int[] { state, 0 }, null);
    }

    public void fillAutomaticKillMonsterLog(long userId, int[] state, String extLog) {
        AutomaticKillMonsterLog log = new AutomaticKillMonsterLog();
        log.setUserId(userId);
        log.setAutoState(state[0]);
        log.setExtState(state[1]);
        if (StringUtils.isNotBlank(extLog)) {
            log.setExtLog(extLog.length() > 199 ? extLog.substring(0, 199) : extLog);
        }
        log.setBattleTime(Time.nowInt());
        AutomaticKMService.instance.create(log);
    }

    public void fillAutomaticKillMonsterLog(long userId, int state, int lv) {
        AutomaticKillMonsterLog log = new AutomaticKillMonsterLog();
        log.setUserId(userId);
        log.setAutoState(state);
        log.setBattleTime(Time.nowInt());
        log.setMonsterLv(lv);
        AutomaticKMService.instance.create(log);
    }
    

    public void setOfflinelog(long userId, int time) {
        AutomaticKillMonster monster = this.getAutomaticKillMonster(userId);
        if (monster != null && monster.getAutoState() == 1 && Time.nowInt() > time) {
            monster.setAutoState(0);
            this.update(monster);
            fillAutomaticKillMonsterLog(userId, AutomaticKillMonsterEnum.offline.id());
        }
    }
    
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public boolean latestStateNoMonster(long userId) {
        //如果无对应等级的怪可打，取最近的3条看是否有无怪可打的记录
        List<Map> listMap= GameStorageManager.getInstance().getDbTool().getJdbcTemplate().queryForList("select * from " + AutomaticKillMonsterLog.EntryTableName + " where user_id = " + userId
                + " order by battle_time DESC limit 3", new Object[] {});
        List<Integer> res = Lists.newArrayList();
        for (Map map : listMap) {
            int state = Integer.valueOf(map.get("auto_state").toString());
            res.add(state);
        }
        return res.size() == 3 && (
               res.get(0) == AutomaticKillMonsterEnum.noMonster.id() ||
               res.get(1) == AutomaticKillMonsterEnum.noMonster.id() ||
               res.get(2) == AutomaticKillMonsterEnum.noMonster.id()
               );
    }
}