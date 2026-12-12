package com.camelgames.doomsdayserver.configs.teamracing;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;

/**
 * @ClassName TeamRacingLvlConf
 * @BelongPackage com.camelgames.doomsdayserver.configs.teamracing
 * @Description: 竞赛物品等级配置
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2021/6/17
 * @Version V1.1.0
 */
public class TeamRacingCarLvlConf {

    int gid;
    int lvl;
    int costItem;
    float scale;
    List<Integer> skillLevels;

    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        lvl = ConfUtil.getDataLevel(row.getCellByName("lvl").getInt());
        costItem = row.getCellByName("exp").getInt(0);
        scale = row.getCellByName("scale").getFloat(1f);
        skillLevels = GameUtility.convertStringToList(row.getCellByName("skillLevel").getString(), Integer.class);
    }

    public int getGid() {
        return gid;
    }

    public int getLvl() {
        return lvl;
    }

    public int getCostItem() {
        return costItem;
    }

    public float getScale() {
        return scale;
    }

    public List<Integer> getSkillLevels() {
        return skillLevels;
    }
}
