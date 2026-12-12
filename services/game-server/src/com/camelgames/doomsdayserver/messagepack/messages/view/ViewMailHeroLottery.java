package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailHeroLottery extends MessageBase {
    @MessageField(name = "coin")
    public Integer coin;
}
