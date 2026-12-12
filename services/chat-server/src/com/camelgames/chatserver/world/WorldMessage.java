package com.camelgames.chatserver.world;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;

public class WorldMessage {

    private AlliBattleResponseMessage data;
    private int serverId;

    public AlliBattleResponseMessage getData() {
        return data;
    }

    public int getServerId() {
        return serverId;
    }

    public WorldMessage setData(AlliBattleResponseMessage data) {
        this.data = data;
        return this;
    }

    public WorldMessage setServerId(int serverId) {
        this.serverId = serverId;
        return this;
    }

}
