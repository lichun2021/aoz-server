package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewSpaceWarHospital extends MessageBase {
    @MessageField(name = "d")
    public List<Integer> deadMap;
    @MessageField(name = "r")
    public Boolean rewarded;
    @MessageField(name = "lt")
    public int leftTime;
}
