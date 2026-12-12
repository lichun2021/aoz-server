package com.camelgames.expeditionwarserver.world;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;

public class WorldExpeditionMessage {

    private CrossResponseMessage data;
    private int serverId;

    public WorldExpeditionMessage(int serverId, CrossResponseMessage data) {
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
