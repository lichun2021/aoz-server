package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class GameHelpConf extends MessageBase {
    int gid;
    int cityLevel;
    String title;
    String desc;
    String illustration;

    public void init(Row row) {
        gid = row.getCellByName("Gid").getInt();
        cityLevel = ConfUtil.getDataLevel(row.getCellByName("cityLevel").getInt());
        title = row.getCellByName("title").getString();
        desc = row.getCellByName("des").getString();
        illustration = row.getCellByName("illustration").getString();
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "lv")
    public int getCityLevel() {
        return cityLevel;
    }

    @MessageField(name = "title")
    public String getTitle() {
        return title;
    }

    @MessageField(name = "desc")
    public String getDesc() {
        return desc;
    }
    
    @MessageField(name = "illu")
    public String getIllustration(){
        return illustration;
    }
}
