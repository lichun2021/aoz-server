package com.camelgames.doomsdayserver.configs;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.Rect;
import com.camelgames.doomsdayserver.world.MapNode;

public class MapBuildingConfManager {
    private static MapBuildingConfManager instance;

    public static MapBuildingConfManager getInstance() {
        if (instance == null) {
            instance = new MapBuildingConfManager();
        }
        return instance;
    }

    private MapBuildingConfManager() {
    }

    public MapBuildingConf getMapBuildingConf(int gid, int level) {
        List<MapBuildingConf> list = ConfigManager.getInstance().getMapBuildingConfMap().get(gid);
        if (list != null) {
            for (int i = level; i >= 0; i--) {
                for (MapBuildingConf mbc : list) {
                    if (mbc.level == i)
                        return mbc;
                }
            }
        }
        return null;
    }

    Map<Integer, List<MapBuildingConf>> getMapBuildingConfMap() {
        return ConfigManager.getInstance().getMapBuildingConfMap();
    }

    public Rect getRect(int gid, long nodeId) {
        MapBuildingConf mapBuildingConf = MapBuildingConfManager.getInstance().getMapBuildingConf(gid, 0);
        int width = mapBuildingConf.getWidth();
        int heigth = mapBuildingConf.getHeight();
        int x = MapNode.idToX(nodeId);
        int y = MapNode.idToY(nodeId);
        return new Rect(x, y, x + width, y + heigth);

    }
}
