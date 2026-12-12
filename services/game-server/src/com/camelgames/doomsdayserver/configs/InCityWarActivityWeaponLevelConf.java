package com.camelgames.doomsdayserver.configs;

import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class InCityWarActivityWeaponLevelConf extends MessageBase {
    int level;
    int exp;
    float attackRatio;
    List<Integer> attackShow;
    int hp;
    int scoreRate;

    public InCityWarActivityWeaponLevelConf() {

    }

    public InCityWarActivityWeaponLevelConf(Row row) {
        this.level = ConfUtil.getDataLevel(row.getInt("level"));
        this.exp = row.getInt("exp");
        this.attackRatio = row.getInt("attackRatio");
        this.attackShow = Collections.unmodifiableList(GameUtility.splitAsIntegerList(row.getString("attackShow"), ","));
        this.hp = row.getInt("hp");
        this.scoreRate = row.getInt("scoreRate");
    }

    @MessageField(name = "lv", comments = "等级，从0开始")
    public int getLevel() {
        return level;
    }

    @MessageField(name = "exp", comments = "经验")
    public int getExp() {
        return exp;
    }

    @MessageField(name = "a_r", comments = "攻击强化比例")
    public float getAttackRatio() {
        return attackRatio;
    }

    @MessageField(name = "a_s", comments = "展示攻击力")
    public List<Integer> getAttackShow() {
        return attackShow;
    }

    @MessageField(name = "hp", comments = "血量")
    public int getHp() {
        return hp;
    }

    @MessageField(name = "s_r", comments = "分数修正")
    public int getScoreRate() {
        return scoreRate;
    }
}
