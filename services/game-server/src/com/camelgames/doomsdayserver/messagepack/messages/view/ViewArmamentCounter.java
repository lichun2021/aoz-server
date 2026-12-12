package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewArmamentCounter extends MessageBase{
    @MessageField(name = "m_b_c")
    public int monthBoxCount; 
    @MessageField(name = "c_r_c")
    public int canRewardCount;
}
