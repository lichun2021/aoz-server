package com.camelgames.doomsdayserver.configs.teamracing;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;

/**
 * @ClassName TeamRacingColorConf
 * @BelongPackage com.camelgames.doomsdayserver.configs.teamracing
 * @Description: 竞赛物品品质
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2021/6/17
 * @Version V1.1.0
 */
public class TeamRacingColorConf {

    int confId;
    int gid;
    int color;
    float oil;
    float speed;
    float growOil;
    List<Integer> skillIds;
    float growSpeed;
    Reward retItem;

    public void init(Row row) {
        confId = row.getCellByName("confId").getInt();
        gid = row.getCellByName("gid").getInt();
        color = ConfUtil.getDataLevel(row.getCellByName("color").getInt());
        oil = row.getCellByName("oil").getFloat(1.5f);
        speed = row.getCellByName("speed").getFloat(1.5f);
        growOil = row.getCellByName("growOil").getFloat(1.5f);
        growSpeed = row.getCellByName("growSpeed").getFloat(1.5f);
        skillIds = GameUtility.convertStringToList(row.getString("skillId"), Integer.class);
        List<Integer> retList = GameUtility.convertStringToList(row.getCellByName("retItem").getString().replaceAll(";", ","), Integer.class);
        if (retList.size() == 3) {
            retItem = new Reward(retList.get(0), ConfUtil.getDataLevel(retList.get(1)), retList.get(2));
        }
    }

    public int getGid() {
        return gid;
    }

    public int getColor() {
        return color;
    }

    public int getConfId() {
        return confId;
    }

    public float getOil() {
        return oil;
    }

    public float getSpeed() {
        return speed;
    }

    public float getGrowOil() {
        return growOil;
    }

    public float getGrowSpeed() {
        return growSpeed;
    }

    public Reward getRetItem() {
        return retItem;
    }

    public List<Integer> getSkillIds() {
        return skillIds;
    }
}
