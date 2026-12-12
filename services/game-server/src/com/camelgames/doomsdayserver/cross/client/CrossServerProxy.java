package com.camelgames.doomsdayserver.cross.client;

import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.mina.core.filterchain.DefaultIoFilterChainBuilder;
import org.apache.mina.core.future.ConnectFuture;
import org.apache.mina.core.session.IoSession;
import org.apache.mina.filter.codec.ProtocolCodecFactory;
import org.apache.mina.filter.codec.ProtocolCodecFilter;
import org.apache.mina.filter.logging.MdcInjectionFilter;
import org.apache.mina.transport.socket.nio.NioSocketConnector;

import com.camelgames.doomsdayserver.ServerProtocol;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.cross.UserRequestSidTimeoutManager;
import com.camelgames.doomsdayserver.cross.bean.CrossServerConfig;
import com.camelgames.doomsdayserver.cross.client.impl.TcpRPCResponseHandler;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossServerHeartBeat;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.rpc.RPCAction;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;

public class CrossServerProxy {

    public static CrossServerProxy instance = new CrossServerProxy();
    private TcpRPCResponseHandler handler = new TcpRPCResponseHandler();

    /**
     * 游戏服连接争霸赛(RaceServer),巅峰(AllianceBattleServer),蛮荒(LegendWarServer),新远征(ExpeditionWarServer),老远征匹配服(CrossKingdomWarServer),帝国战场(EmpireWar),跑马圈地(SurvialWar),聊天服务器(ChatServer)都是一条session
     * 
     * 游戏服连接游戏服的session,会有多条session(针对时空的优化,因为如果全部改成多条,所有相关的业务服务器,都要改成同时支持多个session的情况,改动太大,风险较高)
     */
    private ConcurrentHashMap<Integer, CrossServerConnectorList> sessionMap = new ConcurrentHashMap<Integer, CrossServerConnectorList>();

    public static boolean isGameServer(int serverId) {
        return serverId < 10000;
    }

    public CrossServerProxy() {
//        Executors.newSingleThreadScheduledExecutor().scheduleWithFixedDelay(new Runnable() {
//            @Override
//            public void run() {
//                sendHeartbeatRequest();
//            }
//        }, 0, 1, TimeUnit.MINUTES);
    }

    public void sendHeartbeatRequest() {
        List<CrossServerConnectorList> connectors = new ArrayList<CrossServerConnectorList>(sessionMap.values());
        for (CrossServerConnectorList connectorList : connectors) {
            for (Entry<Integer, CrossServerConnector> ent : connectorList.getConnectorMap().entrySet()) {
                int connectorId = ent.getKey();
                CrossServerConnector connector = ent.getValue();
                try {
                    LoggerService.debug("send cross server heartbeat serverId:{} connectorId:{}", connector.serverId, connectorId);
                    RPCCrossServerHeartBeat.Request heartBeatRequest = new RPCCrossServerHeartBeat.Request();
                    heartBeatRequest.fromServerId = ConstantConfig.server_id;
                    heartBeatRequest.toServerId = connector.serverId;
                    heartBeatRequest.connectorId = connectorId;
                    CrossServerProxy.instance.sendCrossHeartBeatMessage(heartBeatRequest, connectorId, connector);
                } catch (Throwable e) {
                    LoggerService.error("cross server heartbeat failed", e);
                }
            }
        }
    }

    public synchronized boolean createConnection(CrossServerConfig conf, ProtocolCodecFactory codec, String typeName) {
        if (conf == null) {
            LoggerService.debug("connect alliBattleServerId conf is null");
            return false;
        }
        if (isGameServer(conf.getId())) {
            createConnection(conf, codec, 1, typeName);
            createConnection(conf, codec, 2, typeName);
            createConnection(conf, codec, 3, typeName);
            return true;
        } else {
            return createConnection(conf, codec, 1, typeName);
        }
    }

    private synchronized boolean createConnection(CrossServerConfig conf, ProtocolCodecFactory codec, int connectorId, String typeName) {
        if (conf == null) {
            LoggerService.debug("connect alliBattleServerId conf is null");
            return false;
        }
        if (isActive(conf.getId(), connectorId)) {
            LoggerService.debug("connect alliBattleServerId:{} connectorId:{} is active", conf.getId(), connectorId);
            return false;
        }
        CrossServerConnectorList connList = this.sessionMap.get(conf.getId());
        if (connList == null) {
            connList = new CrossServerConnectorList();
            connList.setServerId(conf.getId());
            this.sessionMap.put(conf.getId(), connList);
        }
        boolean failed = false;
        CrossServerConnector newConnector = null;
        try {
            LoggerService.debug("createConnection alliBatleServerId:{} is inActive", conf.getId());
            closeConnection(conf.getId(), connectorId);
            if (conf != null) {
                NioSocketConnector connector = new NioSocketConnector();
                DefaultIoFilterChainBuilder chain = connector.getFilterChain();
                chain.addLast("mdc", new MdcInjectionFilter());
                chain.addLast("codec", new ProtocolCodecFilter(codec));
                connector.setHandler(handler);
                connector.setConnectTimeoutCheckInterval(30);
                newConnector = new CrossServerConnector(null, connector, conf.getId());
                ConnectFuture cf = connector.connect(new InetSocketAddress(conf.getIntranetIp(), conf.getIntranetPort()));
                IoSession session = cf.awaitUninterruptibly().getSession();
                newConnector.activeSession(session);
                session.setAttribute(ServerProtocol.server_id, conf.getId());
                session.setAttribute(ServerProtocol.connecter_id, connectorId);
                connList.getConnectorMap().put(connectorId, newConnector);
                return true;
            }
        } catch (Throwable e) {
            failed = true;
            LoggerService.error("connect error  " + conf.getId() + " ,type=" + typeName + " , " + e.getMessage());
        } finally {
            if (failed) {
                if (newConnector != null) {
                    newConnector.close();
                }
            }
        }
        return false;
    }

