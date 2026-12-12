package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMapAllianceBuilding extends MessageBase {
    @MessageField(name = "aid")
    public long allianceId;
    @MessageField(name = "an")
    public String allianceName;
}
