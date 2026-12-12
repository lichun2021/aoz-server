package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class NewFunctionConf extends MessageBase {

    private int gid;
    private String preBuilding;
    private String skipBuilding;
    private String guideGid;

    public void init(Row row) {
        this.gid = row.getCellByName("Gid").getInt();
        this.preBuilding = row.getCellByName("preBuilding").getString();
        this.skipBuilding = row.getCellByName("skipBuilding").getString();
        this.guideGid = row.getCellByName("guideGid").getString();
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "p_b")
    public String getPreBuilding() {
        return preBuilding;
    }

    @MessageField(name = "sk_b")
    public String getSkipBuilding() {
        return skipBuilding;
    }

    @MessageField(name = "gu_gid")
    public String getGuideGid() {
        return guideGid;
    }
}
