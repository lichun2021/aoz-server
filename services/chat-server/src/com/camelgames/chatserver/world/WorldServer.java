package com.camelgames.chatserver.world;

import java.util.concurrent.locks.ReentrantLock;

import org.apache.mina.core.session.IoSession;

import com.camelgames.ServerProtocol;
import com.camelgames.chatserver.service.LoggerService;
import com.camelgames.messages.MessageBase;
import com.camelgames.tools.Time;

public class WorldServer extends WorldEntity {
    private Long serverId;
    private IoSession session;
    private int lastSyncTime;

    public WorldServer(Long serverId) {
        this.id = serverId;
        this.serverId = new Long(serverId);
    }

    public void setOnline(IoSession session) {
        IoSession old = this.session;
        this.session = session;
        session.setAttribute(ServerProtocol.key, serverId.intValue());
        this.lastSyncTime = Time.nowInt();
        if (old != null && old != session && old.isConnected()) {
            old.close(true);
        }
    }

    public boolean isOnline() {
        boolean isOnline = session != null && session.isConnected();
        if (!isOnline) {
            LoggerService.debug("session close for keepalive, {}", session);
            WorldServerManager.instance.setOffline(serverId);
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
        WorldServer newServer = new WorldServer(serverId);
        newServer.copyFrom(this);
        return newServer;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
        WorldServer copyServer = (WorldServer) entity;
        this.serverId = copyServer.serverId;
        this.id = copyServer.id;
        this.lastSyncTime = copyServer.lastSyncTime;
    }

    @Override
    protected ReentrantLock getLock() {
        return null;
    }

    public long getServerId() {
        return serverId;
    }

    public IoSession getIoSession() {
        return session;
    }

}
