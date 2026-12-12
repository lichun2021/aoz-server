package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.camelgames.doomsdayserver.configs.EnergyConf.EnergyLevelConf;
import com.camelgames.doomsdayserver.configs.EquipConf.EquipLevelConf;
import com.camelgames.doomsdayserver.configs.UserTechConf.UserTechLevelConf;
import com.camelgames.doomsdayserver.messagepack.messages.TypeCount;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

public class EquipConfManager {

    private static EquipConfManager instance;

    public static EquipConfManager getInstance() {
        if (instance == null) {
            synchronized (EquipConfManager.class) {
                EquipConfManager temp = instance;
                if (temp == null) {
                    synchronized (EquipConfManager.class) {
                        temp = new EquipConfManager();
                    }
                    instance = temp;
                }
            }
        }
        return instance;
    }

    private EquipConfManager() {

    }

    public TypeCount getTypeCountByTech(int gid, int lvl) {
        UserTechConf conf = ConfigManager.getInstance().getUserTechConfMap().get(gid);
        if (conf != null) {
            for (UserTechLevelConf lvlConf : conf.getLevelConfs()) {
                if (lvl == lvlConf.getLevel()) {
                    return lvlConf.getTypeCount();
                }
            }
        } else {
            LoggerService.debug("gid :" + gid + " lvl:" + lvl);
        }
        return null;
    }

    public int getEquipEffectValue(int gid, int lvl, TechEffectType type) {
        int count = 0;

        EquipLevelConf conf = ConfigManager.getInstance().getEquipConfMap().get(gid).getEquipLevelConf(lvl);
        if (conf == null) {
            LoggerService.error("can not find equip conf!gid={}, lvl={}", gid, lvl);
            return count;
        }
        List<Integer> effects = conf.getEffects();
        for (int i = 0; i < effects.size(); i += 2) {
            if (effects.get(i) == type.id()) {
                count += effects.get(i + 1);
            }
        }
        return count;
    }
    
    public List<Integer> getMatrixEffects(int id, int lvl) {
        List<Integer> effect = new ArrayList<>();
        EnergyConf conf = ConfigManager.getInstance().getEnergyConfList().get(id);
        if (conf == null) {
            LoggerService.error("can not find matrix conf! id = {}", id);
            return effect;
        }
        if (lvl >= -1) {
            effect.addAll(conf.getEffect());
        }
        if (lvl >= 0) {
            List<EnergyLevelConf> lvConfs = conf.getLevelConf();
            for (int i = 0; i <= lvl; i++) {
                EnergyLevelConf lvConf = lvConfs.get(i);
                effect.addAll(lvConf.getEffect());
            }
        }
        return effect;
    }
    
    public int getMatrixEffects(int id, int lvl, TechEffectType type) {
        int count = 0;
        List<Integer> effects = new ArrayList<>();
        EnergyConf conf = ConfigManager.getInstance().getEnergyConfList().get(id);
        if (conf == null) {
            LoggerService.error("can not find matrix conf! id = {}", id);
            return count;
        }
        if (lvl >= -1) {
            effects.addAll(conf.getEffect());
        }
        if (lvl >= 0) {
            List<EnergyLevelConf> lvConfs = conf.getLevelConf();
            for (int i = 0; i <= lvl; i++) {
                EnergyLevelConf lvConf = lvConfs.get(i);
                effects.addAll(lvConf.getEffect());
            }
        }
        for (int i = 0; i < effects.size(); i += 2) {
            if (effects.get(i) == type.id()) {
                count += effects.get(i + 1);
            }
        }
        return count;
    }
    
    public List<Integer> getEquipEffects(int gid, int lvl) {
        EquipLevelConf conf = ConfigManager.getInstance().getEquipConfMap().get(gid).getEquipLevelConf(lvl);
        if (conf == null) {
            LoggerService.error("can not find equip conf!gid={}, lvl={}", gid, lvl);
        }
        return conf != null ? conf.getEffects() : null;
    }

    public List<Integer> getDiamondEffects(int gid) {
        DiamondConf diamondConf = ConfigManager.getInstance().getDiamondConfMap().get(gid);
        if (diamondConf == null) {
            LoggerService.error("can not find diamond conf!gid={}", gid);
        }
        return diamondConf != null ? diamondConf.getEffects() : null;
    }

    public int getDiamondEffectValue(int gid, TechEffectType type){
        int count = 0;
        DiamondConf diamondConf = ConfigManager.getInstance().getDiamondConfMap().get(gid);
        if(diamondConf == null){
            LoggerService.error("can not find diamond conf!gid={}", gid);
            return count;
        }
        List<Integer> effects = diamondConf.getEffects();
        for (int i = 0; i < effects.size(); i += 2) {
            if (effects.get(i) == type.id()) {
                count += effects.get(i + 1);
            }
        }
        return count;
    }

    public List<Integer> getMinLevelList() {
        Set<Integer> list = Sets.newHashSet();
        for (EquipConf temp : ConfigManager.getInstance().getEquipConfMap().values()) {
            list.add(temp.getMinLevel());
        }
        return Lists.newArrayList(list);
    }

    public int getRandomMaterialGid() {
        RandomElementFactory<Integer> factory = new RandomElementFactory<Integer>();
        for (int tempGid : ConfigManager.getInstance().getMaterialConfMap().keySet()) {
            factory.add(tempGid, 10);
        }
        return factory.get();
    }
    
    public int getEquipSlot(int equipGid) {
        return ConfigManager.getInstance().getEquipConfMap().get(equipGid).getPos();
    }


}
