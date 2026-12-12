package com.camelgames.legendwarserver.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.doomsdayserver.GameEnums.TitanSkillType;
import com.camelgames.doomsdayserver.GameEnums.TitanStatus;
import com.camelgames.doomsdayserver.bean.Titan;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.TitanConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTitanState;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.legendwarserver.GameStorageManager;
import com.camelgames.legendwarserver.bean.LegendWarTitan;
import com.camelgames.storage.EntryObject;
import com.google.common.collect.Lists;

public class LegendTitanService {
	
    public static LegendTitanService instance;

    protected GameStorageManager storageManager;

    public LegendTitanService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createTitan(LegendWarTitan ent) {
        this.storageManager.create(ent);
    }
    
    public <T extends EntryObject> List<T> findByOwnerId(Class<T> clazz, long userId) {
        return this.storageManager.query(clazz, userId);
    }
    
    public LegendWarTitan getTitan(long userId,int type) {
    	List<LegendWarTitan> titanList = getTitans(userId);
    	LegendWarTitan titan = null;
    	for(LegendWarTitan t : titanList) {
    		if(t.getType() == type) {
    			titan = t;
    		}
    	}
        return titan;
    }
    
    public void updateTitan(LegendWarTitan titan) {
        this.storageManager.update(titan);
    }
    
    public List<LegendWarTitan> getTitans(long userId){
    	return this.findByOwnerId(LegendWarTitan.class, userId);
    }
    
    public List<Integer> getTitanBattleInfo(long userId) {
    	Map<Integer, List<Integer>> titanBattleMap = new HashMap<Integer, List<Integer>>();
    	List<LegendWarTitan> titans = this.getTitans(userId);
    	for(LegendWarTitan titan : titans) {
    		List<Integer> skillList = titan.getSkills();
    		List<Integer> actSkillList = Lists.newArrayList();
    		for(int i =0;i<skillList.size();i+=2) {
    			int gid = skillList.get(i);
    			int level = skillList.get(i+1);
    			if(TitanConfManager.getInstance().getTitanSkillType(gid) == TitanSkillType.active || ConfigManager.getInstance().getTitanEquipSkillsConfMap().containsKey(gid)) {
    				actSkillList.add(gid);
    				actSkillList.add(level);
    			}
    		}
    		
    		titanBattleMap.put(titan.getType(),actSkillList);
    	}
    	
        return GameUtility.convertTitanBattleInfoToList(titanBattleMap);
    }
    
    /**
     * 战斗中显示泰坦皮肤用
     * @return
     */
    public List<Integer> getTitanSkinBattleInfo(long userId){
    	List<Integer> titanSkins = Lists.newArrayList();
    	List<LegendWarTitan> titans = this.getTitans(userId);
    	for(LegendWarTitan titan : titans) {
			titanSkins.add(titan.getType());
			titanSkins.add(titan.getWearSkin());
    	}
    	return titanSkins;
    }

    
    public void titanToBattle(LegendWarTitan titan,long troopId) {
        if (titan == null || !titan.isTitanIdle()) {
            return;
        }
        titan.setTroopId(troopId);
        this.updateTitan(titan);
    }

	public List<ViewTitanState> getTitanState(long userId) {
		List<ViewTitanState> states = Lists.newArrayList();
		for (LegendWarTitan titan : getTitans(userId)) {
			ViewTitanState state = new ViewTitanState();
			state.type = titan.getType();
			state.gid = titan.getGid();
			state.idle = titan.isTitanIdle();
			states.add(state);
		}
		return states;
	}

    public void titanBack(long userId, long troopId) {
    	  List<LegendWarTitan> titans = getTitans(userId);
    	  for(LegendWarTitan titan : titans) {
    		  if(titan != null && titan.getTroopId() == troopId) {
    			  titan.setTroopId(0);
    			  this.updateTitan(titan);
    		  }
    	  }
    }
}
