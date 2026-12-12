package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class PowerEquipConf extends MessageBase {
    int type;
    int value;
    int maxScore;
    float rate;
    List<Float> remind;
    int jumpId;
    String titleText;
    String text;
    public void init(Row row) {
        type = row.getCellByName("type").getInt(0);
        value = row.getCellByName("value").getInt(0);
        maxScore = row.getCellByName("maxScore").getInt(0);
        rate = row.getCellByName("rate").getFloat(0.0f);
        remind = GameUtility.convertStringToList(row.getCellByName("remindRate").getString(""), Float.class);
        jumpId = row.getCellByName("jumpID").getInt(0);
        titleText = row.getCellByName("titleText").getString("");
        text = row.getCellByName("Text").getString("");
    }
    
    @MessageField(name = "ty")
    public int getLevel() {
        return type;
    }
    
    @MessageField(name = "v")
    public int getValue() {
        return value;
    }
    
    @MessageField(name = "ms")
    public int getMaxScore() {
        return maxScore;
    }
    
    @MessageField(name = "r")
    public float getRate() {
        return rate;
    }
    
    @MessageField(name = "re")
    public List<Float> getRemindRate() {
        return remind;
    }
    
    @MessageField(name = "j")
    public int getJumpId() {
        return jumpId;
    }
    
    @MessageField(name = "tt")
    public String getTitleText() {
        return titleText;
    }
    
    @MessageField(name = "t")
    public String getRext() {
        return text;
    }
}
