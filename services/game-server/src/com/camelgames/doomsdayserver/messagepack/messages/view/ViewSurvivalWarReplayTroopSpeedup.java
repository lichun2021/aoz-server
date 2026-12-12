package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewSurvivalWarReplayTroopSpeedup extends MessageBase {
    @MessageField(name = "o")
    public int offset;
    @MessageField(name = "w")
    public boolean withdraw;
    @MessageField(name = "tl")
    public int timeleft;
    @MessageField(name = "tt")
    public int totalTime;
}
