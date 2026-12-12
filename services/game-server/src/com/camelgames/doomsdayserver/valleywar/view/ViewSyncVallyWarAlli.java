package com.camelgames.doomsdayserver.valleywar.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewSyncVallyWarAlli extends MessageBase {

    @MessageField(name = "v1")
    public long id;
    @MessageField(name = "v2")
    public long warId;
    @MessageField(name = "v3")
    public long allianceId;
    @MessageField(name = "v4")
    public int serverId;
    @MessageField(name = "v6")
    public int fightMail;
    @MessageField(name = "v7")
    public int rankMail;
    @MessageField(name = "v9")
    public boolean attacker;
    
    @MessageField(name = "v10")
    public long killScore;
}
