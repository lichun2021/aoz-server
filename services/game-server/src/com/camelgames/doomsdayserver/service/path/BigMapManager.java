package com.camelgames.doomsdayserver.service.path;

import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.WorldMapManager;
import com.camelgames.doomsdayserver.world.WorldMapRegion;
import com.camelgames.doomsdayserver.world.WorldMapRegionManager;
import com.camelgames.doomsdayserver.world.WorldStage;
import com.camelgames.doomsdayserver.world.WorldStageManager;
import com.camelgames.storage.RamCache;
import com.camelgames.tools.Time;

import java.util.List;

public class BigMapManager {
    public static BigMapManager instance = new BigMapManager();
    private volatile BigMap currentMap;
    private volatile SubgoalMap subgoalMap;

    private byte[][] stageMap;

    private RamCache pathCache;

    public BigMap getCurrentMap() {
        return currentMap;
    }

    public SubgoalMap getSubgoalMap() {
        return subgoalMap;
    }

    public void onBootstrap() {
        pathCache = new RamCache();
        pathCache.setMaxCapacity(100000);
        pathCache.setDefaultxLifeTime(8 * Time.Hour);

        stageMap = new byte[WorldMapManager.instance.getMapWidth()][WorldMapManager.instance.getMapHeight()];
        for (int x = 0; x < WorldMapManager.instance.getMapWidth(); x++) {
            for (int y = 0; y < WorldMapManager.instance.getMapHeight(); y++) {
                List<WorldMapRegion> regions = WorldMapRegionManager.instance.getWorldMapRegionsByNodeId(MapNode.toId(x, y));
                if (regions.size() > 0) {
                    stageMap[x][y] = (byte) regions.get(0).getWorldStage();
                }
            }
        }
        refreshMap();
    }

    public void refreshMap() {
        WorldStage worldStage = WorldStageManager.getInstance().getStageRead();
        BigMap newMap = createStageMap(worldStage.getStageLevel());
        SubgoalMap newSubgoalMap = new SubgoalMap(newMap);
        newSubgoalMap.init();
        
        currentMap = newMap;
        subgoalMap = newSubgoalMap;
        pathCache.invalidCache();
    }

    public BigMap createStageMap(int level) {
        BigMap newMap = new BigMap(ConfigManager.getInstance().getBigMapParamsConf().getBigMap());
        if (level < WorldMapRegionManager.instance.getAllRegionOpenStage()) { //表示还有一些区域没有开放
            newMap.fillStageData(stageMap, level);
        }
        return newMap;
    }

    public List<Int2> getJPSPath(Int2 startPos, Int2 targetPos) {
        String key = startPos.toString() + targetPos.toString();
        List<Int2> cachedPath = (List<Int2>)pathCache.get(key);
        if (cachedPath != null) {
            return cachedPath;
        }
        BigMap map = BigMapManager.instance.getCurrentMap();
        JPSFinder finder = new JPSFinder(map);
        List<Int2> path = finder.getPath(startPos, targetPos);
        pathCache.set(key, path);
        return path;
    }

    public static List<Int2> testGetJPSSubgoalCombinePath(Int2 startPos, Int2 targetPos, BigMap bigMap, SubgoalMap subgoalMap) {
        SimpleSubgoalFinder finder = new SimpleSubgoalFinder(subgoalMap);
        List<Int2> resultPath = null;
        resultPath = finder.getDirectPath(startPos, targetPos);
        if (resultPath == null) {
            resultPath = new JPSFinder(bigMap).getPath(startPos, targetPos);
            if (resultPath != null && resultPath.size() >= 3) {
                resultPath = finder.reduceTurnpointPath(resultPath);
            }
        }

        if (resultPath == null || resultPath.size() == 0) {
            return null;
        } else {
            return resultPath;
        }
    }

    /**
     * JPS和Subgoal的混合模型，加入了一个在直接有路的时候快速计算的方法
     * 
     * @param startPos
     * @param targetPos
     * @return
     */
    public List<Int2> getJPSSubgoalCombinePath(Int2 startPos, Int2 targetPos) {
        String key = startPos.toString() + targetPos.toString();
        List<Int2> cachedPath = (List<Int2>) pathCache.get(key);
        if (cachedPath != null) {
            return cachedPath;
        }

        SimpleSubgoalFinder finder = new SimpleSubgoalFinder(subgoalMap);
        List<Int2> resultPath = null;
        resultPath = finder.getDirectPath(startPos, targetPos);
        if (resultPath == null) {
            resultPath = new JPSFinder(BigMapManager.instance.getCurrentMap()).getPath(startPos, targetPos);
        }
        pathCache.set(key, resultPath);
        return resultPath;
    }

    public List<Int2> getSimpleSubgoalPath(Int2 startPos, Int2 targetPos) {
        String key = startPos.toString() + targetPos.toString();
        List<Int2> cachedPath = (List<Int2>) pathCache.get(key);
        if (cachedPath != null) {
            return cachedPath;
        }
        SimpleSubgoalFinder finder = new SimpleSubgoalFinder(subgoalMap);
        List<Int2> path = finder.getPath(startPos, targetPos);
        pathCache.set(key, path);
        return path;
    }

}
