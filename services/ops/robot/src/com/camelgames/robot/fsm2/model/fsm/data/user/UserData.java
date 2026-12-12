package com.camelgames.robot.fsm2.model.fsm.data.user;

import akka.actor.ActorRef;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUser;
import com.camelgames.doomsdayserver.survivalwar.view.ViewSWUpdateUserData;
import com.camelgames.robot.fsm2.model.fsm.event.UserCommand;
import com.camelgames.robot.fsm2.tcp.handler.UserHandler;
import com.camelgames.robot.player.reqmsg.GracefulRelogin;
import com.camelgames.robot.player.tcp.MessagePackCodecFactory;
import com.camelgames.robot.util.ServerUrl;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;
import org.apache.mina.core.filterchain.DefaultIoFilterChainBuilder;
import org.apache.mina.core.future.ConnectFuture;
import org.apache.mina.core.session.AbstractIoSession;
import org.apache.mina.core.session.IoSession;
import org.apache.mina.filter.codec.ProtocolCodecFilter;
import org.apache.mina.filter.logging.MdcInjectionFilter;
import org.apache.mina.transport.socket.nio.NioSocketConnector;

import java.net.InetSocketAddress;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

// 玩家登录所需的全部数据
public class UserData {

    public static final String url = ServerUrl.getUrlPrefix(ServerUrl.SSO);

    private ActorRef sysRef;
    private ActorRef self;
    // 玩家ID
    private long id;
    private int serverId;
    private String authKey = "";
    private String serverUrl;
    private String authKey2 = "";
    private UserData.TCP tcp;

    private final List<RequestMessage> requestList = Lists.newArrayList();

    private ViewUser viewUser = new ViewUser();
    private ViewSWUpdateUserData viewSWUpdateUserData = new ViewSWUpdateUserData();
    private List<ViewTroop> swTroop = Lists.newArrayList();
    private Integer swSeasonId;
    private Integer swRoundId;
    private Long swWarId;
    private String unrivaledStartKey;

    public UserData() {
    }

    public ViewUser getViewUser() {
        return viewUser;
    }

    public void setViewUser(ViewUser viewUser) {
        this.viewUser = viewUser;
    }

    public ViewSWUpdateUserData getViewSWUpdateUserData() {
        return viewSWUpdateUserData;
    }

    public void setViewSWUpdateUserData(ViewSWUpdateUserData viewSWUpdateUserData) {
        this.viewSWUpdateUserData = viewSWUpdateUserData;
    }

    public List<ViewTroop> getSwTroop() {
        return swTroop;
    }

    public void setSwTroop(List<ViewTroop> swTroop) {
        this.swTroop = swTroop;
    }

    public Integer getSwSeasonId() {
        return swSeasonId;
    }

    public void setSwSeasonId(Integer swSeasonId) {
        this.swSeasonId = swSeasonId;
    }

    public Integer getSwRoundId() {
        return swRoundId;
    }

    public void setSwRoundId(Integer swRoundId) {
        this.swRoundId = swRoundId;
    }

    public Long getSwWarId() {
        return swWarId;
    }

    public void setSwWarId(Long swWarId) {
        this.swWarId = swWarId;
    }

    public String getUnrivaledStartKey() {
        return unrivaledStartKey;
    }

    public void setUnrivaledStartKey(String unrivaledStartKey) {
        this.unrivaledStartKey = unrivaledStartKey;
    }

    // 复制对象
    public void copy(UserData from) {
        this.self = from.self;
        this.sysRef = from.sysRef;
        this.id = from.id;
        this.serverId = from.serverId;
        this.authKey = from.authKey;
    }

    public ActorRef getSysRef() {
        return sysRef;
    }

    public void setSysRef(ActorRef sysRef) {
        this.sysRef = sysRef;
    }

    public ActorRef getSelf() {
        return self;
    }

