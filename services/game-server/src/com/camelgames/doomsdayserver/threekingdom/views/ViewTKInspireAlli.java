package com.camelgames.doomsdayserver.threekingdom.views;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewTKInspireAlli extends MessageBase {
    @MessageField(name = "eff")
    public List<ViewTKInspireEffect> effects;
    
    @MessageField(name = "alli")
    public ViewAlliance alliance;
    
    @MessageField(name = "idx")
    public int index;
}
