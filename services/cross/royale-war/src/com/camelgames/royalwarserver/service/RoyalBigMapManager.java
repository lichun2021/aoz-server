package com.camelgames.royalwarserver.service;

import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.service.path.BigMap;
import com.camelgames.doomsdayserver.service.path.Int2;
import com.camelgames.doomsdayserver.service.path.JPSFinder;
import com.camelgames.doomsdayserver.service.path.SimpleSubgoalFinder;
import com.camelgames.doomsdayserver.service.path.SubgoalMap;
import com.camelgames.storage.RamCache;
import com.camelgames.tools.Time;

import java.util.List;

public class RoyalBigMapManager {
    public static RoyalBigMapManager instance = new RoyalBigMapManager();

    private RamCache pathCache;
    private volatile BigMap currentMap;
    private volatile SubgoalMap subgoalMap;

    public BigMap getCurrentMap() {
        return currentMap;
    }

    public void onBootstrap() {
        pathCache = new RamCache();
        pathCache.setMaxCapacity(100000);
        pathCache.setDefaultxLifeTime(8 * Time.Hour);

        refreshMap();
    }

    public void refreshMap() {
        BigMap newMap = new BigMap(ConfigManager.getInstance().getRoyalBigMapParamsConf().getBigMap());
        SubgoalMap newSubgoalMap = new SubgoalMap(newMap);
        newSubgoalMap.init();

        currentMap = newMap;
        subgoalMap = newSubgoalMap;
        pathCache.invalidCache();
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
            resultPath = new JPSFinder(RoyalBigMapManager.instance.getCurrentMap()).getPath(startPos, targetPos);
        }
        pathCache.set(key, resultPath);
        LoggerService.debug("getJPSSubgoalCombinePath startPos {} targetPos {} resultPath {}", startPos.toString(), targetPos.toString(), resultPath.toString());
        return resultPath;
    }
}
