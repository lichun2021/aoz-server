package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailCrossMineFarm extends MessageBase {
    @MessageField(name = "farm_time")
    public int farmTime;

    @MessageField(name = "farm_res")
    public int farmRes;
}
