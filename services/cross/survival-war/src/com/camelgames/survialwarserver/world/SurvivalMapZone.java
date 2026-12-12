package com.camelgames.survialwarserver.world;

import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarZoneConfig;
import com.camelgames.doomsdayserver.world.MapZone;

public class SurvivalMapZone extends MapZone {
    private SurvivalWarZoneConfig conf;

    protected SurvivalMapZone(int index) {
        super(index);
        conf = ConfigManager.getInstance().getSurvivalWarZoneConfigIdMap().get(index);
    }

    public int getX() {
        return conf.getX();
    }

    public int getY() {
        return conf.getY();
    }

    public int getZ() {
        return conf.getZ();
    }

    /**
     * 两个地格是否相邻 => x,y,z三个差值最大为1
     * @param zone1
     * @param zone2
     * @return
     */
    public static boolean isAdjacent(SurvivalMapZone zone1, SurvivalMapZone zone2) {
        return Math.max(Math.abs(zone2.getX() - zone1.getX()), Math.max(Math.abs(zone2.getY() - zone1.getY()), Math.abs(zone2.getZ() - zone1.getZ()))) == 1;
    }

    @Override
    public String toString() {
        return conf.toString();
    }
}
