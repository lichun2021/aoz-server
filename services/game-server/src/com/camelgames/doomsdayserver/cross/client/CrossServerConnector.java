package com.camelgames.doomsdayserver.cross.client;

import org.apache.mina.core.session.AbstractIoSession;
import org.apache.mina.core.session.IoSession;
import org.apache.mina.transport.socket.nio.NioSocketConnector;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.Time;

public class CrossServerConnector {
    IoSession session;
    NioSocketConnector connector;
    long connectTime;
    int serverId;
    long lastRequestTime = Time.nowLong();
    long lastHeartbeatTime;

    public CrossServerConnector(IoSession validSession, NioSocketConnector c, int serverId) {
        this.session = validSession;
        this.connector = c;
        this.serverId = serverId;
    }

    public void close() {
        try {
            LoggerService.debug("cross server connector:{}, session:{}, server:{},lastConnTime:{}", connector, session, serverId, connectTime);
            if (this.session != null) {
                this.session.close(true);
                ((AbstractIoSession) session).suspendRead();
            }
            this.connector.dispose();
        } catch (Throwable e) {
            LoggerService.debug("cross server connector:{}, session:{}, server:{} error ", connector, session, serverId);
            e.printStackTrace();
        }
    }

    public IoSession getSession() {
        return session;
    }

    public NioSocketConnector getConnector() {
        return connector;
    }

    public void activeSession(IoSession session2) {
        this.session = session2;
        this.connectTime = Time.nowLong();
        this.lastHeartbeatTime = Time.nowLong();
    }

    public void heartbeat() {
        this.lastHeartbeatTime = Time.nowLong();
    }

    public boolean isActive() {
        return session != null && session.isConnected() && Time.nowLong() - lastHeartbeatTime < Time.Minute * 3;
    }
}
