package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewSurvivalWarReplayScore extends MessageBase {
    @MessageField(name = "o")
    public int offset;
    @MessageField(name = "s")
    public List<ViewAlliance> alliances;
}
