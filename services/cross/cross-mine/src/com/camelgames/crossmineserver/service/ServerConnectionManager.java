package com.camelgames.crossmineserver.service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.mina.core.session.IoSession;

import com.camelgames.ServerProtocol;
import com.camelgames.crossmineserver.Bootstrap;
import com.camelgames.crossmineserver.rpc.RequestContext;
import com.camelgames.crossmineserver.world.WorldCrossMineMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.tools.Time;

public class ServerConnectionManager {
    public static final ServerConnectionManager instance = new ServerConnectionManager();
    private ConcurrentHashMap<Integer, ServerConnection> servers = new ConcurrentHashMap<Integer, ServerConnection>();

    public void setOnline(int serverId, IoSession session) {
        if (session != null) {
            ServerConnection server = servers.computeIfAbsent(serverId, k -> new ServerConnection(serverId));
            IoSession oldSession = server.getIoSession();
            if (oldSession != session) {
                CrossMineLoggerService.debug("ServerConnectionManager-setOnline serveId:{},ioSession:{},oldSession:{}", serverId, session.toString(),
                        oldSession == null ? "null" : oldSession.toString());
                server.setOnline(session);
                session.setAttribute(ServerProtocol.key, serverId);
                int groupId = CrossMineService.instance.getGroupId(serverId);
                if (groupId > 0) {
                    CrossMineMessageService.instance.addOnlineServer(serverId);
                }
            }
            server.setLastSyncTime(Time.nowLong());
        }
    }

    public ServerConnection getServerConnection(int serverId) {
        int targetServerId = CrossMineService.instance.getServerIdAfterMerge(serverId);
        return servers.get(targetServerId);
    }

    public void setOffline(int serverId) {
        ServerConnection server = servers.get(serverId);
        if (server != null) {
            server.setOffline();
            IoSession session = server.getIoSession();
            if (session == null) {
                CrossMineLoggerService.debug("server:{} offline no old session", new Object[] { serverId });
            } else {
                CrossMineLoggerService.debug("server:{} offline session {}", new Object[] { serverId, session });
            }
        }
    }

    public List<Integer> getOnlineServers() {
        List<Integer> list = new ArrayList<Integer>();
        for (ServerConnection server : this.servers.values()) {
            if (server.isOnline()) {
                list.add(server.getServerId());
            }
        }
        return list;
    }

    //    public void sendToServer(int serverId, CrossResponseMessage data) {
    //        WorldCrossMineMessage message = new WorldCrossMineMessage(serverId, data);
    //        RequestContext.addWorldMessage(message);
    //    }

    /**
     * data不允许传引用
     */
    public void sendToUser(long userId, CrossResponseMessage data) {
        data.userId = userId;
        int serverId = CrossMineService.instance.getUserServerId(userId);
        WorldCrossMineMessage message = new WorldCrossMineMessage(serverId, data);
        RequestContext.addWorldMessage(message);
    }

    public boolean commitToSend(WorldCrossMineMessage message) {
        if (Bootstrap.isStarted()) {
            int realServerId = CrossMineService.instance.getServerIdAfterMerge(message.getServerId());
            ServerConnection serverConnection = this.servers.get(realServerId);
            if (serverConnection == null) {
                CrossMineLoggerService.error("commitToSend failed, server:{} is null and can not send message:{}", realServerId, message.getData());
                return false;
            } else if (!serverConnection.isOnline()) {
                CrossMineLoggerService.error("commitToSend failed, server:{} is offline and can not send message:{}", realServerId, message.getData());
                return false;
            } else {
                if (message.getData().userId == null) {
                    CrossMineLoggerService.trace("commitToSend success, serverId:{}, msg:{}", message.getServerId(), message.getData());
                    return serverConnection.send(message.getData());
                } else {
                    CrossMineLoggerService.trace("commitToSend success, serverId:{}, userId:{}, msg:{}", message.getServerId(), message.getData().userId,
                            message.getData());
                    return serverConnection.send(message.getData());
                }
            }
        } else {
            CrossMineLoggerService.debug("commitToSend failed, cross mine server not start!");
            return false;
        }
    }

}
