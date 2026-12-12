package com.camelgames.expeditionwarserver.world;

import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.tools.Time;

public class ExpeditionProtectManager {

    public static long getNodeProtectTime(int gid) {
        if (gid == GlobalType.mapExpeditionBaseTower.id()) {
            return GlobalConf.instance.getExpeditionWarBaseProtectTime() * Time.Second;
        } else if (gid == GlobalType.mapExpeditionBuffTower.id() || gid == GlobalType.mapExpeditionWatchTower.id()) {
            return GlobalConf.instance.getExpeditionWarTowerProtectTime() * Time.Second;
        }
        return 0;
    }

}
