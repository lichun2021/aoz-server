package com.camelgames.doomsdayserver.messagepack.messages.view.fifthAnniversary;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewGiveFlowerTicker extends MessageBase {

    @MessageField(name = "se", comments = "赠送人")
    public ViewUserSimple sender;

    @MessageField(name = "e_id", comments = "赠送物品的id")
    public Integer effectId;

    @MessageField(name = "c", comments = "赠送数量")
    public Integer count;

    @MessageField(name = "r", comments = "接收人")
    public ViewUserSimple receiver;
}
