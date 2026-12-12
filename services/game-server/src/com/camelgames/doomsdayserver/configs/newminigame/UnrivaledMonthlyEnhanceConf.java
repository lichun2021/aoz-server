package com.camelgames.doomsdayserver.configs.newminigame;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class UnrivaledMonthlyEnhanceConf extends MessageBase {

    private int id;
    private List<Integer> openLevel;
    private List<Integer> levelValue1;
    private List<Integer> levelValue2;
    private List<Integer> levelValue3;
    private String text;
    private String text1;
    private String resource;

    public void init(Row row) {
        this.id = row.getInt("id");
        this.openLevel = GameUtility.convertStringToList(row.getString("openLevel"), Integer.class);
        this.levelValue1 = GameUtility.convertStringToList(row.getString("lv1Value"), Integer.class);
        this.levelValue2 = GameUtility.convertStringToList(row.getString("lv2Value"), Integer.class);
        this.levelValue3 = GameUtility.convertStringToList(row.getString("lv3Value"), Integer.class);
        this.text = row.getString("text");
        this.text1 = row.getString("text1");
        this.resource = row.getString("resource");
    }

    @MessageField(name = "id")
    public int getId() {
        return id;
    }

    @MessageField(name = "o_l")
    public List<Integer> getOpenLevel() {
        return openLevel;
    }

    @MessageField(name = "l_v1")
    public List<Integer> getLevelValue1() {
        return levelValue1;
    }

    @MessageField(name = "l_v2")
    public List<Integer> getLevelValue2() {
        return levelValue2;
    }

    @MessageField(name = "l_v3")
    public List<Integer> getLevelValue3() {
        return levelValue3;
    }

    @MessageField(name = "text")
    public String getText() {
        return text;
    }

    @MessageField(name = "text1")
    public String getText1() {
        return text1;
    }

    @MessageField(name = "re")
    public String getResource() {
        return resource;
    }
}