    private boolean sendCrossHeartBeatMessage(CrossRequestMessage message, int connectorId, CrossServerConnector conn) {
        boolean success = false;
        if (isActive(message.toServerId, connectorId)) {
            IoSession session = conn.getSession();
            session.write(message);
            success = true;
            if (message.getAction() != RPCAction.crossHeartBeat.id()) {
                conn.lastRequestTime = Time.nowLong();
            }
            if (message.commonRequest.sid != 0) {
                UserRequestSidTimeoutManager.instance.addUserSid(message.userId, message.commonRequest.sid, message.toServerId.intValue(), message.getAction());
            }
        }
        return success;
    }

    public boolean sendMessage(CrossRequestMessage message) {
        int toServerId = message.toServerId.intValue();
        boolean success = false;
        CrossServerConnectorList connList = this.sessionMap.get(toServerId);
        if (connList == null) {
            return success;
        }
        RandomElementFactory<Integer> fac = new RandomElementFactory<Integer>();
        for (int connectorId : connList.getConnectorMap().keySet()) {
            if (isActive(toServerId, connectorId)) {
                fac.add(connectorId, 1000);
            }
        }
        if (fac.isEmpty()) {
            return success;
        }
        int connectorId = fac.get();
        CrossServerConnector conn = connList.getConnectorMap().get(connectorId);
        IoSession session = conn.getSession();
        session.write(message);
        success = true;
        if (message.getAction() != RPCAction.crossHeartBeat.id()) {
            conn.lastRequestTime = Time.nowLong();
        }
        if (message.commonRequest.sid != 0) {
            UserRequestSidTimeoutManager.instance.addUserSid(message.userId, message.commonRequest.sid, toServerId, message.getAction());
        }
        return success;
    }

    public boolean isActive(int serverId, int connectorId) {
        CrossServerConnectorList connList = this.sessionMap.get(serverId);
        if (connList != null) {
            CrossServerConnector conn = connList.getConnectorMap().get(connectorId);
            if (conn != null) {
                return conn.isActive();
            }
        }
        return false;
    }

    public boolean isActive(int serverId) {
        CrossServerConnectorList connList = this.sessionMap.get(serverId);
        if (connList != null) {
            for (int connectorId : connList.getConnectorMap().keySet()) {
                if (isActive(serverId, connectorId)) {
                    return true;
                }
            }
        }
        return false;
    }

    public CrossServerConnectorList getConnectorList(int serverId) {
        return this.sessionMap.get(serverId);
    }

    public synchronized void closeConnection(int serverId, int connectorId) {
        CrossServerConnectorList connList = getConnectorList(serverId);
        if (connList != null) {
            CrossServerConnector conn = connList.getConnectorMap().get(connectorId);
            if (conn != null) {
                conn.close();
            }
            connList.getConnectorMap().remove(connectorId);
        }
    }

    public long getAlliBattleServerConnectTime(int serverId) {
        int connectorId = 1;
        CrossServerConnectorList connList = getConnectorList(serverId);
        if (connList != null) {
            CrossServerConnector conn = connList.getConnectorMap().get(connectorId);
            if (conn != null) {
                return conn.connectTime;
            }
        }
        return Long.MAX_VALUE;
    }

    public long getGameServerLastRequestTime(int serverId, int connectorId) {
        CrossServerConnectorList connList = getConnectorList(serverId);
        if (connList != null) {
            CrossServerConnector conn = connList.getConnectorMap().get(connectorId);
            if (conn != null) {
                return conn.lastRequestTime;
            }
        }
        return Long.MAX_VALUE;
    }

    public static void main(String[] args) {
        Map<Long, Integer> testMap = new HashMap<Long, Integer>();
        testMap.put(1L, 1);
        long val = 1;
        System.out.println(testMap.containsKey(val));
    }

    public void heartbeatSuccess(int serverId, int connectorId) {
        CrossServerConnectorList connList = sessionMap.get(serverId);
        if (connList != null) {
            CrossServerConnector connector = connList.getConnectorMap().get(connectorId);
            if (connector != null) {
                connector.heartbeat();
            }
        }
    }
}
