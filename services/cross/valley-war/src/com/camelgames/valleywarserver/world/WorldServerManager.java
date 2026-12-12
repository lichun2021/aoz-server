package com.camelgames.valleywarserver.world;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.mina.core.session.IoSession;

import com.camelgames.ServerProtocol;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.valleywarserver.service.LoggerService;
import com.google.common.collect.Sets;

public class WorldServerManager extends WorldEntityProcessor<WorldServer> {
    public static WorldServerManager instance = null;
    private ConcurrentHashMap<Long, WorldServer> servers = new ConcurrentHashMap<Long, WorldServer>();

    public WorldServerManager() {
        instance = this;
    }

    public void setOnline(int serverId, int connectorId, IoSession session) {
        if (session != null) {
            WorldServer server = getServerWrite(serverId, connectorId);
            if (server == null) {
                server = createNewServer(serverId, connectorId);
            }
            IoSession oldSession = server.getIoSession();
            if (oldSession != session) {
                LoggerService.debug("WorldServerManager-setOnline serveId:{},ioSession:{},oldSession:{}", serverId, session.toString(), oldSession == null ? "null" : oldSession.toString());
                server.setOnline(session);
                session.setAttribute(ServerProtocol.server_id, serverId);
                session.setAttribute(ServerProtocol.connecter_id, connectorId);
                server.update();
            }
        }
    }

    public WorldServer getOnlineServer(int serverId) {
        RandomElementFactory<WorldServer> fac = new RandomElementFactory<WorldServer>();
        for (int connectorId = 1; connectorId <= 10; connectorId += 1) {
            long worldId = WorldServer.getWorldId(serverId, connectorId);
            WorldServer ws = this.servers.get(worldId);
            if (ws != null && ws.isOnline()) {
                fac.add(ws, 1000);
            }
        }
        return fac.isEmpty() ? null : fac.get();
    }

    public WorldServer getServerWrite(int serverId, int connectorId) {
        long worldId = WorldServer.getWorldId(serverId, connectorId);
        if (servers.containsKey(worldId)) {
            return WorldEntityManager.instance.getEntity(WorldServer.class, worldId);
        } else {
            return null;
        }
    }

    public WorldServer createNewServer(int serverId, int connectorId) {
        WorldServer server = new WorldServer(serverId, connectorId);
        server.create();
        return server;
    }

    public void setOffline(int serverId, int connectorId) {
        WorldServer server = getServerWrite(serverId, connectorId);
        if (server == null) {
            return;
        }

        server.setOffline();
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
        servers.put(t.getId(), t);
    }

    @Override
    protected void update(WorldServer t) {
        servers.put(t.getId(), t);
    }

    @Override
    protected void delete(WorldServer t) {
        servers.remove(t.getId());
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
