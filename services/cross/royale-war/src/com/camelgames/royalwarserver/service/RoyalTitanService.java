package com.camelgames.royalwarserver.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameEnums.TitanSkillType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.TitanConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFighterState;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTitanState;
import com.camelgames.royalwarserver.GameStorageManager;
import com.camelgames.royalwarserver.bean.RoyalWarTitan;
import com.camelgames.storage.EntryObject;
import com.google.common.collect.Lists;

public class RoyalTitanService {
    public static RoyalTitanService instance;

    protected GameStorageManager storageManager;

    public RoyalTitanService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public <T extends EntryObject> List<T> findByOwnerId(Class<T> clazz, long userId) {
        return this.storageManager.query(clazz, userId);
    }
    
    public List<Integer> getTitanBattleInfo(long userId) {
    	Map<Integer, List<Integer>> titanBattleMap = new HashMap<Integer, List<Integer>>();
    	List<RoyalWarTitan> titans = this.getTitans(userId);
    	for(RoyalWarTitan titan : titans) {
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
        List<RoyalWarTitan> titans = this.getTitans(userId);
        for(RoyalWarTitan titan : titans) {
            titanSkins.add(titan.getType());
            titanSkins.add(titan.getWearSkin());
        }
        return titanSkins;
    }

    public void titanToBattle(RoyalWarTitan titan,long troopId) {
        if (titan == null || !titan.isTitanIdle()) {
            return;
        }
        titan.setTroopId(troopId);
        this.updateTitan(titan);
    }

    public RoyalWarTitan getTitan(long userId, int type) {
        List<RoyalWarTitan> titanList = getTitans(userId);
        RoyalWarTitan titan = null;
        for(RoyalWarTitan t : titanList) {
            if(t.getType() == type) {
                titan = t;
            }
        }
        return titan;
    }

    public List<RoyalWarTitan> getTitans(long userId){
        return this.findByOwnerId(RoyalWarTitan.class, userId);
    }

    public void createTitan(RoyalWarTitan ent) {
        this.storageManager.create(ent);
    }

    public void updateTitan(RoyalWarTitan titan) {
        this.storageManager.update(titan);
        RoyalArmyService.instance.updateViewRWUserData(titan.getUserId());
    }

    public List<ViewTitanState> getTitanState(long userId) {
        List<ViewTitanState> states = Lists.newArrayList();
        for (RoyalWarTitan titan : getTitans(userId)) {
            ViewTitanState state = new ViewTitanState();
            state.type = titan.getType();
            state.gid = titan.getGid();
            state.idle = titan.isTitanIdle();
            states.add(state);
        }
        return states;
    }
    
    public void titanBack(long userId, long troopId) {
  	  List<RoyalWarTitan> titans = getTitans(userId);
  	  for(RoyalWarTitan titan : titans) {
  		  if(titan != null && titan.getTroopId() == troopId) {
  			  titan.setTroopId(0);
  			  this.updateTitan(titan);
  		  }
  	  }
  }
}
