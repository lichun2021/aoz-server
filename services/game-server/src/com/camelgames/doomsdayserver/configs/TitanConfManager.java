package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.TitanSkillType;
import com.camelgames.doomsdayserver.GameEnums.WarriorType;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.TitanEquipPartsConf.TitanEquipPartsLevelConf;
import com.camelgames.doomsdayserver.configs.TitanEquipSkillsConf.TitanEquipSkillsLevelConf;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.google.common.collect.Lists;

public class TitanConfManager {
    private static TitanConfManager instance;
    private List<Integer> initTitanGidList = new ArrayList<Integer>();

	public static TitanConfManager getInstance() {
        if (instance == null) {
            instance = new TitanConfManager();
            instance.init();
        }
        return instance;
    }

    public void init() {
        initTitanGidList.clear();
        Map<Integer, List<TitanConf>> titanMap = ConfigManager.getInstance().getTitanConfMap();
        for (Integer petType : titanMap.keySet()) {
            int initGid = titanMap.get(petType).get(0).gid;
            if (!initTitanGidList.contains(initGid)) {
                initTitanGidList.add(initGid);
            }
        }

    }

    public TitanAdvanceConf getTitanAdvanceLevelConf(WarriorType warriorType, int advanceLevel) {
        Map<Integer, List<TitanAdvanceConf>> titanAdvanceMap = ConfigManager.getInstance().getTitanAdvancdConfMap();
        List<TitanAdvanceConf> advanceList = titanAdvanceMap.get(warriorType.id());
        for (TitanAdvanceConf conf : advanceList) {
            if (conf.getAdvanceLevel() == advanceLevel) {
                return conf;
            }
        }
        return null;
    }
    
    
    public TitanPassiveSpellConf getTitanSkill(int gid, int level) {
        Map<Integer, List<TitanPassiveSpellConf>> titanSkillMap = ConfigManager.getInstance().getTitanSpellMap();
        List<TitanPassiveSpellConf> levelList = titanSkillMap.get(gid);
        if (level < levelList.size()) {
            return levelList.get(level);
        }
        return null;
    }

    public TitanSkillType getTitanSkillType(int gid) {
        Map<Integer, List<TitanPassiveSpellConf>> titanSkillMap = ConfigManager.getInstance().getTitanSpellMap();
        List<TitanPassiveSpellConf> levelList = titanSkillMap.get(gid);
        if(levelList == null) {
        	return TitanSkillType.active;
        }
        int typeId = levelList.get(0).type;
        return IdEnum.get(TitanSkillType.class, typeId);
    }

    public int getTitanSkillMaxLevel(int gid) {
//        Map<Integer, List<TitanPassiveSpellConf>> titanSkillMap = ConfigManager.getInstance().getTitanSpellMap();
//        List<TitanPassiveSpellConf> levelList = titanSkillMap.get(gid);
//        return levelList.size() - 1;
    	  WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(gid);
    	  TitanConf titanConf = TitanConfManager.getInstance().getTitanLevelConf(warriorConf.getWtype(), warriorConf.getLevel());
    	  int maxLv = titanConf.getSkillMaxLevel();
    	  return maxLv;
    }

    public boolean isTitanSkill(int gid) {
        return ConfigManager.getInstance().getTitanSpellMap().containsKey(gid);
    }

    public int getTitanMaxLevel(WarriorType  warriorType) {
        return ConfigManager.getInstance().getTitanConfMap().get(warriorType.id()).size() - 1;
    }

    public List<TitanConf> getTitanLevels(WarriorType  warriorType) {
        return ConfigManager.getInstance().getTitanConfMap().get(warriorType.id());
    }

    public TitanConf getTitanLevelConf(WarriorType  warriorType, int level) {
        List<TitanConf> list = ConfigManager.getInstance().getTitanConfMap().get(warriorType.id());
        if (list.size() > level) {
            return list.get(level);
        } else {
            return null;
        }
    }

    public int getTitanMaxAdvance(WarriorType  warriorType) {
        return ConfigManager.getInstance().getTitanAdvancdConfMap().get(warriorType.id()).size() - 1;
    }

    public TitanAdvanceConf getTitanMaxAdvancd(WarriorType warriorType, int level) {
        return ConfigManager.getInstance().getTitanAdvancdConfMap().get(warriorType.id()).get(level);
    }

    public int getTitanSkillXpCardEffect(int level) {
        ItemLevelConf itemConf = ItemConfManager.getInstance().getItemLevelConf(GlobalType.itemPetSkillXpCard.getId(), level);
        return itemConf.getEffectValue1();
    }
    
    public List<Integer> getInitTitanGidList() {
		return initTitanGidList;
	}

    public boolean isCostActiveTitan(int type) {
        List<TitanConf> list = ConfigManager.getInstance().getTitanConfMap().get(type);
        if (list != null) {
            TitanConf conf = list.get(0);
            return conf.isCostActiveType();
        }
        return false;
    }
    
    public int getEquipPartMaxLevel(int partGid) {
    	TitanEquipPartsConf conf = ConfigManager.getInstance().getTitanEquipPartsConfMap().get(partGid);
    	TitanEquipPartsLevelConf maxLevelConf = conf.getMaxLevelConf();
    	
    	return maxLevelConf.getLevel();
    }
    
    public int getEquipSkillMaxLevel(int skillGid) {
    	TitanEquipSkillsConf conf = ConfigManager.getInstance().getTitanEquipSkillsConfMap().get(skillGid);
    	TitanEquipSkillsLevelConf maxLevelConf = conf.getMaxLevelConf();
    	
    	return maxLevelConf.getLevel();
    }
    
    public TitanEquipPartsLevelConf getEquipPartsLevelConf(int partGid,int level) {
    	TitanEquipPartsConf conf = ConfigManager.getInstance().getTitanEquipPartsConfMap().get(partGid);
    	for(TitanEquipPartsLevelConf levelConf : conf.levelConfs) {
    		if(levelConf.getLevel() == level) {
    			return levelConf;
    		}
    	}
    	return null;
    }
    
    public TitanEquipSkillsLevelConf getEquipSkillLevelConf(int skillGid,int level) {
    	TitanEquipSkillsConf conf = ConfigManager.getInstance().getTitanEquipSkillsConfMap().get(skillGid);
    	for(TitanEquipSkillsLevelConf levelConf : conf.levelConfs) {
    		if(levelConf.getLevel() == level) {
    			return levelConf;
    		}
    	}
    	return null;
    }
    
    public List<TitanEquipPartsConf> getEquipPartsConfs(int equipGid){
		Map<Integer, TitanEquipPartsConf> equipPartsConfMap = ConfigManager.getInstance().getTitanEquipPartsConfMap();
		List<TitanEquipPartsConf> equipPartsConfs = Lists.newArrayList();
		for(TitanEquipPartsConf conf : equipPartsConfMap.values()) {
			if(conf.getEquipGid() == equipGid) {
				equipPartsConfs.add(conf);
			}
		}
		
		return equipPartsConfs;
	}
	
	public TitanEquipSkillsConf getEquipSkillsConf(int equipGid) {
		Map<Integer, TitanEquipSkillsConf> equipSkillsConfMap = ConfigManager.getInstance().getTitanEquipSkillsConfMap();
		
		for(TitanEquipSkillsConf conf : equipSkillsConfMap.values()) {
			if(conf.getEquipGid() == equipGid) {
				return conf;
			}
		}
		
		return null;
	}
 
}
