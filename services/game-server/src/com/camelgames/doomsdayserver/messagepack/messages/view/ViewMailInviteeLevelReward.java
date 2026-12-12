package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailInviteeLevelReward extends MessageBase {
    @MessageField(name = "iv_n")
    public String inviterName;
    @MessageField(name = "lv")
    public int level;
    @MessageField(name = "nlv")
    public int nextLevel;

    @MessageField(name = "i_sr_id")
    public int inviterServerId;

    
    @MessageField(name = "is_pay")
    public boolean isPay;
}
