package com.camelgames.doomsdayserver.sso.service;

import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.sso.bean.HostInfo;
import com.camelgames.doomsdayserver.sso.bean.ServerInfo;
import com.camelgames.messages.internalrpc.RPCSyncHostStatus;
import com.camelgames.tools.ServerUtility;

public class HostValidationTask implements Runnable {
    private HostInfo hostInfo;

    public HostValidationTask(HostInfo hostInfo) {
        this.hostInfo = hostInfo;
    }

    private boolean checkStatus() {
        RPCSyncHostStatus.Response response = null;
        try {
            RPCSyncHostStatus.Request request = new RPCSyncHostStatus.Request();
            List<ServerInfo> servers = ServerManager.instance.getAllServer();
            ServerInfo currentServer = null;
            for (ServerInfo server : servers) {
                if (StringUtils.equals(String.valueOf(server.getHostId()), hostInfo.getId())) {
                    currentServer = server;
                }
            }
            request.servers = ServerManager.instance.getViewServerInfoList(currentServer.getId());
            request.bundles = BundleService.instance.getBundleMessageList(currentServer.getId());
            request.whiteList = WhitelistService.instance.getWhiteList();
            request.errorTime = ServerManager.instance.maintaimTime;
            response = ServerUtility.call(hostInfo.getInternalUrl(), request, RPCSyncHostStatus.Response.class);
            if (response == null) {
                LoggerService.error("check host " + hostInfo.getInternalUrl() + " error,rquest:" + request.toString() + "response = null");
            } else {
                LoggerService.debug("check host " + hostInfo.getInternalUrl() + " success");
            }

            return true;
        } catch (Exception e) {
            LoggerService.error("check host " + hostInfo.getInternalUrl() + " response " + response + ", " + e.getMessage());
            return false;
        }
    }

    @Override
    public void run() {
        if (!checkStatus()) {
            hostInfo.decLife();
        } else {
            hostInfo.restoreLife();
        }
    }

}
