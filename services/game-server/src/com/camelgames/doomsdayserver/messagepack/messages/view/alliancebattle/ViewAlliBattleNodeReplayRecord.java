package com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAlliBattleNodeReplayRecord extends MessageBase {
    @MessageField(name = "id")
    public Long id;

    @MessageField(name = "aid")
    public Long aid;

    @MessageField(name = "bid")
    public Long battleId;

    @MessageField(name = "troops")
    public List<ViewAlliBattleTroopRecord> troops;
    
}



