package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewShopItem extends MessageBase {
    @MessageField(name = "gid")
    public Integer gid;
    @MessageField(name = "l")
    public Integer level;
    @MessageField(name = "c")
    public Integer count;
    @MessageField(name = "p")
    public Integer price;
    @MessageField(name = "t")
    public Integer target;
}
