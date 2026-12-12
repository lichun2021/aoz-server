package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewSeaExchangeItem extends MessageBase {

    @MessageField(name = "id")
    public Integer id;
    @MessageField(name = "ei")
    public Reward exchangeItems;
    @MessageField(name = "eti")
    public Reward exchangeTargetItem;
    @MessageField(name = "ed")
    public boolean exchanged;
}
