package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewViceCityWarWinner extends MessageBase {
    @MessageField(name = "alliance")
    public ViewAlliance alliance;
    @MessageField(name = "w_time")
    public long winTime;
    @MessageField(name = "c_n")
    public String chiefName;
}