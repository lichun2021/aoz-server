package com.camelgames.crosskingdomwarserver.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomServerConfig;
import com.camelgames.messages.internalrpc.BaseRequestMessage;
import com.camelgames.messages.internalrpc.BaseResponseMessage;
import com.camelgames.messages.internalrpc.RPCSSOCheckServer;
import com.camelgames.messages.view.ViewServerInfo;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;

public class ServerService {

    public static ServerService instance = new ServerService();
    private Map<Integer, ViewServerInfo> servers = new HashMap<Integer, ViewServerInfo>();

    private <T extends BaseResponseMessage> T callSSO(BaseRequestMessage request, Class<T> responseClass) {
        T result = GameUtility.call(ConstantConfig.sso_server_url, request, responseClass);
        return result;
    }

    public void checkServer() {
        RPCSSOCheckServer.Request request = new RPCSSOCheckServer.Request();
        request.serverId = 2;
        request.url = ConstantConfig.server_url;
        RPCSSOCheckServer.Response response = callSSO(request, RPCSSOCheckServer.Response.class);
        // 如果servers为空代表有错误
        setServers(response.servers);

        // 检查当前battleServer是否合法
        JdbcDBTool tool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
        List<CrossKingdomServerConfig> confList = tool.queryList("select * from " + CrossKingdomServerConfig.EntryTableName, CrossKingdomServerConfig.class, new Object[0]);
        boolean isServerOk = false;
        for (CrossKingdomServerConfig conf : confList) {
            if (conf.getId() == ConstantConfig.server_id) {
                isServerOk = isUrlEquals(conf.getExtranetIp(), conf.getExtranetTcpPort(), ConstantConfig.server_url) || isUrlEquals(conf.getIntranetIp(), conf.getIntranetPort(),
                        ConstantConfig.server_url);
                break;
            }
        }

        Assertion.isTrue(isServerOk, "check battleServer error serverId:%s,url:%s", ConstantConfig.server_id, ConstantConfig.server_url);
    }

    private boolean isUrlEquals(String url1, int port, String url2) {
        if (StringUtils.isBlank(url1) || StringUtils.isBlank(url2)) {
            return false;
        }
        return StringUtils.equals(url1 + ":" + port, url2);
    }

    public ViewServerInfo getServerInfo(int serverId) {
        return servers.get(serverId);
    }

    public List<ViewServerInfo> getAllServers() {
        List<ViewServerInfo> retList = new ArrayList<ViewServerInfo>();
        for (Integer serverId : servers.keySet()) {
            ViewServerInfo source = servers.get(serverId);
            ViewServerInfo newServer = new ViewServerInfo();
            newServer.serverId = serverId;
            newServer.internalIp = source.internalIp;
            newServer.ip = source.ip;
            newServer.httpPort = source.httpPort;
            newServer.status = source.status;
            retList.add(newServer);
        }
        return retList;
    }

    private void setServers(List<ViewServerInfo> responseServers) {
        if (responseServers != null && responseServers.size() > 0) {
            Map<Integer, ViewServerInfo> serverMap = new HashMap<Integer, ViewServerInfo>();
            for (ViewServerInfo server : responseServers) {
                serverMap.put(server.serverId, server);
            }
            this.servers = serverMap;
        }
    }

}
