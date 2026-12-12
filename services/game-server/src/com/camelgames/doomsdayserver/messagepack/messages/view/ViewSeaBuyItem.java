package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewSeaBuyItem extends MessageBase {

    @MessageField(name = "id")
    public Integer id;

    @MessageField(name = "gid")
    public Integer gid;

    @MessageField(name = "lvl")
    public Integer level;

    @MessageField(name = "count")
    public Integer count;

    @MessageField(name = "pg")
    public Integer priceGid;

    @MessageField(name = "cp")
    public Integer curPrice;

    @MessageField(name = "op")
    public Integer oldPrice;

    @MessageField(name = "buy")
    public Integer buy; // 1表示已经购买，0表示未购买

}
