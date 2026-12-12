package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.NpcConfType;
import com.google.common.collect.Lists;

public class NpcConfManager {
    private static NpcConfManager instance;

    public static NpcConfManager getInstance() {
        if (instance == null) {
            instance = new NpcConfManager();
        }
        return instance;
    }

    private NpcConfManager() {
        instance = this;
    }

    public NpcConf getNpcConfig(int gid, int level) {
        return getNpcConfig(gid, NpcConfType.DefaultType, level);
    }

    public NpcConf getNpcConfig(int gid, NpcConfType type, int level) {
        return getNpcConfigs(gid, type).get(level);
    }

    public List<NpcConf> getNpcConfigs(int gid) {
        return ConfigManager.getInstance().getNpcConfigs().get(gid);
    }

    public List<NpcConf> getNpcConfigs(int gid, NpcConfType type) {
        List<NpcConf> list = Lists.newArrayList();
        for (NpcConf conf : getNpcConfigs(gid)) {
            if (conf.getType() == type.id()) {
                list.add(conf);
            }
        }
        return list;
    }

}
