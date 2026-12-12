package com.camelgames.crossmineserver.configs;

import java.util.Map;
import java.util.TreeMap;

import com.camelgames.doomsdayserver.configs.Cell;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.CrossMineGlobalConf;
import com.camelgames.doomsdayserver.configs.Sheet;

public class MineOutputConfManager {
    public static final MineOutputConfManager instance = new MineOutputConfManager();

    private Map<Integer, MineOutputConf> confMap;

    public void loadConf(String fileName) throws Exception {
        confMap = new TreeMap<>();

        for (Cell cell : Sheet.readSheet(fileName).getRows().get(0).cells) {
            String name = cell.getName();
            if (name.matches("M[0-9]{3}")) {
                int regionId = Integer.parseInt(name.substring(1, 2));
                int level = ConfUtil.getDataLevel(Integer.parseInt(name.substring(2)));
                int output = cell.getInt();
                MineOutputConf conf = new MineOutputConf(output, regionId, level);
                confMap.put(generateKey(regionId, level), conf);
            }
        }
    }

    private int generateKey(int regionId, int level) {
        return regionId * 1000 + level;
    }

    public MineOutputConf getOutputConf(int regionId, int level) {
        return confMap.get(generateKey(regionId, level));
    }

    public int computeMiningCount(int regionId, int level, long startTime, long now) {
        MineOutputConf conf = getOutputConf(regionId, level);
        if (conf == null) {
            return 0;
        }
        int t = Math.max(0, (int) ((Math.min(now - startTime, CrossMineGlobalConf.instance.getMiningTimeInMills())) / 1000));

        return conf.computeOutputCount(t);
    }

}
