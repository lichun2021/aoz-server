package com.camelgames.doomsdayserver.messagepack.messages.view.fifthAnniversary;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewGiveFlowerItem extends MessageBase {

    @MessageField(name = "g")
    public Integer gid;
    @MessageField(name = "i_n")
    public String iconName;
    @MessageField(name = "co")
    public Integer cost;
    @MessageField(name = "co_i")
    public Integer costItemGid;
    @MessageField(name = "ch")
    public Integer charm;
    @MessageField(name = "no")
    public Integer notice;

}
