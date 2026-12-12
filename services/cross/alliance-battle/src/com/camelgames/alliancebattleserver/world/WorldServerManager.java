package com.camelgames.alliancebattleserver.world;

import java.util.concurrent.ConcurrentHashMap;

import org.apache.mina.core.session.IoSession;

import com.camelgames.ServerProtocol;
import com.camelgames.alliancebattleserver.service.LoggerService;

public class WorldServerManager extends WorldEntityProcessor<WorldServer> {
    public static WorldServerManager instance = null;
    private ConcurrentHashMap<Integer, WorldServer> servers = new ConcurrentHashMap<Integer, WorldServer>();

    public WorldServerManager() {
        instance = this;
    }

    public void setOnline(int serverId, IoSession session) {
        if (session != null) {
            WorldServer server = getServerWrite(serverId);
            if (server == null) {
                server = createNewServer(serverId);
                LoggerService.debug("WorldServerManager createNewServer serverId:{}, session: {}", serverId, session);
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

    public WorldServer getServerWrite(int serverId) {
        if (servers.containsKey(serverId)) {
            return WorldEntityManager.instance.getEntity(WorldServer.class, serverId);
        } else {
            return null;
        }
    }

    public WorldServer createNewServer(int serverId) {
        WorldServer server = new WorldServer(serverId);
        server.create();
        return server;
    }

    public void setOffline(int serverId) {
        WorldServer server = getServerWrite(serverId);
        if (server != null) {
            server.setOffline();
        } else {
            return;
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
        Integer key = new Integer((int) id);
        return servers.get(key);
    }

    @Override
    protected void add(WorldServer t) {
        LoggerService.debug("WorldServerManager add serverId:{}, worldServer: {}", t.getServerId(), t);
        servers.put(t.getServerId(), t);
    }

    @Override
    protected void update(WorldServer t) {
        LoggerService.debug("WorldServerManager update serverId:{}, worldServer: {}", t.getServerId(), t);
        servers.put(t.getServerId(), t);
    }

    @Override
    protected void delete(WorldServer t) {
        LoggerService.debug("WorldServerManager delete serverId:{}, worldServer: {}", t.getServerId(), t);
        servers.remove(t.getServerId());
    }
}
