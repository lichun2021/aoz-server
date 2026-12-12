package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;

public class ItemConfManager {
    private static ItemConfManager instance;

    public static ItemConfManager getInstance() {
        if (instance == null) {
            instance = new ItemConfManager();
        }
        return instance;
    }

    private ItemConfManager() {

    }

    public ItemConf getItemConf(int gid) {
        return ConfigManager.getInstance().getItemConfMap().get(gid);
    }

    public ItemLevelConf getItemLevelConf(int gid, int level) {
        ItemConf itemConf = getItemConf(gid);
        if (itemConf != null) {
            List<ItemLevelConf> confs = itemConf.getLevelConfs();
            for (ItemLevelConf conf : confs) {
                if (conf.getLevel() == level)
                    return conf;
            }
        }
        return null;
    }

}