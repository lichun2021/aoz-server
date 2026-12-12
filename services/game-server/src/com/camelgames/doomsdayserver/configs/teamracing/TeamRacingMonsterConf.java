package com.camelgames.doomsdayserver.configs.teamracing;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;

/**
 * @Title: TeamRacingMonsterConf
 * @ClassName: com.camelgames.doomsdayserver.configs.teamracing.TeamRacingMonsterConf.java
 * @Description:
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-07-05
 */
public class TeamRacingMonsterConf {
    int gid;
    int type;
    float moveSpeed;
    int score;
    List<Integer> speedBuff;
    String resName;
    List<Reward> reward;


    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        type = ConfUtil.getDataLevel(row.getCellByName("type").getInt());
        moveSpeed = row.getCellByName("moveSpeed").getFloat();
        score = row.getCellByName("jump").getInt();
        speedBuff = GameUtility.convertStringToList(row.getCellByName("speedBuff").getString(), Integer.class);
        resName = row.getCellByName("resName").getString();
        reward = ConfUtil.parseRewardStr(row.getCellByName("reward").getString());

    }

    public int getGid() {
        return gid;
    }

    public int getType() {
        return type;
    }

    public float getMoveSpeed() {
        return moveSpeed;
    }

    public int getScore() {
        return score;
    }

    public List<Integer> getSpeedBuff() {
        return speedBuff;
    }

    public String getResName() {
        return resName;
    }

    public List<Reward> getReward() {
        return reward;
    }
}
