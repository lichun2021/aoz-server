package com.camelgames.chatserver.world;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.mina.core.session.IoSession;

import com.camelgames.ServerProtocol;
import com.camelgames.chatserver.service.LoggerService;
import com.google.common.collect.Sets;

public class WorldServerManager extends WorldEntityProcessor<WorldServer> {
    public static WorldServerManager instance = null;
    private ConcurrentHashMap<Long, WorldServer> servers = new ConcurrentHashMap<Long, WorldServer>();

    public WorldServerManager() {
        instance = this;
    }

    public void setOnline(int serverId, IoSession session) {
        if (session != null) {
            WorldServer server = getServerWrite(serverId);
            if (server == null) {
                server = createNewServer(serverId);
            }
            IoSession oldSession = server.getIoSession();
            if (oldSession != session) {
                LoggerService.debug("WorldServerManager-setOnline serveId:{},ioSession:{},oldSession:{}", serverId, session.toString(), oldSession == null ? "null" : oldSession.toString());
                server.setOnline(session);
                session.setAttribute(ServerProtocol.key, serverId);
                server.update();
            }
        }
    }

    public WorldServer getServerWrite(long serverId) {
        if (servers.containsKey(serverId)) {
            return WorldEntityManager.instance.getEntity(WorldServer.class, serverId);
        } else {
            return null;
        }
    }

    public WorldServer createNewServer(long serverId) {
        WorldServer server = new WorldServer(serverId);
        server.create();
        return server;
    }

    public void setOffline(long serverId) {
        setOffline(serverId, null);
    }

    public void setOffline(long serverId, IoSession closingSession) {
        WorldServer server = getServerWrite(serverId);
        if (server == null) {
            return;
        }
        IoSession curSession = server.getIoSession();
        if (closingSession != null && curSession != null && curSession != closingSession) {
            LoggerService.debug("server:{} ignore stale session close {}, active session is {}", new Object[] { serverId, closingSession, curSession });
            return;
        }
        server.setOffline();
        if (curSession == null) {
            LoggerService.debug("server:{} offline no old session", new Object[] { serverId });
        } else {
            LoggerService.debug("server:{} offline session {}", new Object[] { serverId, curSession });
        }
    }

    @Override
    protected WorldServer get(long id) {
        return servers.get(id);
    }

    @Override
    protected void add(WorldServer t) {
        servers.put(t.getServerId(), t);
    }

    @Override
    protected void update(WorldServer t) {
        servers.put(t.getServerId(), t);
    }

    @Override
    protected void delete(WorldServer t) {
        servers.remove(t.getServerId());
    }

    public Set<Long> onlineServers() {
        Set<Long> set = Sets.newTreeSet();
        for (WorldServer svr : this.servers.values()) {
            if (svr.isOnline()) {
                set.add(svr.getId());
            }
        }
        return set;
    }

}
