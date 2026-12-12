package com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle;

import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ReportAllianceInfo extends MessageBase {
    @MessageField(name = "selfAlli")
    public ViewAlliance selfAlli;

    @MessageField(name = "enemyAlli")
    public ViewAlliance enemyAlli;

}
