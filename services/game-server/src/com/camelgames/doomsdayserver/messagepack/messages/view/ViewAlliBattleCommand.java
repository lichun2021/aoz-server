package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAlliBattleCommand extends MessageBase {

    @MessageField(name = "tid")
    public String textId;

    @MessageField(name = "iid")
    public String index;

}
