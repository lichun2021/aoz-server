package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewBuffBuildingInfo extends MessageBase {
    @MessageField(name = "allis")
    public List<ViewAlliance> alliances = new ArrayList<ViewAlliance>();
}
