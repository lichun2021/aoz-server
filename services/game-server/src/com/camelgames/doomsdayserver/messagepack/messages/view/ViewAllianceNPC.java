package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAllianceNPC extends MessageBase {
    @MessageField(name = "b_gid")
    public int gid;
    @MessageField(name = "lv")
    public int level;
    @MessageField(name = "b_life")
    public long hp;
    
    @MessageField(name = "b_fromX")
    public int fromX;
    
    @MessageField(name = "b_fromY")
    public int fromY;

    @MessageField(name = "b_all_life")
    public long totalHp;
    

}
