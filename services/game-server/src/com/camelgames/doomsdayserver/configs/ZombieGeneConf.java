package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

/**
 * @Title: ZombieGeneConf
 * @ClassName: com.camelgames.doomsdayserver.configs.ZombieGeneConf.java
 * @Description: 生化基因原型配置表
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-04-14
 */
public class ZombieGeneConf extends MessageBase {

    int gid;
    int group;
    String icon;
    List<Integer> effects = Lists.newArrayList();
    List<Integer> skills = Lists.newArrayList();
    String nameStr = "";
    int power;


    public void init(Row row) {
        this.gid = row.getCellByName("id").getInt();
        this.group = row.getCellByName("group").getInt();
        this.icon = row.getCellByName("icon").getString();
        this.effects = GameUtility.convertStringToList(row.getCellByName("effect").getString(), Integer.class);
        this.skills = GameUtility.convertStringToList(row.getCellByName("skill").getString(), Integer.class);
        this.nameStr = row.getCellByName("name").getString();
        this.power = row.getCellByName("fightPower").getInt();
    }

    @MessageField(name = "gid", comments = "当前基因对应的配置Id")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "g", comments = "当前基因的分组")
    public int getGroup() {
        return group;
    }

    @MessageField(name = "ic", comments = "对应的图标名称")
    public String getIcon() {
        return icon;
    }

    @MessageField(name = "es", comments = "当前的格子对应效果数据")
    public List<Integer> getEffects() {
        return effects;
    }

    @MessageField(name = "s", comments = "对应解锁的技能配置,为skill,level,skill2,level2")
    public List<Integer> getSkills() {
        return skills;
    }

    @MessageField(name = "s_s", comments = "名称标识,用来做国际化的名字的标识")
    public String getNameStr() {
        return nameStr;
    }

    public int getPower() {
        return power;
    }
}
