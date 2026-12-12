package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAllianceBossIncreaseRateMail extends MessageBase {
    @MessageField(name = "i_r", comments = "丧尸暴动加成，千分比的数值")
    public int increaseRate;
}
