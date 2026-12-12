package com.camelgames.doomsdayserver.configs;

public class ItemMojoConfManager {

    public static ItemMojoConfManager instance = new ItemMojoConfManager();

    public float getMojo(int gid, int lvl) {
        for (ItemMojoConf conf : ConfigManager.getInstance().getItemMojoConfList()) {
            if (conf.getGid() == gid && conf.getLevel() == lvl) {
                return conf.getMojo();
            }
        }
        return 0;
    }

}
