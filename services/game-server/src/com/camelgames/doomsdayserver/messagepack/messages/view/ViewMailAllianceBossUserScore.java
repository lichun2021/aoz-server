package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailAllianceBossUserScore extends MessageBase {

    @MessageField(name = "as")
    public Integer allianceScore;
    @MessageField(name = "w")
    public int wave;
    
    @MessageField(name = "s")
    public int score;
    
    @MessageField(name = "c_t")
    public int closeType;

}
