package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewArmy extends MessageBase {
    @MessageField(name = "slds")
    public List<Integer> soldiers;
    @MessageField(name = "wounded")
    public List<Integer> wounded;
    @MessageField(name = "undeads")
    public List<Integer> undeads;
}
