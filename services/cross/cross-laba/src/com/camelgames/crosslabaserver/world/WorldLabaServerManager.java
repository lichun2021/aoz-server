package com.camelgames.crosslabaserver.world;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.mina.core.session.IoSession;

import com.camelgames.ServerProtocol;
import com.camelgames.crosslabaserver.service.LoggerService;
import com.google.common.collect.Sets;

public class WorldLabaServerManager extends WorldLabaEntityProcessor<WorldLabaServer> {

    private ConcurrentHashMap<Long, WorldLabaServer> servers = new ConcurrentHashMap<Long, WorldLabaServer>();

    public void setOnline(long serverId, IoSession session) {
        if (session != null) {
            WorldLabaServer server = getServerWrite(serverId);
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

    public WorldLabaServer getServerWrite(long serverId) {
        if (servers.containsKey(serverId)) {
            return WorldLabaEntityManager.instance.getEntity(WorldLabaServer.class, serverId, WorldLabaEntity.NoWar);
        } else {
            return null;
        }
    }

    public WorldLabaServer createNewServer(long serverId) {
        WorldLabaServer server = new WorldLabaServer(serverId);
        server.create();
        return server;
    }

    public void setOffline(long serverId) {
        WorldLabaServer server = getServerWrite(serverId);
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
    protected WorldLabaServer get(long id) {
        return servers.get(id);
    }

    @Override
    protected void add(WorldLabaServer t) {
        servers.put(t.getId(), t);
    }

    @Override
    protected void update(WorldLabaServer t) {
        servers.put(t.getId(), t);
    }

    @Override
    protected void delete(WorldLabaServer t) {
        servers.remove(t.getId());
    }

    public Set<Long> onlineServers() {
        Set<Long> set = Sets.newTreeSet();
        for (WorldLabaServer svr : this.servers.values()) {
            if (svr.isOnline()) {
                set.add(svr.getId());
            }
        }
        return set;
    }

    @Override
    protected long getWarId() {
        return WorldLabaEntity.NoWar;
    }

    public static WorldLabaServerManager getInstance() {
        return WorldLabaEntityManager.instance.getProcessor(WorldLabaServer.class, WorldLabaEntity.NoWar);
    }

}
