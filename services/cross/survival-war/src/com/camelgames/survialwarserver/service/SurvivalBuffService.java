package com.camelgames.survialwarserver.service;

import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarItemConf;
import com.camelgames.survialwarserver.GameStorageManager;
import com.camelgames.survialwarserver.bean.SurvivalWarBuff;
import com.camelgames.survialwarserver.schedule.SurvivalScheduleEventManager;
import com.camelgames.survialwarserver.schedule.batch.SurvivalFinishCityBuffEvent;
import com.camelgames.survialwarserver.world.WorldSurvivalWar;
import com.camelgames.survialwarserver.world.WorldSurvivalWarManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.List;

public class SurvivalBuffService {

    public static SurvivalBuffService instance;

    private GameStorageManager storageManager;

    public SurvivalBuffService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createBuff(SurvivalWarBuff buff) {
        this.storageManager.create(buff);
        SurvivalScheduleEventManager.instance.submit(new SurvivalFinishCityBuffEvent(buff));
    }

    public void updateBuff(SurvivalWarBuff buff) {
        this.storageManager.update(buff);
        SurvivalScheduleEventManager.instance.submit(new SurvivalFinishCityBuffEvent(buff));
    }

    public void deleteBuff(SurvivalWarBuff buff, boolean syncData) {
        this.storageManager.delete(buff);
    }


    public List<SurvivalWarBuff> findBuffs(long warId, long nodeId) {
        List<SurvivalWarBuff> ret = Lists.newArrayList();
        WorldSurvivalWar war = WorldSurvivalWarManager.getInstance().getWarRead(warId);
        if (war != null) {
            List<SurvivalWarBuff> list = this.storageManager.query(SurvivalWarBuff.class, warId);
            for (SurvivalWarBuff buff : list) {
                if (buff.getNodeId() == nodeId) {
                    ret.add(buff);
                }
            }
        }
        return ret;
    }

    public SurvivalWarBuff findBuff(long buffId) {
        SurvivalWarBuff buff = this.storageManager.get(SurvivalWarBuff.class, buffId);
        return buff;
    }


    public int getTroopSoldierLimitPercent(long userId) {
    	return 0;
    }

    public int findNodeBuffCountByGid(long nodeId,long warId,int gid) {
    	List<SurvivalWarBuff> buffs = findBuffs(warId,nodeId);
    	int count = 0;
    	for(SurvivalWarBuff buff : buffs) {
    		if(buff.getGid() == gid) {
    			count ++;
    		}
    	}
    	
    	return count;
    }

    public void useBuff(long userId,long allianceId, long nodeId, int gid, int level) {
        WorldSurvivalWar war = SurvivalService.instance.getCurrentWar(userId);
        if (war == null || !war.inFight()) {
            LoggerService.error("survival_war reward item error user {} not join war", userId);
            return;
        }
        
        SurvivalWarItemConf itemConf = ConfigManager.getInstance().getSurvivalWarItemConfMap().get(gid);
        long duration = itemConf.getMinutes() * Time.Minute;
        SurvivalWarBuff item = new SurvivalWarBuff();
        item.setUserId(userId);
        item.setWarId(war.getId());
        item.setAllianceId(allianceId);
        item.setNodeId(nodeId);
        item.setGid(gid);
        item.setLevel(level);
        item.setExpireTime(Time.nowLong() + duration);
        item.setCount(1);
        this.createBuff(item);
    }

}
