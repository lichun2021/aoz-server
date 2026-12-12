package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailAllianceBossRank extends MessageBase{

    @MessageField(name = "r")
    public Integer rank;
    @MessageField(name = "w")
    public int wave;
    
    @MessageField(name = "s")
    public int score;
    
    @MessageField(name = "pa")
    public boolean passAll;
}
