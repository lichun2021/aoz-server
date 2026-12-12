package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewWebPaymentLottery extends MessageBase {

    @MessageField(name = "r")
    public Reward reward;

    @MessageField(name = "t")
    public Long timestamp;
}
