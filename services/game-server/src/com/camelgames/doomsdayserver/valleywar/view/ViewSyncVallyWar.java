package com.camelgames.doomsdayserver.valleywar.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewSyncVallyWar extends MessageBase {

    @MessageField(name = "v1")
    public long id;
    @MessageField(name = "v2")
    public long weekStart;
    @MessageField(name = "v3")
    public long startTime;
    @MessageField(name = "v4")
    public long endTime;
    @MessageField(name = "v5")
    public int warStatus;
    @MessageField(name = "v6")
    public long actId;
    @MessageField(name = "v7")
    public long actGroup;
    @MessageField(name = "v8")
    public int battleServerId;

}
