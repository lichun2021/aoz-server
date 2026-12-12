package com.camelgames.doomsdayserver.configs.teamracing;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;

/**
 * @ClassName TeamRacingSkillConf
 * @BelongPackage com.camelgames.doomsdayserver.configs.teamracing
 * @Description: 卡车技能配置
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2021/7/7
 * @Version V1.1.0
 */
public class TeamRacingCarSkillConf {

    private int gid;
    private int level;
    private List<Integer> value1;
    private List<Integer> value2;
    private List<Integer> value3;
    private List<Integer> value4;

    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
        value1 = GameUtility.convertStringToList(row.getCellByName("value1").getString(), Integer.class);
        value2 = GameUtility.convertStringToList(row.getCellByName("value2").getString(), Integer.class);
        value3 = GameUtility.convertStringToList(row.getCellByName("value3").getString(), Integer.class);
        value4 = GameUtility.convertStringToList(row.getCellByName("value4").getString(), Integer.class);
    }

    public int getGid() {
        return gid;
    }

    public int getLevel() {
        return level;
    }

    public List<Integer> getValue1() {
        return value1;
    }

    public List<Integer> getValue2() {
        return value2;
    }

    public List<Integer> getValue3() {
        return value3;
    }

    public List<Integer> getValue4() {
        return value4;
    }
}
