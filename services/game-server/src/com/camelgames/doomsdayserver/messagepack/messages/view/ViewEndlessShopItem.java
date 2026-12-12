package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewEndlessShopItem extends MessageBase {

    @MessageField(name = "id")
    public Integer id;

    @MessageField(name = "gid")
    public Integer gid;

    @MessageField(name = "show")
    public Integer show;

    @MessageField(name = "lvl")
    public Integer level;

    @MessageField(name = "b_c")
    public Integer buyCount;

    @MessageField(name = "p")
    public Integer price;

    @MessageField(name = "m_c")
    public Integer maxCount;
}
