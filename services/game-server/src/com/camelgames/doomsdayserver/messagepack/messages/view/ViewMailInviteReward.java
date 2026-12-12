package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewMailInviteReward extends MessageBase {
    @MessageField(name = "iv")
    public ViewUserSimple invitee;
    @MessageField(name = "ty")
    public Integer type;
    @MessageField(name = "v1")
    public Integer value1;
    @MessageField(name = "v2")
    public Integer value2;

}
