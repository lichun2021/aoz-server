package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewSeaSellItem2 extends MessageBase {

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
    
    @MessageField(name = "pos")
    public Integer pos; 

}
