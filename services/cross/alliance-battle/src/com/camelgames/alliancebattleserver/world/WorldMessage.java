package com.camelgames.alliancebattleserver.world;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;

public class WorldMessage {
    AlliBattleResponseMessage data;
    List<Long> userIdList;
    private long warId;
    private int serverId;
    
    
    public WorldMessage( AlliBattleResponseMessage data,long warId) {
        this.data = data;
        this.warId = warId;
    }

    public AlliBattleResponseMessage getData() {
        return data;
    }

    public void addUser(long userId) {
        if(!userIdList.contains(userId)) {
            userIdList.add(userId);
        }
    }

    public void setWatchers(List<Long> allPlayers) {
        this.userIdList = allPlayers;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public long getWarId() {
        return warId;
    }

    
    
    
}
