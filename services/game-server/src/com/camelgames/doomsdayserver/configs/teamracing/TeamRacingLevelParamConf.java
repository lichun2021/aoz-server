package com.camelgames.doomsdayserver.configs.teamracing;

import com.camelgames.doomsdayserver.configs.Row;

/**
 * @Title: TeamRacingLevelParamConf
 * @ClassName: com.camelgames.doomsdayserver.configs.teamracing.TeamRacingLevelParamConf.java
 * @Description: 关卡参数
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-08-17
 */
public class TeamRacingLevelParamConf {
    int type;
    String name;
    float value;

    public void init(Row row) {
        type = row.getCellByName("type").getInt();
        name = row.getCellByName("name").getString("");
        value = row.getCellByName("value").getFloat();
    }

    public int getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public float getValue() {
        return value;
    }
}
