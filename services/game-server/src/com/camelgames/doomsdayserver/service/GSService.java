package com.camelgames.doomsdayserver.service;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.cross.AlliBattleDataManager;
import com.camelgames.doomsdayserver.cross.bean.CrossServerConfig;
import com.camelgames.doomsdayserver.cross.client.CrossGSMessagePackCodecFactory;
import com.camelgames.doomsdayserver.cross.client.CrossServerConnectorList;
import com.camelgames.doomsdayserver.cross.client.CrossServerProxy;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionStarManager;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarDataManager;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionStar;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ForwardableRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.RPCCrossForward;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.gs.RPCGSAddInvitee;
import com.camelgames.doomsdayserver.messagepack.messages.gs.RPCGSInviteeLevelUp;
import com.camelgames.doomsdayserver.messagepack.messages.gs.RPCGSInviteePaySuccess;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGetBindEmailCnt;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCTransferServer;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCVoidResponse;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewServerMapData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewStarMapData;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWar;
import com.camelgames.messages.view.ViewServerInfo;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.ServerUtility;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class GSService {
    public static final int SERVER_STATUS_HOT = 0; // 火爆
    public static final int SERVER_STATUS_OK = 1; // 正常
    public static final int SERVER_STATUS_MAINTAIN = -1; // 维护中
    public static final int SERVER_STATUS_HIDDEN = 2; // 备用
    public static final int SERVER_STATUS_AUDIT = 3;
    public static GSService instance;
    Map<Integer, ViewServerInfo> servers = new LinkedHashMap<Integer, ViewServerInfo>();
    Map<Integer, ViewServerInfo> allServers = new LinkedHashMap<Integer, ViewServerInfo>();

    public GSService() {
        instance = this;
    }

    public synchronized void updateServer(ViewServerInfo server) {
        this.servers.put(server.serverId, server);
    }

    public void setServers(List<ViewServerInfo> servers) {
        if (servers != null) {
            Map<Integer, ViewServerInfo> serverMap = new LinkedHashMap<Integer, ViewServerInfo>();
            Map<Integer, ViewServerInfo> allServerMap = new LinkedHashMap<Integer, ViewServerInfo>();
            for (ViewServerInfo server : servers) {
                allServerMap.put(server.serverId, server);
                if (server.mergeServerId == 0) {
                    serverMap.put(server.serverId, server);
                }
            }
            this.servers = serverMap;
            this.allServers = allServerMap;
        }
    }

    public ViewServerInfo getServerInfo(int serverId) {
        return servers.get(serverId);
    }

    public ViewServerInfo findAllianceServer(long allianceId) {
        return SSOService.instance.findAllianceServer(allianceId);
    }

    public <T extends ResponseMessage> T tryForwardRequestByUserId(long userId, ForwardableRequestMessage request, Class<T> responseClass) {
        ViewServerInfo serverInfo = SSOService.instance.findUserServer(userId);
        return tryForwardRequest(serverInfo.serverId, request, responseClass);
    }

    public <T extends ResponseMessage> T tryForwardRequest(int serverId, ForwardableRequestMessage request, Class<T> responseClass) {
        ViewServerInfo serverInfo = servers.get(serverId);
        request.fromServerId = ConstantConfig.server_id;
        Assertion.notNull(serverInfo, RPCErrorType.ErrorCloseServer, "tryForwardRequest error fromServerId : %d serverID: %d",request.fromServerId,request.serverId);
        request.serverId = serverInfo.serverId;

        try {
            return ServerUtility.call(serverInfo.getInternalHttpUrl(), request, responseClass);
        } catch (Exception e) {
            throw RPCExceptions.error(RPCErrorType.ErrorAllianceBattleServerMaintain, "forward request failed, server %d error %d ", serverInfo.serverId,
                    e.getMessage());
        }

    }

    public <T extends AlliBattleResponseMessage> T tryAlliBattleRequest(int serverId, AlliBattleRequestMessage request, Class<T> responseClass) {
        boolean forwardRequest = request.fromServerId != null;
        if (forwardRequest) {
            throw RPCExceptions.unknow();
        }
        request.fromServerId = ConstantConfig.server_id;
        int normalCrossServerId = AlliBattleDataManager.instance.getNormalCrossServerId();
        CrossServerConfig conf = AlliBattleDataManager.instance.getNormalCrossServer(normalCrossServerId);
        return ServerUtility.call(conf.getHttpUrl(), request, responseClass);
    }

    public void transfer(long userId, int serverId, String userDataStr) {
        ViewServerInfo serverInfo = servers.get(serverId);
        RPCTransferServer.Request request = new RPCTransferServer.Request();
        request.dataStr = userDataStr;
        request.fromServerId = serverId;
        request.sourceServerId = ConstantConfig.server_id;
        request.sourceUserId = userId;
        RPCVoidResponse response = ServerUtility.call(serverInfo.getInternalHttpUrl(), request, RPCVoidResponse.class);
        Assertion.isTrue(response.success, "call server to transfer user failed, user %d server %d", userId, serverId);
    }

    public void inviteSuccess(long inviterId, long inviteeId, String deviceId, int serverId) {
        RPCGSAddInvitee.Request request = new RPCGSAddInvitee.Request();
        request.inviter = inviterId;
        request.invitee = inviteeId;
        request.deviceId = deviceId;
        ViewServerInfo serverInfo = servers.get(serverId);
        RPCVoidResponse response = ServerUtility.call(serverInfo.getInternalHttpUrl(), request, RPCVoidResponse.class);
        Assertion.isTrue(response.success, RPCErrorType.ErrorDataError, "call server to invite Success failed, inviterId %d inviteeId %d server %d", inviterId,
                inviteeId, serverId);
    }

    public List<ViewServerMapData> getServerMapDataList() {
        List<ViewServerMapData> ret = new ArrayList<ViewServerMapData>();
        for (ViewServerInfo serverInfo : allServers.values()) {
            if (serverCanShowInMap(serverInfo.serverId)) {
                ViewServerMapData item = new ViewServerMapData();
                if (serverInfo.mergeServerId > 0) {
                    item.kingName = "(#" + serverInfo.serverId + ")";
                    item.mergeServerId = serverInfo.mergeServerId;
                } else {
                    item.serverId = serverInfo.serverId;
                    item.kingdomIcon = serverInfo.kingdomIcon;
                    if (serverInfo.kingdomName != null && !serverInfo.kingdomName.equals("")) {
                        item.kingdomName = serverInfo.kingdomName + "(#" + serverInfo.serverId + ")";
                    } else {
                        item.kingdomName = "(#" + serverInfo.serverId + ")";
                    }
                    if (serverInfo.kingName != null) {
                        item.kingName = serverInfo.kingName;
                    }
                    item.kingdomQueen = serverInfo.queen;
                    item.flagIcon = serverInfo.flagIcon;
                    boolean isTaiqiServer = serverInfo.groupId == 2 || serverInfo.groupId == 3;
                    item.channelType = isTaiqiServer ? 1 : 0;
                    if (serverInfo.groupId == 1) {
                        item.cnServerId = serverInfo.cnServerId;
                    }
                    if (serverInfo.occupiedServer != null && serverInfo.occupiedServer > 0) {
                        item.occupiedServer = serverInfo.occupiedServer;
                        ViewServerInfo occupiedServer = allServers.get(serverInfo.occupiedServer);
                        if (occupiedServer != null) {
                            if (occupiedServer.kingName != null) {
                                item.kingName = occupiedServer.kingName;
                                item.kingdomIcon = occupiedServer.kingdomIcon;
                                item.kingdomQueen = occupiedServer.queen;
                                item.flagIcon = occupiedServer.flagIcon;
                            }
                        }
                    }
                    
                    int starId = ExpeditionStarManager.getStarId(serverInfo.serverId);
                    ExpeditionStar star = ExpeditionWarDataManager.instance.findStar(starId);
                    if (star != null && star.getTop16().contains(serverInfo.serverId)) {
                        item.starRank = star.getTop16().indexOf(serverInfo.serverId) + 1;
                    }
                }
                ret.add(item);
            }
        }
        return ret;
    }

    public void levelUpInvitee(long invitor, ViewUserSimple userView, int level, int serverId) {
        RPCGSInviteeLevelUp.Request request = new RPCGSInviteeLevelUp.Request();
        request.inviter = invitor;
        request.invitee = userView;
        request.level = level;
        ViewServerInfo serverInfo = servers.get(serverId);
        ServerUtility.call(serverInfo.getInternalHttpUrl(), request, RPCVoidResponse.class);
    }

    public void InviteePaymentSuccess(long invitor, ViewUserSimple inviteeView, int mojo, int serverId) {
        RPCGSInviteePaySuccess.Request request = new RPCGSInviteePaySuccess.Request();
        request.inviter = invitor;
        request.invitee = inviteeView;
        request.mojo = mojo;
        ViewServerInfo serverInfo = servers.get(serverId);
        ServerUtility.call(serverInfo.getInternalHttpUrl(), request, RPCVoidResponse.class);
    }

    public boolean serverIsValid(int serverId) {
        ViewServerInfo serverInfo = servers.get(serverId);
        if (serverInfo == null) {
            return true;
        }
        return serverInfo.status == SERVER_STATUS_OK || serverInfo.status == SERVER_STATUS_HOT;
    }

    public boolean serverCanShowInMap(int serverId) {
        ViewServerInfo serverInfo = allServers.get(serverId);
        if (serverInfo == null) {
            return true;
        }
        return serverInfo.status == SERVER_STATUS_OK || serverInfo.status == SERVER_STATUS_HOT || serverInfo.status == SERVER_STATUS_MAINTAIN;
    }

    public int getServerStatus(int serverId) {
        ViewServerInfo serverInfo = servers.get(serverId);
        if (serverInfo == null) {
            return SERVER_STATUS_OK;
        } else {
            return serverInfo.status;
        }
    }

    public int getCNServerId(int serverId) {
        ViewServerInfo serverInfo = servers.get(serverId);
        return serverInfo != null && serverInfo.cnServerId != null ? serverInfo.cnServerId : 0;
    }

    public boolean isCNGroup(int serverId) {
        return getGroup(serverId) > 0;
    }

    public boolean isCNAuditServer(int serverId) {
        return isCNGroup(serverId) && getCNServerId(serverId) == 0;
    }

    public int getGroup(int serverId) {
        ViewServerInfo serverInfo = servers.get(serverId);
        if (serverInfo == null) {
            return 0;
        } else {
            return serverInfo.groupId;
        }
    }

    public int getBundleGroup(int serverId) {
        ViewServerInfo serverInfo = servers.get(serverId);
        if (serverInfo == null) {
            return -1;
        } else {
            return serverInfo.bundleGroup;
        }
    }

    public boolean sendCrossRequest(CrossRequestMessage message) {
        Integer serverId = message.toServerId;
        if (message.userId != null) {
            UserInfo user = AccountService.instance.getUserInfo(message.userId);
            Assertion.isFalse(message instanceof RPCCrossForward.Request && user.getFromServerId() == message.toServerId, "may loop cross request, message %s", message.toString());
        }
        Assertion.isTrue(servers.containsKey(serverId), "illegal cross request %s, server id not exist", message.toServerId);
        CrossServerProxy.instance.createConnection(getCrossServerConfig(serverId), new CrossGSMessagePackCodecFactory(), "GSService");
        return CrossServerProxy.instance.sendMessage(message);
    }

    public boolean isBattleSvrMerged(int serverId) {
        return !servers.containsKey(serverId);
    }

    public boolean isBattleSvrMerged(List<Integer> serverIds) {
        for (int serverId : serverIds) {
            if (!servers.containsKey(serverId))
                return true;
        }
        return false;
    }

    private CrossServerConfig getCrossServerConfig(int serverId) {
        ViewServerInfo serverInfo = servers.get(serverId);
        CrossServerConfig serverConfig = new CrossServerConfig();
        serverConfig.setId(serverId);
        serverConfig.setIntranetIp(serverInfo.internalIp);
        serverConfig.setIntranetPort(serverInfo.tcpPort);
        return serverConfig;
    }

    public void releaseUnusedCrossServerConnector() {
        long disconnectTime = 120 * Time.Second;
        SpaceWar war = SpaceWarService.instance.getCurrentWar();

        for (int serverId : servers.keySet()) {
            CrossServerConnectorList connList = CrossServerProxy.instance.getConnectorList(serverId);
            if (connList != null) {
                List<Integer> connectorIds = Lists.newArrayList(connList.getConnectorMap().keySet());
                for (int connectorId : connectorIds) {
                    if (war != null && war.isFight() && war.getBattleServerList().contains(serverId)) {
                        disconnectTime = 15 * Time.Minute;
                    }
                    long lastRequestTime = CrossServerProxy.instance.getGameServerLastRequestTime(serverId, connectorId);
                    if (lastRequestTime < Time.nowLong() - disconnectTime) {
                        CrossServerProxy.instance.closeConnection(serverId, connectorId);
                        LoggerService.debug("close idle gs connector, server_id {} connector_id {}", serverId, connectorId);
                    }
                }
            }
        }
    }
    
    
    public ViewServerMapData getServerHornorMapData(int serverId) {
        ViewServerInfo serverInfo = allServers.get(serverId);
        if (serverInfo != null && serverCanShowInMap(serverId)) {
            ViewServerMapData item = new ViewServerMapData();
            if (serverInfo.mergeServerId > 0) {
                item.kingName = "(#" + serverInfo.serverId + ")";
                item.mergeServerId = serverInfo.mergeServerId;
            } else {
                item.serverId = serverInfo.serverId;
                item.kingdomIcon = serverInfo.kingdomIcon;
                if (serverInfo.kingdomName != null && !serverInfo.kingdomName.equals("")) {
                    item.kingdomName = serverInfo.kingdomName + "(#" + serverInfo.serverId + ")";
                } else {
                    item.kingdomName = "(#" + serverInfo.serverId + ")";
                }
                if (serverInfo.kingName != null) {
                    item.kingName = serverInfo.kingName;
                }
                item.kingdomQueen = serverInfo.queen;
                item.flagIcon = serverInfo.flagIcon;
                boolean isTaiqiServer = serverInfo.groupId == 2 || serverInfo.groupId == 3;
                item.channelType = isTaiqiServer ? 1 : 0;
                if (serverInfo.occupiedServer != null && serverInfo.occupiedServer > 0) {
                    item.occupiedServer = serverInfo.occupiedServer;
                    ViewServerInfo occupiedServer = allServers.get(serverInfo.occupiedServer);
                    if (occupiedServer != null) {
                        if (occupiedServer.kingName != null) {
                            item.kingName = occupiedServer.kingName;
                            item.kingdomIcon = occupiedServer.kingdomIcon;
                            item.kingdomQueen = occupiedServer.queen;
                            item.flagIcon = occupiedServer.flagIcon;
                        }
                    }
                }
            }
            return item;
        }
        return null;
    }

    public int getBindEmailCnt(long userId, int serverId, String emailAddr) {
        ViewServerInfo serverInfo = servers.get(serverId);
        RPCGetBindEmailCnt.Request request = new RPCGetBindEmailCnt.Request();
        request.fromServerId = serverId;
        request.emailAddr = emailAddr;
        RPCGetBindEmailCnt.Response response = ServerUtility.call(serverInfo.getInternalHttpUrl(), request, RPCGetBindEmailCnt.Response.class);
        return response.count;
    }

    public List<ViewStarMapData> getStarMapDataList(UserInfo user) {
        Map<Integer, ViewStarMapData> starMap = Maps.newHashMap();
        for (ViewServerInfo serverInfo : allServers.values()) {
            if (serverCanShowInMap(serverInfo.serverId)) {
                int starId = ExpeditionStarManager.getStarId(serverInfo.serverId);
                ExpeditionStar star = ExpeditionWarDataManager.instance.findStar(starId);
                if (star == null) {
                    continue;
                }
                ViewStarMapData view = starMap.get(starId);
                if (view == null) {
                    view = new ViewStarMapData();
                    view.starId = starId;
                    view.starName = star.getStarName();
                    view.starKing = false;
                    if (star.getWinUser() != null) {
                        view.starWinner = star.getWinUser();
                        if (star.getWinServer() == user.getFromServerId() && KingdomService.instance.isCurrentKing(user.getId()) && Strings.isNullOrEmpty(star.getStarName())) {
                            view.starKing = true;
                        }
                        view.realmServerId = star.getWinServer();
                    }
                    starMap.put(starId, view);
                }
            }
        }
        List<ViewStarMapData> ret = new ArrayList<ViewStarMapData>();
        ret.addAll(starMap.values());
        Collections.sort(ret, new Comparator<ViewStarMapData>() {
            @Override
            public int compare(ViewStarMapData s1, ViewStarMapData s2) {
                return Integer.compare(s1.starId, s2.starId);
            }
        });
        return ret;
    }
}
