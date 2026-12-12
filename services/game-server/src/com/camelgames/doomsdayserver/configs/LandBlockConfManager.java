package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.camelgames.Assertion;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

public class LandBlockConfManager {
    public static LandBlockConfManager instance = new LandBlockConfManager();
    // key: pos value: block conf
    private Map<Integer, LandBlockConf> posConfMap;

    // key: pos value: pre build gid
    private Map<Integer, Integer> posBuildingMap;

    private List<LandBlockConf> blockConfList;

    private List<Integer> initOpenLands;

    /**
     * 没有战斗解锁街区的城市等级列表
     */
    private Set<Integer> noBattleCityLevels;

    public void init() {
        posConfMap = Maps.newTreeMap();
        posBuildingMap = Maps.newTreeMap();
        noBattleCityLevels = Sets.newTreeSet();
        LandBlockConf preConf = null;
        Map<Integer, BlockCheckPointConf> checkPointConfMap = ConfigManager.getInstance().getBlockCheckPointConfs();
        initOpenLands = Lists.newArrayList();
        for (LandBlockConf conf : ConfigManager.getInstance().getLandBlockConfs().values()) {
            for (Integer pos : conf.getPosList()) {
                Assertion.isFalse(posConfMap.containsKey(pos), "land block conf error! pos %d twice!!!", pos);
                posConfMap.put(pos, conf);
            }
            if (conf.isRuin()) {
                List<Integer> posList = conf.getPosList();
                List<Integer> buildingList = conf.getBuildingList();
                for (int i = 0; i < posList.size(); ++i) {
                    posBuildingMap.put(posList.get(i), buildingList.get(i));
                }
            }

            if (conf.getCheckPoint() > 0) {
                BlockCheckPointConf checkPointConf = checkPointConfMap.get(conf.getCheckPoint());

                Assertion.isTrue(checkPointConf != null, "can not find check point conf! land gid=%d, checkpoint=%d", conf.getGid(), conf.getCheckPoint());
                conf.setCheckPointConf(checkPointConf);
            } else {
                initOpenLands.add(conf.getGid());
                noBattleCityLevels.add(conf.getOpenLevel());
            }
            preConf = conf;
        }
        blockConfList = new ArrayList<LandBlockConf>(ConfigManager.getInstance().getLandBlockConfs().values());
        initOpenLands = Collections.unmodifiableList(initOpenLands);
    }

    public LandBlockConf getBlockConfByPos(int pos) {
        return posConfMap.get(pos);
    }

    public int getRuinBuilding(int pos) {
        Integer gid = posBuildingMap.get(pos);
        return gid != null ? gid.intValue() : 0;
    }

    public LandBlockConf getBlockConfById(int id) {
        for (LandBlockConf conf : blockConfList) {
            if (conf.gid == id) {
                return conf;
            }
        }
        return null;
    }

    public boolean canOpenBlock(int blockGid, int cityLevel) {
        LandBlockConf conf = getBlockConfById(blockGid);
        return conf != null && cityLevel >= conf.getOpenLevel();
    }

    public List<Integer> getOpenBlockList(int cityLevel) {
        List<Integer> r = new ArrayList<Integer>();
        for (LandBlockConf conf : blockConfList) {
            if (cityLevel >= conf.getOpenLevel()) {
                r.add(conf.getGid());
            }
        }
        return r;
    }

    public List<Integer> getInitOpenLands() {
        return initOpenLands;
    }

    public boolean isNoBattleCityLevel(int level) {
        return this.noBattleCityLevels.contains(level);
    }

}
