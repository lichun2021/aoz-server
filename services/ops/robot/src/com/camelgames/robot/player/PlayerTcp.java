package com.camelgames.robot.player;


import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.robot.player.reqmsg.GracefulRelogin;
import com.camelgames.robot.player.reqmsg.PlayerReq;
import com.camelgames.robot.player.tcp.MessagePackCodecFactory;
import com.camelgames.robot.player.tcp.PlayerTcpHandler;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import org.apache.mina.core.filterchain.DefaultIoFilterChainBuilder;
import org.apache.mina.core.future.ConnectFuture;
import org.apache.mina.core.session.AbstractIoSession;
import org.apache.mina.core.session.IoSession;
import org.apache.mina.filter.codec.ProtocolCodecFilter;
import org.apache.mina.filter.logging.MdcInjectionFilter;
import org.apache.mina.transport.socket.nio.NioSocketConnector;

import java.net.InetSocketAddress;
import java.util.concurrent.atomic.AtomicInteger;

public class PlayerTcp {
    private static AtomicInteger sidCnt = new AtomicInteger(10000);
    private final PlayerInfo player;
    private String token;
    private NioSocketConnector connector;
    private IoSession session;
    private Multimap<Class<? extends PlayerReq>, Integer> sidMap = ArrayListMultimap.create();

    public PlayerTcp(PlayerInfo player) {
        this.player = player;
    }

    public void createSession() {
        String serverUrl = player.getStrategy().serverUrl;

        String host = serverUrl.split(":")[0];
        int port = Integer.parseInt(serverUrl.split(":")[1]);

        this.connector = new NioSocketConnector();
        DefaultIoFilterChainBuilder chain = connector.getFilterChain();
        chain.addLast("mdc", new MdcInjectionFilter());
        chain.addLast("codec", new ProtocolCodecFilter(new MessagePackCodecFactory()));
        connector.setHandler(new PlayerTcpHandler(this.player));
        connector.setConnectTimeoutCheckInterval(30);
        ConnectFuture cf = connector.connect(new InetSocketAddress(host, port));
        this.session = cf.awaitUninterruptibly().getSession();

        this.player.log("tcp session connected");
    }

    public void closeSession() {
        if (this.session != null) {
            this.session.close();
            ((AbstractIoSession) this.session).suspendRead();
        }
        this.session = null;

        this.connector.dispose();
    }

    public void sendMessage(PlayerReq commandReq, RequestMessage message) {
        try {
            message.commonRequest.token = this.token;
            message.commonRequest.sid = this.getSid(commandReq);

            this.player.log("tcp_req {}", message.toString());
            this.session.write(message).await();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    private int getSid(PlayerReq commandReq) {
        int sid = this.sidCnt.incrementAndGet();
        if (commandReq != null) {
            this.sidMap.put(commandReq.getClass(), sid);
        }
        return sid;
    }

    public boolean hasSid(PlayerReq req) {
        return this.sidMap.get(req.getClass()).size() > 0;
    }

    public void removeSid(Integer sid) {
        if (sid == null) {
            return;
        }
        Class<? extends PlayerReq> clazz = this.sidMap.asMap().entrySet().stream().filter(l -> l.getValue().contains(sid)).map(l -> l.getKey()).findAny().orElse(null);
        if (clazz != null) {
            this.sidMap.remove(clazz, sid);
        }
    }

    public void removeSid(PlayerReq req) {
        this.sidMap.removeAll(req.getClass());
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public boolean isReloginSid(int sid) {
        return this.sidMap.containsEntry(GracefulRelogin.class, sid);
    }
}
