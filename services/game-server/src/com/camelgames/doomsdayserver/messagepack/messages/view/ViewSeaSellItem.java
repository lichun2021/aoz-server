package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewSeaSellItem extends MessageBase {

    @MessageField(name = "id")
    public Integer id;

    @MessageField(name = "gid")
    public Integer gid;

    @MessageField(name = "lvl")
    public Integer level;

    @MessageField(name = "count")
    public Integer count;

    @MessageField(name = "price")
    public Integer price;

    @MessageField(name = "v")
    public Integer volatility; // 价格波动

    @MessageField(name = "buy")
    public Integer buy; // 1表示已经购买，0表示未购买

}
