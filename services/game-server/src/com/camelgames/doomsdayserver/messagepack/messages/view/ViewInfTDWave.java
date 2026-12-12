package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewInfTDWave extends MessageBase {
    @MessageField(name = "t")
    public int time;

    @MessageField(name = "g")
    public int group;

    @MessageField(name = "m")
    public List<Integer> monsters;

    @MessageField(name = "b")
    public float bloodAdd;
}
