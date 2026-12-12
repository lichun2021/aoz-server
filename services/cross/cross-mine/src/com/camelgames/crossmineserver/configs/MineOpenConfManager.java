package com.camelgames.crossmineserver.configs;

import java.util.List;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeMap;

import com.camelgames.doomsdayserver.configs.Cell;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.configs.Sheet;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class MineOpenConfManager {
    public final static MineOpenConfManager instance = new MineOpenConfManager();

    /**
     * key: playerCount, 按照从小到大排序
     * 
     */
    private TreeMap<Integer, List<MineOpenConf>> confMap;;

    /**
     * 配置里面总共有多少个Region;
     */
    //    private TreeSet<Integer> regionMap;
    private TreeMap<Integer, RegionInfo> regionMap;

    public class RegionInfo {
        int maxOpenLevel;
        int minOpenLevel;

        public int getMaxOpenLevel() {
            return maxOpenLevel;
        }

        public int getMinOpenLevel() {
            return minOpenLevel;
        }

    }

    public void loadConf(String fileName) throws Exception {
        TreeMap<Integer, List<MineOpenConf>> map = Maps.newTreeMap();

        for (Row row : Sheet.readSheet(fileName).getRows()) {
            int playerCount = row.getInt("players");
            List<MineOpenConf> confs = Lists.newArrayList();
            for (Cell cell : row.cells) {
                String name = cell.getName();
                if (name.matches("M[0-9]{3}")) {
                    int regionId = Integer.parseInt(name.substring(1, 2));
                    int level = ConfUtil.getDataLevel(Integer.parseInt(name.substring(2)));
                    confs.add(new MineOpenConf(playerCount, regionId, level, cell.getInt()));
                }
            }
            map.put(playerCount, confs);
        }
        confMap = map;
        regionMap = new TreeMap<>();
        for (List<MineOpenConf> confs : confMap.values()) {
            for (MineOpenConf conf : confs) {
                RegionInfo regionInfo = regionMap.get(conf.getRegionId());
                if (regionInfo == null) {
                    regionInfo = new RegionInfo();
                    regionInfo.maxOpenLevel = regionInfo.minOpenLevel = conf.getLevel();
                    regionMap.put(conf.getRegionId(), regionInfo);
                } else {
                    regionInfo.maxOpenLevel = Math.max(regionInfo.maxOpenLevel, conf.getLevel());
                    regionInfo.minOpenLevel = Math.min(regionInfo.minOpenLevel, conf.getLevel());
                }
            }
        }
    }

    public List<MineOpenConf> getMineOpenConfs(int playerCount) {
        Entry<Integer, List<MineOpenConf>> entry = confMap.floorEntry(playerCount);
        return entry != null ? entry.getValue() : null;
    }

    public Set<Integer> getRegionSet() {
        return regionMap.keySet();
    }

    public RegionInfo getRegionInfo(int regionId) {
        return regionMap.get(regionId);
    }

}
