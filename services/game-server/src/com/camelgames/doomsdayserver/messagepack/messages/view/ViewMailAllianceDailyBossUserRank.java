package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailAllianceDailyBossUserRank extends MessageBase {
    @MessageField(name = "r")
    public Integer rank;
    
    @MessageField(name = "w")
    public Boolean win;

    @MessageField(name = "d")
    public Integer damage;

    @MessageField(name = "gid")
    public Integer gid;

}
