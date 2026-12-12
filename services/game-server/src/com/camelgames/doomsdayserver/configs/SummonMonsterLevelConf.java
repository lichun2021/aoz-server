package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.utils.Triple;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class SummonMonsterLevelConf extends MessageBase {

    int severDay;
    List<Triple<Integer, Integer, Integer>> monster = Lists.newArrayList();
    int summonMonsterExpireTime;
    int summonMonsterCityLevel;
    int summonMonsterCountLimit;
    int summonMonsterJoinAlliTime;

    public void init(Row row) {
        severDay = row.getCellByName("severDay").getInt();
        monster = GameUtility.parseTriple(row.getCellByName("monster").getString());
        for(Triple<Integer, Integer, Integer> triple: monster) {
        	triple.setY(ConfUtil.getDataLevel(triple.getY()));
        }
        summonMonsterExpireTime = row.getCellByName("summonMonsterExpireTime").getInt();
        summonMonsterCityLevel = ConfUtil.getDataLevel(row.getCellByName("summonMonsterCityLevel").getInt());
        summonMonsterCountLimit = row.getCellByName("summonMonsterCountLimit").getInt();
        summonMonsterJoinAlliTime = row.getCellByName("summonMonsterJoinAlliTime").getInt();
    }

    @MessageField(name = "s_d")
    public int getSeverDay() {
        return severDay;
    }

    public List<Triple<Integer, Integer, Integer>> getMonster() {
        return monster;
    }

    @MessageField(name = "smet")
    public int getSummonMonsterExpireTime() {
        return summonMonsterExpireTime;
    }

    @MessageField(name = "smct")
    public int getSummonMonsterCityLevel() {
        return summonMonsterCityLevel;
    }

    @MessageField(name = "smcl")
    public int getSummonMonsterCountLimit() {
        return summonMonsterCountLimit;
    }

    @MessageField(name = "smat")
    public int getSummonMonsterJoinAlliTime() {
        return summonMonsterJoinAlliTime;
    }

}
