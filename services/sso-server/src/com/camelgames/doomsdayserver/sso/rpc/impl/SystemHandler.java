package com.camelgames.doomsdayserver.sso.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.bean.BundleConfig;
import com.camelgames.doomsdayserver.sso.ConstantConfig;
import com.camelgames.doomsdayserver.sso.Time;
import com.camelgames.doomsdayserver.sso.bean.HostInfo;
import com.camelgames.doomsdayserver.sso.bean.ServerInfo;
import com.camelgames.doomsdayserver.sso.bean.UserAccount;
import com.camelgames.doomsdayserver.sso.messagepack.messages.rpc.RPCSSOGetIP;
import com.camelgames.doomsdayserver.sso.messagepack.messages.rpc.RPCSSOGetUserInfoBase;
import com.camelgames.doomsdayserver.sso.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.sso.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.sso.rpc.RequestContext;
import com.camelgames.doomsdayserver.sso.service.AccountService;
import com.camelgames.doomsdayserver.sso.service.BundleService;
import com.camelgames.doomsdayserver.sso.service.GeoIp;
import com.camelgames.doomsdayserver.sso.service.ServerManager;
import com.camelgames.doomsdayserver.sso.service.SystemConfigService;
import com.camelgames.doomsdayserver.sso.service.WhitelistService;
import com.camelgames.doomsdayserver.sso.service.proxy.ProxyManager;
import com.camelgames.messages.internalrpc.RPCLabeGetServersFromSsoServer;
import com.camelgames.messages.internalrpc.RPCSSOChangeServerKingInfo;
import com.camelgames.messages.internalrpc.RPCSSOCheckServer;
import com.camelgames.messages.internalrpc.RPCSSOCheckServerStatus;
import com.camelgames.messages.internalrpc.RPCSSOCheckUserIdCardStatus;
import com.camelgames.messages.internalrpc.RPCSSOExchangeAccount;
import com.camelgames.messages.internalrpc.RPCSSOGetServers;
import com.camelgames.messages.internalrpc.RPCSSOGetSuggestServer;
import com.camelgames.messages.internalrpc.RPCSSOModifyTaiqiUser;
import com.camelgames.messages.internalrpc.RPCSSOReload;
import com.camelgames.messages.internalrpc.RPCSSOReloadBundleResource;
import com.camelgames.messages.internalrpc.RPCSSOTransferServer;
import com.camelgames.messages.view.ViewServerInfo;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.LoggerService;
import com.google.common.collect.Lists;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

@RPCAnnotation
public class SystemHandler {
    @RPCMethodAnnotation
    public void reloadHost(RequestContext context, RPCSSOReload.Request request) throws Exception {
        ServerManager.instance.load();
        WhitelistService.instance.load();
    }

    @RPCMethodAnnotation
    public RPCSSOCheckServer.Response checkServer(RequestContext context, RPCSSOCheckServer.Request request) {
        ServerInfo serverInfo = ServerManager.instance.getServerInfo(request.serverId);
        HostInfo hostInfo = serverInfo.getHostInfo();
        hostInfo.restoreLife();
        RPCSSOCheckServer.Response response = new RPCSSOCheckServer.Response();
        response.ok = StringUtils.equals(hostInfo.getServerUrl(), request.url);
        response.servers = ServerManager.instance.getViewServerInfoList(request.serverId);
        response.bundles = BundleService.instance.getBundleMessageList(request.serverId);
        response.whiteList = WhitelistService.instance.getWhiteList();
        response.shieldTime = SystemConfigService.instance.getMaintenanceShieldTime();
        response.shieldTimeLastUpdateTime = SystemConfigService.instance.getMaintenanceShieldUpdateTime();
        return response;
    }

    @RPCMethodAnnotation
    public RPCSSOGetServers.Response getServers(RequestContext context, RPCSSOGetServers.Request request) {
        RPCSSOGetServers.Response response = new RPCSSOGetServers.Response();
        List<ViewServerInfo> serverViews = new ArrayList<ViewServerInfo>();
        for (ServerInfo s : ServerManager.instance.getAllServer()) {
           if(request.serverIds==null || request.serverIds.size()==0 || request.serverIds.contains(s.getId())){
            ViewServerInfo view = s.getView();
            view.ip = null;
            serverViews.add(view);
           }
        }
        response.servers = serverViews;
        return response;
    }

    @RPCMethodAnnotation
    public void upResourceVersion(RequestContext context, RPCSSOReloadBundleResource.Request request) {
        if (request.bundleId > 0 && request.upValue > 0) {
            BundleConfig conf = BundleService.instance.getBundleConfig(request.bundleId);
            if (conf != null) {
                conf.setBundleVersion(conf.getBundleVersion() + request.upValue);
                LoggerService.debug("up bundle resource version from {} to {}", conf.getBundleVersion() - request.upValue, conf.getBundleVersion());
                BundleService.instance.updateBundleConfig(conf);
            }
        }
        BundleService.instance.reloadBundleConfig();
    }

