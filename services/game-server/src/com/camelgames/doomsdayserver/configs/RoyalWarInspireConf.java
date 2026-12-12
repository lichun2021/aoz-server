package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

import java.util.List;

public class RoyalWarInspireConf extends MessageBase {
    private int id;

    private List<Integer> effect = Lists.newArrayList();
    private int lvValue;
    private List<Integer> heavy;
    private int grade;
    private String text;
    private String text1;
    private String resource;

    public void init(Row row) {
        id = row.getCellByName("id").getInt();
        effect = GameUtility.splitAsIntegerList(row.getCellByName("effect").getString(), ",");
        lvValue = row.getCellByName("lvValue").getInt();
        text = row.getCellByName("text").getString();
        text1 = row.getCellByName("text1").getString();
        resource = row.getCellByName("resource").getString();
        grade = row.getCellByName("grade").getInt();
        heavy = Lists.newArrayList();
        for (int i = 1; i <= 3; i++) {
            heavy.add(row.getInt("heavy" + i));
        }
    }

    @MessageField(name = "id")
    public int getId() {
        return id;
    }

    @MessageField(name = "e")
    public List<Integer> getEffect() {
        return effect;
    }

    @MessageField(name = "lv")
    public int getLvValue() {
        return lvValue;
    }

    public List<Integer> getHeavy() {
        return heavy;
    }

    public int getGrade() {
        return grade;
    }

    @MessageField(name = "t")
    public String getText() {
        return text;
    }

    @MessageField(name = "t1")
    public String getText1() {
        return text1;
    }

    public void setText1(String text1) {
        this.text1 = text1;
    }

    @MessageField(name = "r")
    public String getResource() {
        return resource;
    }
}
