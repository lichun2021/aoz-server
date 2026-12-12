package com.camelgames.alliancebattleserver.world;

import java.util.concurrent.locks.ReentrantLock;

import org.apache.mina.core.session.IoSession;

import com.camelgames.ServerProtocol;
import com.camelgames.alliancebattleserver.service.LoggerService;
import com.camelgames.messages.MessageBase;
import com.camelgames.tools.Time;

public class WorldServer extends WorldEntity {
    private int serverId;
    private IoSession session;
    private int lastSyncTime;

    public WorldServer(int serverId) {
        this.id = serverId;
        this.serverId = serverId;
    }

    public void setOnline(IoSession session) {
        setOffline();
        this.session = session;
        session.setAttribute(ServerProtocol.key, serverId);
        this.lastSyncTime = Time.nowInt();
    }

    public boolean isOnline() {
        // if (Time.nowInt() - lastSyncTime > ConstantConfig.session_keepalive_time && session != null) {
        // LoggerService.debug("session close for keepalive, {}", session);
        // WorldServerManager.instance.setOffline(serverId);
        // }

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

    public int getServerId() {
        return serverId;
    }

    public IoSession getIoSession() {
        return session;
    }

}
