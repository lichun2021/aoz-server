package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewBatchAddMarchingTroop extends MessageBase {
    @MessageField(name = "troop")
    public BattleTroopData marchingTroop;
    @MessageField(name = "bid")
    public long battleId;
    public long troopId;

    public long watchUserId;
}