    @RPCMethodAnnotation
    public RPCSSOCheckServerStatus.Response checkServerStatus(RequestContext content, RPCSSOCheckServerStatus.Request request) {
        JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
        boolean ok = dbTool.checkHeal();
        RPCSSOCheckServerStatus.Response response = new RPCSSOCheckServerStatus.Response();
        response.statusOK = ok;
        List<ServerInfo> serverList = ServerManager.instance.getAllServer();
        List<Integer> errorList = new ArrayList<Integer>();
        for (ServerInfo server : serverList) {
            if ((server.getStatus() == ServerInfo.STATUS_OK || server.getStatus() == ServerInfo.STATUS_AUDIT) && !server.isHostValid()) {
                errorList.add(server.getId());
            }
        }
        response.serversOk = true;
        if (errorList.size() > 0) {
            response.serversOk = false;
            response.errorServers = JsonUtils.toString(errorList);
        }
        response.errorProxys = ProxyManager.instance.getErrorProxysInfo();
        if (response.errorProxys.size() > 0) {
            response.serversOk = false;
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCSSOTransferServer.Response transferServer(RequestContext context, RPCSSOTransferServer.Request request) {
        JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
        dbTool.getJdbcTemplate().update("update user_account set server_id = ? where id = ?", new Object[] { request.toServerId, request.userId });

        UserAccount user = AccountService.instance.getUserAccount(request.userId);
        String ip = user.getRegisterIp();
        if (request.ip != null) {
            ip = request.ip;
        }
        String ipCountry = GeoIp.instance.getCountryCode(ip);
        if (ipCountry == null) {
            ipCountry = "UNKNOWN";
        }
        dbTool.getJdbcTemplate().update("INSERT INTO transfer_log (user_id, from_server, to_server, transfer_time, register_country_code, register_ip, " +
                "country_code, ip, device_id, city_level, channel) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)", new Object[] { request.userId, request.fromServerId,
                request.toServerId, Time.nowLong(), user.getRegisterIpCountry(), user.getRegisterIp(), ipCountry, ip, user.getLoginDeviceId(), user.getCityLevel(),
                user.getChannel() });

        ServerInfo serverInfo = ServerManager.instance.getServerInfo(request.toServerId);
        if (!serverInfo.isOK()) {
            int dbStatus = ServerManager.instance.getServerStatusFromDB(request.toServerId);
            Assertion.isTrue(dbStatus == ServerInfo.STATUS_OK, RPCErrorType.ErrorDataError, "transfer server failed, target server %d is not in ok status, ",
                    request.toServerId);
        }
        return new RPCSSOTransferServer.Response();
    }

    @RPCMethodAnnotation
    public RPCSSOChangeServerKingInfo.Response changeServerKing(RequestContext context, RPCSSOChangeServerKingInfo.Request request) {
        boolean status = ServerManager.instance.updateKingInfo(request.serverId, request.kingName, request.kingdomName, request.flagIcon, request.kingdomIcon, request.kingdomQueen,
                request.occupiedServer);
        RPCSSOChangeServerKingInfo.Response response = new RPCSSOChangeServerKingInfo.Response();
        if (status) {
            response.serverInfo = ServerManager.instance.getServerInfo(request.serverId).getView();
        }
        return response;
    }

    @RPCMethodAnnotation
    public void exchangeAuth(RequestContext context, RPCSSOExchangeAccount.Request request) {
        AccountService.instance.exchangeAuth(request.id, request.id2);
    }

    @RPCMethodAnnotation
    public void modifyTaiqiUser(RequestContext context, RPCSSOModifyTaiqiUser.Request request) {
        if (StringUtils.equalsIgnoreCase(request.type, "remove")) {
            AccountService.instance.removeTaiqiUser(request.taiqiId, request.id);
        } else if (StringUtils.equalsIgnoreCase(request.type, "create")) {
            AccountService.instance.createTaiqiUser(request.id, request.taiqiId);
        } else if (StringUtils.equalsIgnoreCase(request.type, "exchange")) {
            AccountService.instance.exchangeTaiqiUser(request.id, request.id2);
        }
    }

    @RPCMethodAnnotation
    public RPCSSOGetSuggestServer.Response checkServerStatus(RequestContext content, RPCSSOGetSuggestServer.Request request) {
        List<ServerInfo> serverInfos = ServerManager.instance.getSuggestServerList(request.channel, null, request.version, request.countryCode, ServerInfo.STATUS_OK);
        RPCSSOGetSuggestServer.Response response = new RPCSSOGetSuggestServer.Response();
        List<ViewServerInfo> viewList = new ArrayList<ViewServerInfo>();
        for (ServerInfo info : serverInfos) {
            viewList.add(info.getView());
        }
        response.servers = viewList;
        return response;
    }

    @RPCMethodAnnotation
    public RPCSSOCheckUserIdCardStatus.Response checkIdCardStatus(RequestContext content, RPCSSOCheckUserIdCardStatus.Request request) {
        RPCSSOCheckUserIdCardStatus.Response response = new RPCSSOCheckUserIdCardStatus.Response();
        if(AccountService.idcardOnline.isAlert()) {
            response.isAlert = true;           
        }   
        response.status = AccountService.idcardOnline.getAlertString();
        return response;
    }

    @RPCMethodAnnotation
    public RPCLabeGetServersFromSsoServer.Response queryServerInfoForLaba(RequestContext content, RPCLabeGetServersFromSsoServer.Request request) {
        RPCLabeGetServersFromSsoServer.Response response = new RPCLabeGetServersFromSsoServer.Response();

        List<ServerInfo> serverInfos = ServerManager.instance.getAllServer();
        List<ViewServerInfo> viewServerInfos = Lists.newArrayList();
        for (ServerInfo s : serverInfos) {
            if (s.getStatus() == 1) {
                viewServerInfos.add(s.getView());
            }
        }
        response.servers = viewServerInfos;
        response.ok = true;
        return response;
    }
    
    @RPCMethodAnnotation(auth = false)
    public RPCSSOGetIP.Response ssoGetIp(RequestContext context, RPCSSOGetIP.Request request) {
        RPCSSOGetIP.Response resp = new RPCSSOGetIP.Response();
        Enumeration<String> names = context.getHttpRequest().getHeaderNames();
        while(names.hasMoreElements()) {
            String name = names.nextElement();
            resp.headers.add(name + ":" + context.getHttpRequest().getHeader(name));
        }
        resp.ip = context.getIp();
        return resp;
    }

    @RPCMethodAnnotation
    public RPCSSOGetUserInfoBase.Response getUserInfo(RequestContext context, RPCSSOGetUserInfoBase.Request request) {
        RPCSSOGetUserInfoBase.Response response = new RPCSSOGetUserInfoBase.Response();
        if(StringUtils.isEmpty(request.userId) && !StringUtils.isNumeric(request.userId)) {
            return response;
        }
        UserAccount user = AccountService.instance.getUserAccount(Long.parseLong(request.userId));
        response.serverId = String.valueOf(user.getServerId());
        response.userId = String.valueOf(user.getId());
        response.countryCode = user.getCountryCode();
        response.name = user.getName();
        response.channel = user.getChannel();
        response.language = ConstantConfig.getUserLanguage(user.getLanguage());
        response.systemIcon = user.getSystemIcon();
        response.customIcon = user.getCustomIcon();
        response.downloadIconHttpUrl = ConstantConfig.downloadIconHttpUrl;
        response.cityLevel = user.getCityLevel() + 1;
        ServerInfo server = ServerManager.instance.getServerInfo(user.getServerId());
        if (server != null) {
            response.serverUrl = server.getHostInfo().getIp() + ":" + server.getHostInfo().getHttpPort();
            response.internalServerUrl = server.getHostInfo().getInternalIp() + ":" + server.getHostInfo().getHttpPort();
            response.status = server.getStatus();
        }
        response.registerCountry = user.getRegisterIpCountry();
        response.serverType = AccountService.instance.getUserServerGroup(user);

        return response;
    }
    
    // @RPCMethodAnnotation
    // public RPCSSOChannelServerMaping.Response
    // checkChannelServerMapping(RequestContext content,
    // RPCSSOChannelServerMaping.Request request) {
    // String[] channels = request.channels.split(",");
    // String[] versions = request.versions.split(",");
    // List<ViewChannelServerMapping> mappinglist = new
    // ArrayList<ViewChannelServerMapping>();
    // for (String channel : channels) {
    // for (String version : versions) {
    // ServerInfo serverInfo = ServerManager.instance.getSuggestServer(channel,
    // version, ServerInfo.STATUS_OK);
    // BundleConfig bundleConf = BundleService.instance.getBundleConfig(channel,
    // version, serverInfo.getId());
    // if (bundleConf == null) {
    // bundleConf = BundleService.instance.getBundleConfig(channel, version);
    // }
    // ViewChannelServerMapping map = new ViewChannelServerMapping();
    // map.bundle_id = bundleConf.getId();
    // map.bundle_url = bundleConf.getBundleUrl();
    // map.channel = channel;
    // map.version = version;
    // map.suggest_id = serverInfo.getId();
    // map.suggest_server = serverInfo.getHostInfo().getServerUrl();
    // mappinglist.add(map);
    // }
    // }
    // RPCSSOChannelServerMaping.Response response = new
    // RPCSSOChannelServerMaping.Response();
    // response.maping = mappinglist;
    //
    // return response;
    // }
}
