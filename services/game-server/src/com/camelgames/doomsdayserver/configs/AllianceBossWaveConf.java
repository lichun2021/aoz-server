package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;

public class AllianceBossWaveConf extends MessageBase {
    int wave;
    int level;
    int count;
    int point;
    List<Integer> monsters = new ArrayList<Integer>();

    public void init(Row row) {
        wave = ConfUtil.getDataLevel(row.getInt("wave"));
        level = ConfUtil.getDataLevel(row.getInt("level"));
        count = row.getInt("count");
        monsters = Collections.unmodifiableList(GameUtility.convertStringArrayToIntegerList(row.getString("monster").split(";")));
        point = row.getInt("point");
    }

    public int getWave() {
        return wave;
    }

    public int getLevel() {
        return level;
    }

    public int getCount() {
        return count;
    }

    public List<Integer> getMonsters() {
        return monsters;
    }

    public int getPoint() {
        return point;
    }
    
    

}
