package com.camelgames.crossmineserver.world;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;

public class WorldCrossMineMessage {

    private CrossResponseMessage data;
    private int serverId;

    public WorldCrossMineMessage(int serverId, CrossResponseMessage data) {
        this.data = data;
        this.serverId = serverId;
    }

    public CrossResponseMessage getData() {
        return data;
    }

    public int getServerId() {
        return serverId;
    }

    public void setData(CrossResponseMessage data) {
        this.data = data;
    }

}
