package com.camelgames.doomsdayserver.cross.client;

import java.util.Map;

import com.google.common.collect.Maps;

public class CrossServerConnectorList {

    private int serverId;
    private Map<Integer, CrossServerConnector> connectorMap = Maps.newHashMap();

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public Map<Integer, CrossServerConnector> getConnectorMap() {
        return connectorMap;
    }

    public void addConnector(int connectorId, CrossServerConnector connector) {
        this.connectorMap.put(connectorId, connector);
    }

}
