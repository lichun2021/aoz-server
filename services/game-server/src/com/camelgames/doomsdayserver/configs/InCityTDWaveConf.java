package com.camelgames.doomsdayserver.configs;

import java.util.Collections;
import java.util.List;

import com.alipay.api.internal.util.StringUtils;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.google.common.collect.Lists;

public class InCityTDWaveConf extends MessageBase {
    int time;
    List<Integer> monsterNum;
    List<List<Integer>> monsterList;

    public InCityTDWaveConf() {

    }

    public InCityTDWaveConf(Row row) {
        this.time = row.getInt("time");
        
        monsterNum = Lists.newArrayList();
        for (int index = 1;; index++) {
            String num = row.getString("monstersNum" + index, null);
            if (StringUtils.isEmpty(num)) {
                break;
            }
            monsterNum.add(Integer.parseInt(num));
        }
        monsterNum = Collections.unmodifiableList(monsterNum);
        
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

    public int getTime() {
        return time;
    }

    public List<Integer> getMonsterInfo(int index) {
        return monsterList.get(index);
    }

}
