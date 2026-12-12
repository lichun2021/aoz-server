package com.camelgames.doomsdayserver.configs.teamracing;

import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;

/**
 * @Title: TeamRacingCarLvlScoreConf
 * @ClassName: com.camelgames.doomsdayserver.configs.teamracing.TeamRacingCarLvlScoreConf.java
 * @Description: 等级积分限制配置
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-09-20
 */
public class TeamRacingCarLvlScoreConf {

    int lvl;
    int maxScore;

    public void init(Row row) {
        lvl = ConfUtil.getDataLevel(row.getCellByName("lvl").getInt());
        maxScore = row.getCellByName("maxScore").getInt(0);
    }

    public int getLvl() {
        return lvl;
    }

    public int getMaxScore() {
        return maxScore;
    }
}
