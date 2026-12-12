package com.camelgames.doomsdayserver.configs.teamracing;

import com.camelgames.doomsdayserver.configs.Row;

/**
 * @ClassName TeamRacingJumpConf
 * @BelongPackage com.camelgames.doomsdayserver.configs.teamracing
 * @Description: 竞赛跳转配置
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2021/6/17
 * @Version V1.1.0
 */
public class TeamRacingJumpConf {

    int day;
    String id;
    String itemType;
    String jump;
    boolean iftrue;

    public void init(Row row) {
        day = row.getCellByName("day").getInt(0);
        id = row.getCellByName("ID").getString("");
        itemType = row.getCellByName("itemType").getString("");
        jump = row.getCellByName("jump").getString("");
        iftrue = row.getCellByName("iftrue").getInt(0) == 1;
    }

    public int getDay() {
        return day;
    }

    public String getId() {
        return id;
    }

    public String getItemType() {
        return itemType;
    }

    public String getJump() {
        return jump;
    }

    public boolean isIftrue() {
        return iftrue;
    }

}
