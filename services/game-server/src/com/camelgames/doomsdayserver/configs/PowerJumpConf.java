package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class PowerJumpConf extends MessageBase {
    int buildingGid;
    List<Integer> remindRate;
    int jumpId;
    String titleText;
    String text;

    public void init(Row row) {
        buildingGid = row.getCellByName("buildingID").getInt();
        remindRate = GameUtility.convertStringToList(row.getString("remindRate"), Integer.TYPE);
        jumpId = row.getCellByName("jumpID").getInt();
        titleText = row.getCellByName("titleText").getString("");
        text = row.getCellByName("Text").getString("");
    }
    
    @MessageField(name = "b")
    public int getPowerLevel() {
        return buildingGid;
    }

    @MessageField(name = "re")
    public List<Integer> getRemindRate() {
        return remindRate;
    }

    @MessageField(name = "j")
    public int getPowerScore() {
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