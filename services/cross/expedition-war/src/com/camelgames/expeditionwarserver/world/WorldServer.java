package com.camelgames.expeditionwarserver.world;

import java.util.concurrent.locks.ReentrantLock;

import org.apache.mina.core.session.IoSession;

import com.camelgames.expeditionwarserver.service.LoggerService;
import com.camelgames.messages.MessageBase;
import com.camelgames.doomsdayserver.ServerProtocol;
import com.camelgames.tools.Time;

public class WorldServer extends WorldExpeditionEntity {

    public static long getWorldId(int serverId, int connectorId) {
        return serverId * 1000 + connectorId;
    }

    private int serverId;
    private int connectorId;
    private IoSession session;
    private int lastSyncTime;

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
            LoggerService.debug("session close for keepalive, session {} serverId {} connectorId {}", session, this.serverId, this.connectorId);
            WorldServerManager.getInstance().setOffline(this.serverId, this.connectorId);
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
    protected WorldExpeditionEntity copyTo() {
        WorldServer newServer = new WorldServer(this.serverId, this.connectorId);
        newServer.copyFrom(this);
        return newServer;
    }

    @Override
    protected void copyFrom(WorldExpeditionEntity entity) {
        WorldServer copyServer = (WorldServer) entity;
        this.id = copyServer.id;
        this.warId = copyServer.warId;
        this.serverId = copyServer.serverId;
        this.connectorId = copyServer.connectorId;
        this.lastSyncTime = copyServer.lastSyncTime;
        this.session = copyServer.session;
    }

    @Override
    protected ReentrantLock getLock() {
        return null;
    }

    public IoSession getIoSession() {
        return session;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public int getConnectorId() {
        return connectorId;
    }

    public void setConnectorId(int connectorId) {
        this.connectorId = connectorId;
    }

}
