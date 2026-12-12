package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.google.common.collect.Lists;

public class AllianceRaidConfManager {
    public static AllianceRaidConfManager instance = new AllianceRaidConfManager();

    private List<Integer> allDifficulty = null;

    public List<Integer> getGroupConfs(int groupId) {
        int formationFilePre = getNpcFormationPre(groupId);
        List<Integer> retList = new ArrayList<Integer>();
        for (int i = 1; i < 100; i++) {
            AllianceWarMapConf mapConf = BattleFieldNodeConfManager.instance.getMapConfByIndex(formationFilePre + i);
            if (mapConf == null) {
                break;
            }
            retList.add(mapConf.rootId);
        }
        return retList;
    }

    private int getNpcFormationPre(int groupId) {
        return 4096 * groupId;
    }

    public AllianceWarMapConf getMapConf(int groupId, int mapIndex) {
        int formationFilePre = getNpcFormationPre(groupId);
        for (int i = 1; i < 100; i++) {
            AllianceWarMapConf mapConf = BattleFieldNodeConfManager.instance.getMapConfByIndex(formationFilePre + i);
            if (mapConf == null) {
                break;
            }
            if (mapConf.rootId == mapIndex) {
                return mapConf;
            }
        }
        return null;
    }

    public AllianceRaidTroopConf getNpcTroopConf(int confId) {
        return ConfigManager.getInstance().getAllianceRaidTroopConfMap().get(confId);
    }

    public int getMapIndex(int groupId, int mapOffset) {
        List<Integer> groupMapList = AllianceRaidConfManager.instance.getGroupConfs(groupId);
        Collections.sort(groupMapList);
        return groupMapList.get(mapOffset);

    }

    public List<Integer> getAllNpcDifficulty() {
        if (allDifficulty == null) {
            Set<Integer> set = new HashSet<Integer>();
            Map<Integer, AllianceRaidTroopConf> allTroops = ConfigManager.getInstance().getAllianceRaidTroopConfMap();
            for (AllianceRaidTroopConf conf : allTroops.values()) {
                set.add(conf.difficulty);
            }
            allDifficulty = Lists.newArrayList(set);
        }
        return Collections.unmodifiableList(allDifficulty);
    }

}
