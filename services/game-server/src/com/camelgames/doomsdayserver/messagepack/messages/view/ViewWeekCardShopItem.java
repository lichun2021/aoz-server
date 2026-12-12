package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.doomsdayserver.bean.Reward;

public class ViewWeekCardShopItem extends MessageBase {

    @MessageField(name = "id")
    public Integer itemId;

    @MessageField(name = "l")
    public Integer level;

    @MessageField(name = "i")
    public Reward item;

    @MessageField(name = "op")
    public Integer oldPrice;

    @MessageField(name = "np")
    public Integer newPrice;

    @MessageField(name = "cc")
    public Integer curCount;

    @MessageField(name = "mc")
    public Integer maxCount;

}
