package com.camelgames.valleywarserver.world;

import java.util.concurrent.locks.ReentrantLock;

import org.apache.mina.core.session.IoSession;

import com.camelgames.ServerProtocol;
import com.camelgames.messages.MessageBase;
import com.camelgames.tools.Time;
import com.camelgames.valleywarserver.service.LoggerService;

public class WorldServer extends WorldEntity {
    private int serverId;
    private IoSession session;
    private int connectorId;
    private int lastSyncTime;

    public static long getWorldId(int serverId, int connectorId) {
        return serverId * 1000 + connectorId;
    }

    public WorldServer(int serverId, int connectorId) {
        this.serverId = serverId;
        this.connectorId = connectorId;
        this.id = getWorldId(this.serverId, this.connectorId);
    }

    public void setOnline(IoSession session) {
        setOffline();
        this.session = session;
        session.setAttribute(ServerProtocol.server_id, this.serverId);
        session.setAttribute(ServerProtocol.connecter_id, this.connectorId);
        this.lastSyncTime = Time.nowInt();
    }

    public boolean isOnline() {
        boolean isOnline = session != null && session.isConnected();
        if (!isOnline) {
            LoggerService.debug("session close for keepalive, {}", session);
            WorldServerManager.instance.setOffline(this.serverId, this.connectorId);
        }
        return isOnline;
    }

    void setOffline() {
        if (session != null && session.isConnected()) {
            session.close(true);
        }
    }


    public boolean send(MessageBase message) {
        if (!isOnline()) {
            return false;
        }
        session.write(message);
        return true;
    }

    @Override
    protected WorldEntity copyTo() {
        WorldServer newServer = new WorldServer(this.serverId, this.connectorId);
        newServer.copyFrom(this);
        return newServer;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
        WorldServer copyServer = (WorldServer) entity;
        this.id = copyServer.id;
        this.lastSyncTime = copyServer.lastSyncTime;
        this.serverId = copyServer.serverId;
        this.connectorId = copyServer.connectorId;
    }

    @Override
    protected ReentrantLock getLock() {
        return null;
    }

    public IoSession getIoSession() {
        return session;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public int getServerId() {
        return serverId;
    }

    public int getConnectorId() {
        return connectorId;
    }

    public void setConnectorId(int connectorId) {
        this.connectorId = connectorId;
    }

}
