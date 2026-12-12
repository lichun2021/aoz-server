package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

/**
 * @Title: InCityWarActivityCupLevelConf
 * @ClassName: com.camelgames.doomsdayserver.configs.InCityWarActivityCupLevelConf.java
 * @Description: 城内站核心芯片配置表
 *
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date:  20-09-21
 */
public class InCityWarActivityCoreChipConf extends MessageBase {
    int level;
    int exp;
    int attackRastio;


    public InCityWarActivityCoreChipConf() {

    }

    public InCityWarActivityCoreChipConf(Row row) {
        level = row.getInt("level");
        exp = row.getInt("exp");
        attackRastio = row.getInt("attackRatio");
    }

    @MessageField(name="l",comments = "等级")
    public int getLevel() {
        return level;
    }

    @MessageField(name="e",comments = "经验")
    public int getExp() {
        return exp;
    }

    @MessageField(name="ar", comments = "攻击强化千分比")
    public int getAttackRastio() {
        return attackRastio;
    }
}
