package com.camelgames.crosskingdomwarserver.world;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.mina.core.session.IoSession;

import com.camelgames.ServerProtocol;
import com.camelgames.crosskingdomwarserver.service.LoggerService;
import com.google.common.collect.Sets;

public class WorldServerManager extends WorldEntityProcessor<WorldServer> {
    public static WorldServerManager instance = null;
    private ConcurrentHashMap<Long, WorldServer> servers = new ConcurrentHashMap<Long, WorldServer>();

    public WorldServerManager() {
        instance = this;
    }

    public void setOnline(long serverId, IoSession session) {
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
        WorldServer server = getServerWrite(serverId);
        if (server != null) {
            server.setOffline();
        }

        IoSession session = server.getIoSession();
        if (session == null) {
            LoggerService.debug("server:{} offline no old session", new Object[] { serverId });
        } else {
            LoggerService.debug("server:{} offline session {}", new Object[] { serverId, session });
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
