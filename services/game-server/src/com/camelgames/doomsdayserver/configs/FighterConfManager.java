package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.configs.FighterSkillConf.FighterSkillLevelConf;
import com.google.common.collect.Lists;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class FighterConfManager {

    private static FighterConfManager instance;

    public static FighterConfManager getInstance() {
        if (instance == null) {
            instance = new FighterConfManager();
        }
        return instance;
    }

    public int getFighterMaxLevel() {
        return ConfigManager.getInstance().getFighterLevelConfs().size() - 1;
    }

    public FighterLevelConf getInitFighterLevelConf() {
        return ConfigManager.getInstance().getFighterLevelConfs().get(0);
    }

    public FighterLevelConf getFighterLevelConf(int level) {
        List<FighterLevelConf> fighterLevelConfs = ConfigManager.getInstance().getFighterLevelConfs();
        if (fighterLevelConfs.size() > level) {
            return fighterLevelConfs.get(level);
        } else {
            return null;
        }
    }

    public FighterLevelConf getFighterLevelConfByGid(int gid) {
        List<FighterLevelConf> fighterLevelConfs = ConfigManager.getInstance().getFighterLevelConfs();
        for (FighterLevelConf conf : fighterLevelConfs) {
            if (conf.getGid() == gid) {
                return conf;
            }
        }
        return null;
    }

    public int getFighterMaxAdvanceLevel() {
        return ConfigManager.getInstance().getFighterAdvanceConfs().size() - 1;
    }

    public int getInitFighterSkillGid() {
        return ConfigManager.getInstance().getFighterAdvanceConfs().get(0).getActiveSkill();
    }

    public List<Integer> getFighterSkillGidsByType(int type) {
        Map<Integer, FighterSkillConf> fighterSkillConfMap = ConfigManager.getInstance().getFighterSkillConfs();
        List<Integer> skillGids = Lists.newArrayList();
        for (Entry<Integer, FighterSkillConf> entry : fighterSkillConfMap.entrySet()) {
            if (entry.getValue().getType() == type) {
                skillGids.add(entry.getKey());
            }
        }
        return skillGids;
    }

    public FighterAdvanceConf getFighterAdvanceConf(int advanceLevel) {
        List<FighterAdvanceConf> fighterAdvanceConfs = ConfigManager.getInstance().getFighterAdvanceConfs();
        if (fighterAdvanceConfs.size() > advanceLevel) {
            return fighterAdvanceConfs.get(advanceLevel);
        } else {
            return null;
        }
    }

    public FighterAdvanceConf getFighterAdvanceConfBySkillGid(int skillGid) {
        List<FighterAdvanceConf> fighterAdvanceConfs = ConfigManager.getInstance().getFighterAdvanceConfs();
        for (FighterAdvanceConf fighterAdvanceConf : fighterAdvanceConfs) {
            if (fighterAdvanceConf.getActiveSkill() == skillGid || fighterAdvanceConf.getPassiveSkill().contains(skillGid)) {
                return fighterAdvanceConf;
            }
        }
        return null;
    }

    public FighterSkillConf getFighterSkillConf(int gid) {
        return ConfigManager.getInstance().getFighterSkillConfs().get(gid);
    }

    public FighterSkillLevelConf getFighterSkillLevelConf(int gid, int level) {
        Map<Integer, FighterSkillConf> confMap = ConfigManager.getInstance().getFighterSkillConfs();
        if (confMap.containsKey(gid)) {
            List<FighterSkillLevelConf> fighterSkillLevelConfs = confMap.get(gid).getFighterSkillLevelConfs();
            for (FighterSkillLevelConf fighterSkillLevelConf : fighterSkillLevelConfs) {
                if (fighterSkillLevelConf.getLevel() == level) {
                    return fighterSkillLevelConf;
                }
            }
        }
        return null;
    }

    public List<Integer> getFighterSkillGids(int advance, int advanceNum) {
        List<Integer> fighterSkillGids = Lists.newArrayList();
        for (FighterAdvanceConf fighterAdvanceConf : ConfigManager.getInstance().getFighterAdvanceConfs()) {
            if (fighterAdvanceConf.getAdvanceLevel() < advance) {
                fighterSkillGids.add(fighterAdvanceConf.getActiveSkill());
                fighterSkillGids.addAll(fighterAdvanceConf.getPassiveSkill());
            } else if (fighterAdvanceConf.getAdvanceLevel() == advance) {
                fighterSkillGids.add(fighterAdvanceConf.getActiveSkill());
                List<Integer> passiveUnlock = fighterAdvanceConf.getPassiveUnlock();
                List<Integer> passiveSkill = fighterAdvanceConf.getPassiveSkill();
                for (int i = 0; i < passiveUnlock.size(); ++i) {
                    if (advanceNum >= passiveUnlock.get(i)) {
                        fighterSkillGids.add(passiveSkill.get(i));
                    }
                }
            }
        }
        return fighterSkillGids;
    }
}
