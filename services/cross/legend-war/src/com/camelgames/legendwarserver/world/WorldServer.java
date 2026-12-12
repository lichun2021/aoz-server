package com.camelgames.legendwarserver.world;

import java.util.concurrent.locks.ReentrantLock;

import org.apache.mina.core.session.IoSession;

import com.camelgames.ServerProtocol;
import com.camelgames.legendwarserver.service.LoggerService;
import com.camelgames.messages.MessageBase;
import com.camelgames.tools.Time;

public class WorldServer extends WorldLegendEntity {
    private IoSession session;
    private int lastSyncTime;

    public WorldServer(Long serverId) {
        this.id = serverId;
    }

    public void setOnline(IoSession session) {
        setOffline();
        this.session = session;
        session.setAttribute(ServerProtocol.key, this.id);
        this.lastSyncTime = Time.nowInt();
    }

    public boolean isOnline() {
        boolean isOnline = session != null && session.isConnected();
        if (!isOnline) {
            LoggerService.debug("session close for keepalive, {}", session);
            WorldServerManager.getInstance().setOffline(this.id);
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
    protected WorldLegendEntity copyTo() {
        WorldServer newServer = new WorldServer(this.id);
        newServer.copyFrom(this);
        return newServer;
    }

    @Override
    protected void copyFrom(WorldLegendEntity entity) {
        WorldServer copyServer = (WorldServer) entity;
        this.id = copyServer.id;
        this.warId = copyServer.warId;
        this.lastSyncTime = copyServer.lastSyncTime;
    }

    @Override
    protected ReentrantLock getLock() {
        return null;
    }

    public IoSession getIoSession() {
        return session;
    }

}
