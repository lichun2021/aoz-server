package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailArtifactBossAllianceStage extends MessageBase {
    @MessageField(name = "fc")
    public int fightCount;
}
