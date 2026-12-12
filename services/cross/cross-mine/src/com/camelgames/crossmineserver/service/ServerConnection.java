package com.camelgames.crossmineserver.service;

import org.apache.mina.core.session.IoSession;

import com.camelgames.ServerProtocol;
import com.camelgames.messages.MessageBase;
import com.camelgames.tools.Time;

public class ServerConnection {
    private static final long MAX_KEEP_ALIVE_TIME = 10 * Time.Minute;
    private IoSession ioSession;
    private long lastSyncTime;
    private int serverId;

    public ServerConnection(int serverId) {
        this.serverId = serverId;
    }

    public void setOnline(IoSession session) {
        setOffline();
        this.ioSession = session;
        session.setAttribute(ServerProtocol.key, this.serverId);
        this.lastSyncTime = Time.nowLong();
    }
    
    public boolean isOnline() {
        boolean isOnline = ioSession != null && ioSession.isConnected();
        if (!isOnline) {
            return false;
        } else if (lastSyncTime + MAX_KEEP_ALIVE_TIME < Time.nowLong()) {
            CrossMineLoggerService.debug("session close for keepalive, server_id {}, session {}", serverId, ioSession);
            ServerConnectionManager.instance.setOffline(this.serverId);
            return false;
        } else {
            return true;
        }
    }

    void setOffline() {
        if (ioSession != null && ioSession.isConnected()) {
            ioSession.close(true);
        }
    }

    public boolean send(MessageBase message) {
        if (!isOnline()) {
            return false;
        }
        ioSession.write(message);
        return true;
    }

    public IoSession getIoSession() {
        return ioSession;
    }

    public int getServerId() {
        return serverId;
    }

    public void setLastSyncTime(long lastSyncTime) {
        this.lastSyncTime = lastSyncTime;
    }

}
