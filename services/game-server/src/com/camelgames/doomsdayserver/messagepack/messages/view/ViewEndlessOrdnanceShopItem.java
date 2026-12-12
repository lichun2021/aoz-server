package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewEndlessOrdnanceShopItem extends MessageBase {

    @MessageField(name = "index")
    public Integer index;
    
    @MessageField(name = "id")
    public Integer id;

    @MessageField(name = "gid")
    public Integer gid;

    @MessageField(name = "lvl")
    public Integer level;

    @MessageField(name = "l_c")
    public Integer leftCount;

    @MessageField(name = "p")
    public Integer price;

    @MessageField(name = "d")
    public Integer discount;
}
