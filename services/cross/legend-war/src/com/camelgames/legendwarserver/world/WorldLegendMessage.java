package com.camelgames.legendwarserver.world;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;

public class WorldLegendMessage {

    private CrossResponseMessage data;
    private int serverId;

    public WorldLegendMessage(int serverId, CrossResponseMessage data) {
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
