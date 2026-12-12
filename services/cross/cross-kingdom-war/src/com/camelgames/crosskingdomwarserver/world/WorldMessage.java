package com.camelgames.crosskingdomwarserver.world;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;

public class WorldMessage {

    private CrossResponseMessage data;
    private int serverId;

    public CrossResponseMessage getData() {
        return data;
    }

    public int getServerId() {
        return serverId;
    }

    public WorldMessage setData(CrossResponseMessage data) {
        this.data = data;
        return this;
    }

    public WorldMessage setServerId(int serverId) {
        this.serverId = serverId;
        return this;
    }

}
