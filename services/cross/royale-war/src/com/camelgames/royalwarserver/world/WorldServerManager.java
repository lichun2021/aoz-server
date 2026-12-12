package com.camelgames.royalwarserver.world;

import com.camelgames.ServerProtocol;
import com.camelgames.royalwarserver.service.LoggerService;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import org.apache.mina.core.session.IoSession;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class WorldServerManager extends WorldRoyalEntityProcessor<WorldServer> {

    private ConcurrentHashMap<Long, WorldServer> servers = new ConcurrentHashMap<Long, WorldServer>();

    public void setOnline(int serverId, int connectorId, IoSession session) {
        if (session != null) {
            WorldServer server = getServerWrite(serverId, connectorId);
            if (server == null) {
                server = createNewServer(serverId, connectorId);
            }
            IoSession oldSession = server.getIoSession();
            if (oldSession != session) {
                LoggerService.debug("WorldServerManager-setOnline serveId:{}, connectorId:{}, ioSession:{}, oldSession:{}", serverId, connectorId, session.toString(), oldSession == null ? "null"
                        : oldSession.toString());
                server.setOnline(session);
                session.setAttribute(ServerProtocol.server_id, serverId);
                session.setAttribute(ServerProtocol.connecter_id, connectorId);
                server.update();
            }
        }
    }

    public WorldServer getServerWrite(int serverId, int connectorId) {
        long worldId = WorldServer.getWorldId(serverId, connectorId);
        if (servers.containsKey(worldId)) {
            return WorldRoyalEntityManager.instance.getEntity(WorldServer.class, worldId, WorldRoyalEntity.NoWar, WorldRoyalEntity.NoBattleField);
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
            LoggerService.debug("server:{} connectorId:{} offline no old session", new Object[] { serverId, connectorId });
        } else {
            LoggerService.debug("server:{} connectorId:{} offline session {}", new Object[] { serverId, connectorId, session });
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

    public Set<Integer> onlineServers() {
        Set<Integer> set = Sets.newTreeSet();
        for (WorldServer svr : this.servers.values()) {
            if (svr.isOnline()) {
                set.add(svr.getServerId());
            }
        }
        return set;
    }

    @Override
    protected long getWarId() {
        return WorldRoyalEntity.NoWar;
    }

    @Override
    protected int getBattleField() {
        return WorldRoyalEntity.NoBattleField;
    }

    public static WorldServerManager getInstance() {
        return WorldRoyalEntityManager.instance.getProcessor(WorldServer.class, WorldRoyalEntity.NoWar, WorldRoyalEntity.NoBattleField);
    }

    public List<WorldServer> getRandomWorldServerList(long serverId) {
        List<WorldServer> list = Lists.newArrayList();
        List<Integer> connectorIds = Lists.newArrayList();
        for (int i = 1; i <= 10; i++) {
            connectorIds.add(i);
        }
        Collections.shuffle(connectorIds);
        for (int connectorId : connectorIds) {
            long worldId = WorldServer.getWorldId((int)serverId, connectorId);
            WorldServer ws = this.servers.get(worldId);
            if (ws != null && ws.isOnline()) {
                list.add(ws);
            }
        }
        if(list.isEmpty()) {
        	LoggerService.debug("getRandomWorldServerList empty serverId:{},servers:{}",serverId,this.servers.keySet());
        }
        return list;
    }

}
