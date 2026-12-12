package com.camelgames.royalwarserver.world;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;

public class WorldRoyalMessage {

    private CrossResponseMessage data;
    private long serverId;

    public WorldRoyalMessage(long serverId, CrossResponseMessage data) {
        this.data = data;
        this.serverId = serverId;
    }

    public CrossResponseMessage getData() {
        return data;
    }

    public long getServerId() {
        return serverId;
    }

    public void setData(CrossResponseMessage data) {
        this.data = data;
    }

}
