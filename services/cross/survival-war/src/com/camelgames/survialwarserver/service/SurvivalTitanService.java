package com.camelgames.survialwarserver.service;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.TitanSkillType;
import com.camelgames.doomsdayserver.GameEnums.WarriorType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.TitanAdvanceConf;
import com.camelgames.doomsdayserver.configs.TitanConfManager;
import com.camelgames.doomsdayserver.configs.TitanEquipPartsConf;
import com.camelgames.doomsdayserver.configs.TitanEquipPartsConf.TitanEquipPartsLevelConf;
import com.camelgames.doomsdayserver.configs.TitanEquipSkillsConf;
import com.camelgames.doomsdayserver.configs.TitanPassiveSpellConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTitanState;
import com.camelgames.storage.EntryObject;
import com.camelgames.survialwarserver.GameStorageManager;
import com.camelgames.survialwarserver.bean.SurvivalWarTitan;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SurvivalTitanService {
    public static SurvivalTitanService instance;

    protected GameStorageManager storageManager;

    public SurvivalTitanService() {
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
    	List<SurvivalWarTitan> titans = this.getTitans(userId);
    	for(SurvivalWarTitan titan : titans) {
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
        List<SurvivalWarTitan> titans = this.getTitans(userId);
        for(SurvivalWarTitan titan : titans) {
            titanSkins.add(titan.getType());
            titanSkins.add(titan.getWearSkin());
        }
        return titanSkins;
    }

    public void titanToBattle(SurvivalWarTitan titan,long troopId) {
        if (titan == null || !titan.isTitanIdle()) {
            return;
        }
        titan.setTroopId(troopId);
        this.updateTitan(titan);
    }

    public SurvivalWarTitan getTitan(long userId, int type) {
        List<SurvivalWarTitan> titanList = getTitans(userId);
        SurvivalWarTitan titan = null;
        for(SurvivalWarTitan t : titanList) {
            if(t.getType() == type) {
                titan = t;
            }
        }
        return titan;
    }

    public List<SurvivalWarTitan> getTitans(long userId){
        return this.findByOwnerId(SurvivalWarTitan.class, userId);
    }

    public void createTitan(SurvivalWarTitan ent) {
        this.storageManager.create(ent);
    }

    public void updateTitan(SurvivalWarTitan titan) {
        this.storageManager.update(titan);
        SurvivalArmyService.instance.updateViewSWUserData(titan.getUserId());
    }

    public List<ViewTitanState> getTitanState(long userId) {
        List<ViewTitanState> states = Lists.newArrayList();
        for (SurvivalWarTitan titan : getTitans(userId)) {
            ViewTitanState state = new ViewTitanState();
            state.type = titan.getType();
            state.gid = titan.getGid();
            state.idle = titan.isTitanIdle();
            states.add(state);
        }
        return states;
    }
    
    public void titanBack(long userId, long troopId) {
  	  List<SurvivalWarTitan> titans = getTitans(userId);
  	  for(SurvivalWarTitan titan : titans) {
  		  if(titan != null && titan.getTroopId() == troopId) {
  			  titan.setTroopId(0);
  			  this.updateTitan(titan);
  		  }
  	  }
    }

    public List<Integer> getTitanBattleInfo(int type, int stage, int skillLevel, int equipSkillLevel) {
        List<TitanAdvanceConf> list = ConfigManager.getInstance().getTitanAdvancdConfMap().get(type);
        int advanceLevel = stage / 10; // 10 -> 1,0 40 -> 3, 10
        int advanceNum = stage % 10;
        if (advanceLevel == list.size()) {
            advanceLevel--;
            advanceNum = 10;
        }
        List<Integer> ret = new ArrayList<>();
        for (int i = 0; i <= advanceLevel; i++) {
            TitanAdvanceConf conf = TitanConfManager.getInstance().getTitanAdvanceLevelConf(IdEnum.get(WarriorType.class, type), i);
            List<Integer> skills = conf.getActivateSkill();
            for (int skill : skills) {
                TitanSkillType skillType = TitanConfManager.getInstance().getTitanSkillType(skill);
                if (skillType == TitanSkillType.active) {
                    ret.add(skill);
                    ret.add(skillLevel);
                }
            }
            List<Integer> unlock = conf.getPassiveUnlock();
            for (int j = 0; j < unlock.size(); j++) {
                int level = unlock.get(j);
                if (advanceLevel > i || advanceNum >= level) {
                    int skill = conf.getPassiveSkill().get(j);
                    TitanSkillType skillType = TitanConfManager.getInstance().getTitanSkillType(skill);
                    if (skillType == TitanSkillType.active) {
                        ret.add(skill);
                        ret.add(skillLevel);
                    }
                }
            }
            if (advanceLevel > i || advanceNum >= conf.getEquipUnlock()) {
                int equipGid = conf.getEquipGid();
                TitanEquipSkillsConf equipSkillConf = TitanConfManager.getInstance().getEquipSkillsConf(equipGid);
                if (equipSkillConf != null) {
                    TitanSkillType skillType = TitanConfManager.getInstance().getTitanSkillType(equipSkillConf.getGid());
                    if (skillType == TitanSkillType.active) {
                        ret.add(equipSkillConf.getGid());
                        ret.add(equipSkillLevel);
                    }
                }
            }
        }
        return ret;
    }

    public Map<Integer, Integer> getTitanEffect(int type, int stage, int skillLevel, int equipPartLevel) {
        List<TitanAdvanceConf> list = ConfigManager.getInstance().getTitanAdvancdConfMap().get(type);
        int advanceLevel = stage / 10; // 10 -> 1,0 40 -> 3, 10
        int advanceNum = stage % 10;
        if (advanceLevel == list.size()) {
            advanceLevel--;
            advanceNum = 10;
        }
        Map<Integer, Integer> ret = new HashMap<>();
        TitanAdvanceConf conf = TitanConfManager.getInstance().getTitanAdvanceLevelConf(IdEnum.get(WarriorType.class, type), advanceLevel);
        int effectGid1 = conf.getEffectId1();
        int effectValue1 = conf.getEffectValue1().get(advanceLevel);
        int effectGid2 = conf.getEffectId2();
        int effectValue2 = conf.getEffectValue2().get(advanceLevel);
        int effectGid3 = conf.getEffectId3();
        int effectValue3 = conf.getEffectValue3().get(advanceLevel);
        if (effectValue1 > 0) {
            ret.put(effectGid1, effectValue1);
        }
        if (effectValue2 > 0) {
            ret.put(effectGid2, effectValue2);
        }
        if (effectValue3 > 0) {
            ret.put(effectGid3, effectValue3);
        }
        for (int i = 0; i <= advanceLevel; i++) {
            List<Integer> skills = conf.getActivateSkill();
            for (int skill : skills) {
                TitanSkillType skillType = TitanConfManager.getInstance().getTitanSkillType(skill);
                if (skillType == TitanSkillType.passive) {
                    getSkillEffect(skillLevel, ret, skill);
                }
            }
            List<Integer> unlock = conf.getPassiveUnlock();
            for (int j = 0; j < unlock.size(); j++) {
                int level = unlock.get(j);
                if (advanceLevel > i || advanceNum >= level) {
                    int skill = conf.getPassiveSkill().get(j);
                    TitanSkillType skillType = TitanConfManager.getInstance().getTitanSkillType(skill);
                    if (skillType == TitanSkillType.passive) {
                        getSkillEffect(skillLevel, ret, skill);
                    }
                }
            }

            if (advanceLevel > i || advanceNum >= conf.getEquipUnlock()) {
                int equipGid = conf.getEquipGid();
                List<TitanEquipPartsConf> partsConfs = TitanConfManager.getInstance().getEquipPartsConfs(equipGid);
                if (partsConfs != null) {
                    for (TitanEquipPartsConf partsConf : partsConfs) {
                        TitanEquipPartsLevelConf lvConf = TitanConfManager.getInstance().getEquipPartsLevelConf(partsConf.getGid(), equipPartLevel);
                        List<Integer> confEffects = lvConf.getAttributeEffect();
                        if(confEffects.size() > 0) {
                            for (int j = 0; j < confEffects.size(); j += 2) {
                                int effGid = confEffects.get(j);
                                int value = confEffects.get(j + 1);
                                ret.put(effGid, ret.getOrDefault(effGid, 0) + value);
                            }
                        }
                    }
                }
            }

        }
        return ret;
    }

    private void getSkillEffect(int skillLevel, Map<Integer, Integer> ret, int skill) {
        TitanPassiveSpellConf skillConf = TitanConfManager.getInstance().getTitanSkill(skill, skillLevel);
        List<Integer> confEffects = skillConf.getAttributeEffect();
        if(confEffects.size() > 0) {
            for (int j = 0; j < confEffects.size(); j += 2) {
                int effGid = confEffects.get(j);
                int value = confEffects.get(j + 1);
                ret.put(effGid, ret.getOrDefault(effGid, 0) + value);
            }
        }
    }
}
