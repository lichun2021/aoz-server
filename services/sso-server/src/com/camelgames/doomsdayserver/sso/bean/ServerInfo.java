package com.camelgames.doomsdayserver.sso.bean;

import com.camelgames.messages.view.ViewServerInfo;

public class ServerInfo {
    public static final int STATUS_OK = 1; // 正常
    public static final int STATUS_MAINTAIN = -1; // 维护中
    public static final int STATUS_HIDDEN = 2; // 备用
    public static final int STATUS_AUDIT = 3;

    int id;
    String hostId;
    HostInfo hostInfo = null;
    String name;
    int status;
    int userCount;
    boolean suggest;
    String kingName;
    String kingdomName;
    int flagIcon;
    int kingdomIcon;
    int zoneId;
    boolean kingdomQueen;
    int groupId;
    int cnServerId;
    int occupiedServer;
    int bundleGroup;
    boolean checkBundleDownload;
    int mergerServerId;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getHostId() {
        return hostId;
    }

    public void setHostId(String hostId) {
        this.hostId = hostId;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public HostInfo getHostInfo() {
        return hostInfo;
    }

    public void setHostInfo(HostInfo hostInfo) {
        this.hostInfo = hostInfo;
    }

    public int getUserCount() {
        return userCount;
    }

    public void setUserCount(int userCount) {
        this.userCount = userCount;
    }

    public boolean isHostValid() {
        return hostInfo != null && hostInfo.isValid();
    }

    public boolean isMaintain() {
        return status == STATUS_MAINTAIN;
    }

    public boolean isAudit() {
        return status == STATUS_AUDIT;
    }

    public boolean isHidden() {
        return status == STATUS_HIDDEN;
    }

    public boolean isOK() {
        return status == STATUS_OK;
    }

    public String getKingName() {
        return kingName;
    }

    public void setKingName(String kingName) {
        this.kingName = kingName;
    }

    public String getKingdomName() {
        return kingdomName;
    }

    public void setKingdomName(String kingdomName) {
        this.kingdomName = kingdomName;
    }

    public int getFlagIcon() {
        return flagIcon;
    }

    public void setFlagIcon(int flagIcon) {
        this.flagIcon = flagIcon;
    }

    public int getKingdomIcon() {
        return kingdomIcon;
    }

    public void setKingdomIcon(int kingdomIcon) {
        this.kingdomIcon = kingdomIcon;
    }

    public int getZoneId() {
        return zoneId;
    }

    public void setZoneId(int zoneId) {
        this.zoneId = zoneId;
    }

    public boolean isKingdomQueen() {
        return kingdomQueen;
    }

    public void setKingdomQueen(boolean kingdomQueen) {
        this.kingdomQueen = kingdomQueen;
    }

    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public boolean isSuggest() {
        return suggest;
    }

    public void setSuggest(boolean suggest) {
        this.suggest = suggest;
    }

    public int getOccupiedServer() {
        return occupiedServer;
    }

    public void setOccupiedServer(int occupiedServer) {
        this.occupiedServer = occupiedServer;
    }

    public int getBundleGroup() {
        return bundleGroup;
    }

    public void setBundleGroup(int bundleGroup) {
        this.bundleGroup = bundleGroup;
    }

    public boolean isCheckBundleDownload() {
        return checkBundleDownload;
    }

    public void setCheckBundleDownload(boolean checkBundleDownload) {
        this.checkBundleDownload = checkBundleDownload;
    }

    public int getCnServerId() {
        return cnServerId;
    }

    public void setCnServerId(int cnServerId) {
        this.cnServerId = cnServerId;
    }
    
    public boolean isCNGroup() {
        return this.groupId > 0;
    }

    public ViewServerInfo getView() {
        ViewServerInfo serverInfoView = new ViewServerInfo();
        serverInfoView.serverId = id;
        serverInfoView.ip = hostInfo.getIp();
        serverInfoView.internalIp = hostInfo.getInternalIp();
        serverInfoView.tcpPort = hostInfo.getTcpPort();
        serverInfoView.httpPort = hostInfo.getHttpPort();
        serverInfoView.kingdomIcon = kingdomIcon;
        serverInfoView.kingdomName = kingdomName;
        serverInfoView.kingName = kingName;
        serverInfoView.flagIcon = flagIcon;
        serverInfoView.status = this.status;
        serverInfoView.queen = this.kingdomQueen;
        serverInfoView.groupId = this.groupId;
        serverInfoView.cnGroup = this.groupId > 0;
        if (serverInfoView.cnGroup) {
            serverInfoView.cnServerId = cnServerId;
        }
        serverInfoView.occupiedServer = this.occupiedServer;
        serverInfoView.bundleGroup = this.bundleGroup;
        serverInfoView.checkBundleDownload = this.checkBundleDownload;
        serverInfoView.mergeServerId = this.mergerServerId;
        return serverInfoView;
    }

    public int getMergerServerId() {
        return mergerServerId;
    }

    public void setMergerServerId(int mergerServerId) {
        this.mergerServerId = mergerServerId;
    }

    public boolean isMergeServer() {
        return this.mergerServerId > 0 && this.mergerServerId != this.id;
    }

    public boolean isAccept(int serverGroupId) {
        return groupId == serverGroupId;
    }

}
