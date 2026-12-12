package com.camelgames.doomsdayserver.configs.teamracing;

import com.camelgames.doomsdayserver.configs.Row;

/**
 * @ClassName TeamRacingMapConf
 * @BelongPackage com.camelgames.doomsdayserver.configs.teamracing
 * @Description: 赛车地图上面的物品配置
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2021/9/7
 * @Version V1.1.0
 */
public class TeamRacingMapConf {

    private int lvl;
    private int scoreNum;
    private int zombieNum;

    public void init(Row row) {
        lvl = row.getCellByName("Level").getInt();
        scoreNum = row.getCellByName("ScoreCount").getInt();
        zombieNum = row.getCellByName("ZombieCount").getInt();
    }

    public int getLvl() {
        return lvl;
    }

    public void setLvl(int lvl) {
        this.lvl = lvl;
    }

    public int getScoreNum() {
        return scoreNum;
    }

    public void setScoreNum(int scoreNum) {
        this.scoreNum = scoreNum;
    }

    public int getZombieNum() {
        return zombieNum;
    }

    public void setZombieNum(int zombieNum) {
        this.zombieNum = zombieNum;
    }
}
