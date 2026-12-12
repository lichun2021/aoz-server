package com.camelgames.doomsdayserver.configs;

import java.util.Collections;
import java.util.List;

import com.alipay.api.internal.util.StringUtils;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.google.common.collect.Lists;

public class TowerDefenceEndlessWaveConf extends MessageBase {
    int wave;
    int time;
    int group;
    float bloodAdd;
    List<List<Integer>> monsterList;

    public TowerDefenceEndlessWaveConf() {

    }

    public TowerDefenceEndlessWaveConf(Row row) {
        this.wave = row.getInt("wave");
        this.time = row.getInt("time");
        this.group = row.getInt("group");
        this.bloodAdd = row.getFloat("bloodAdd");
        monsterList = Lists.newArrayList();
        for (int index = 1;; index++) {
            String monsterInfo = row.getString("monsters" + index, null);
            if (StringUtils.isEmpty(monsterInfo)) {
                break;
            }
            monsterList.add(Collections.unmodifiableList(GameUtility.splitAsIntegerList(monsterInfo, ",")));
        }
        monsterList = Collections.unmodifiableList(monsterList);
    }

    public int getWave() {
        return wave;
    }

    public int getTime() {
        return time;
    }

    public float getBloodAdd() {
        return bloodAdd;
    }

    public List<Integer> getMonsterInfo(int index) {
        return monsterList.get(index);
    }

    public int getMonsterGroupCount() {
        return monsterList.size();
    }

    public int getGroup() {
        return group;
    }

}
