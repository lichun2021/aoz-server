package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.PetSkillType;
import com.camelgames.doomsdayserver.GameEnums.WarriorType;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;

public class PetConfManager {
    private static PetConfManager instance;
    private List<Integer> initPetGidList = new ArrayList<Integer>();

    public static PetConfManager getInstance() {
        if (instance == null) {
            instance = new PetConfManager();
            instance.init();
        }
        return instance;
    }

    public void init() {
        initPetGidList.clear();
        Map<Integer, List<PetConf>> petMap = ConfigManager.getInstance().getPetConfMap();
        for (Integer petType : petMap.keySet()) {
            int initGid = petMap.get(petType).get(0).gid;
            if (!initPetGidList.contains(initGid)) {
                initPetGidList.add(initGid);
            }
        }

    }

    public int getRandomPet() {
        return initPetGidList.get(new Random().nextInt(initPetGidList.size()));

    }

    public PetAdvanceConf getPetAdvanceLevelConfBypetLevel(WarriorType warriorType, int level) {
        Map<Integer, List<PetAdvanceConf>> petAdvanceMap = ConfigManager.getInstance().getPetAdvancdConfMap();
        List<PetAdvanceConf> advanceList = petAdvanceMap.get(warriorType.id());
        PetAdvanceConf maxLevelConf = null;
        for (PetAdvanceConf conf : advanceList) {
            if (level >= conf.getNeedLevel()) {
                if (maxLevelConf == null || maxLevelConf.getNeedLevel() < conf.getNeedLevel()) {
                    maxLevelConf = conf;
                }
            }
        }
        return maxLevelConf;
    }

    public PetAdvanceConf getPetAdvanceLevelConf(WarriorType warriorType, int advanceLevel) {
        Map<Integer, List<PetAdvanceConf>> petAdvanceMap = ConfigManager.getInstance().getPetAdvancdConfMap();
        List<PetAdvanceConf> advanceList = petAdvanceMap.get(warriorType.id());
        for (PetAdvanceConf conf : advanceList) {
            if (conf.getAdvanceLevel() == advanceLevel) {
                return conf;
            }
        }
        return null;
    }
    
    
    public PetPassiveSpellConf getPetSkill(int gid, int level) {
        Map<Integer, List<PetPassiveSpellConf>> petSkillMap = ConfigManager.getInstance().getShenshouSpellMap();
        List<PetPassiveSpellConf> levelList = petSkillMap.get(gid);
        if (level < levelList.size()) {
            return levelList.get(level);
        }
        return null;
    }

    public PetSkillType getPetSkillType(int gid) {
        Map<Integer, List<PetPassiveSpellConf>> petSkillMap = ConfigManager.getInstance().getShenshouSpellMap();
        List<PetPassiveSpellConf> levelList = petSkillMap.get(gid);
        return IdEnum.get(PetSkillType.class, levelList.get(0).type);
    }

    public int getPetSkillMaxLevel(int gid) {
        Map<Integer, List<PetPassiveSpellConf>> petSkillMap = ConfigManager.getInstance().getShenshouSpellMap();
        List<PetPassiveSpellConf> levelList = petSkillMap.get(gid);
        return levelList.size() - 1;
    }

    public boolean isPetSkill(int gid) {
        return ConfigManager.getInstance().getShenshouSpellMap().containsKey(gid);
    }

    public int getPetMaxLevel(WarriorType  warriorType) {
        return ConfigManager.getInstance().getPetConfMap().get(warriorType.id()).size() - 1;
    }

    public List<PetConf> getPetLevels(WarriorType  warriorType) {
        return ConfigManager.getInstance().getPetConfMap().get(warriorType.id());
    }

    public PetConf getPetLevelConf(WarriorType  warriorType, int level) {
        List<PetConf> list = ConfigManager.getInstance().getPetConfMap().get(warriorType.id());
        if (list.size() > level) {
            return list.get(level);
        } else {
            return null;
        }
    }

    public int getPetMaxAdvance(WarriorType  warriorType) {
        return ConfigManager.getInstance().getPetAdvancdConfMap().get(warriorType.id()).size() - 1;
    }

    public PetAdvanceConf getPetMaxAdvancd(WarriorType warriorType, int level) {
        return ConfigManager.getInstance().getPetAdvancdConfMap().get(warriorType.id()).get(level);
    }

    public int getPetSkillXpCardEffect(int level) {
        ItemLevelConf itemConf = ItemConfManager.getInstance().getItemLevelConf(GlobalType.itemPetSkillXpCard.getId(), level);
        return itemConf.getEffectValue1();
    }
 
}