    public void setSelf(ActorRef self) {
        this.self = self;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public String getAuthKey() {
        return authKey;
    }

    public void setAuthKey(String authKey) {
        this.authKey = authKey;
    }

    public Map<Object, Object> getData() {
        return ImmutableMap.<Object, Object>builder()
                .put("ch", "camel_google_dev")
                .put("dev_id", UUID.randomUUID().toString())
                .put("au_k", authKey)
                .put("v", "1.3.678")
                .build();
    }

    public String getServerUrl() {
        return serverUrl;
    }

    public void setServerUrl(String serverUrl) {
        this.serverUrl = serverUrl;
    }

    public String getAuthKey2() {
        return authKey2;
    }

    public void setAuthKey2(String authKey2) {
        this.authKey2 = authKey2;
    }

    public UserData.TCP getTcp() {
        return tcp;
    }

    public void setTcp(UserData.TCP tcp) {
        this.tcp = tcp;
    }

    public void addRequests(List<RequestMessage> requestMessages) {
        this.requestList.clear();
        this.requestList.addAll(requestMessages);
    }

    public RequestMessage nextRequest() {
        return requestList.remove(0);
    }

    public boolean hasNextRequest() {
        return !requestList.isEmpty();
    }

    // tcp
    public static class TCP {
        private static final AtomicInteger counter = new AtomicInteger(10000);
        private String token;
        private NioSocketConnector connector;
        private IoSession session;
        // 发出去的
        public final Multimap<Class<? extends UserCommand>, Integer> sidMap = ArrayListMultimap.create();
        // 回来的
        public final Set<Integer> responseSids = Sets.newHashSet();

        public boolean isResponseComplete() {
            for (Integer sid : this.responseSids) {
                if (!sidMap.values().contains(sid)) {
                    return false;
                }
            }
            return true;
        }

        public void createSession(String url, ActorRef actorRef) {
            String[] server = url.split(":");
            this.connector = new NioSocketConnector();
            DefaultIoFilterChainBuilder chain = connector.getFilterChain();
            chain.addLast("mdc", new MdcInjectionFilter());
            chain.addLast("codec", new ProtocolCodecFilter(new MessagePackCodecFactory()));
            connector.setHandler(new UserHandler(actorRef));
            connector.setConnectTimeoutCheckInterval(30);
            ConnectFuture cf = connector.connect(new InetSocketAddress(server[0], Integer.parseInt(server[1])));
            this.session = cf.awaitUninterruptibly().getSession();
        }

        public void closeSession() {
            if (this.session != null) {
                this.session.close(false);
                ((AbstractIoSession) this.session).suspendRead();
            }
            this.session = null;
            this.connector.dispose();
        }

        public void sendMessage(UserCommand command, RequestMessage message) {
            try {
                // System.err.println("sendMessage=" + command.getClass().getSimpleName() + ". token=" + this.token);
                message.commonRequest.token = this.token;
                message.commonRequest.sid = this.getSid(command);
                this.session.write(message).await();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        private int getSid(UserCommand command) {
            int sid = this.counter.incrementAndGet();
            if (command != null) {
                this.sidMap.put(command.getClass(), sid);
            }
            return sid;
        }

        public void addResponseSid(int sid) {
            this.responseSids.add(sid);
        }

        public void removeResponseSid(int sid) {
            this.responseSids.remove(sid);
        }

        public boolean hasSid(UserCommand command) {
            return !this.sidMap.get(command.getClass()).isEmpty();
        }

        public void removeSid(int sid) {
            Class<? extends UserCommand> clazz = this.sidMap.asMap()
                    .entrySet().stream()
                    .filter(sidList -> sidList.getValue().contains(sid))
                    .map(Map.Entry::getKey)
                    .findAny().orElse(null);
            if (clazz != null) {
                this.sidMap.remove(clazz, sid);
            }
        }

        public void removeSid(UserCommand command) {
            this.sidMap.removeAll(command.getClass());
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
}
