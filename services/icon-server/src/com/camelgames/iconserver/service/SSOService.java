package com.camelgames.iconserver.service;

import com.camelgames.iconserver.ConstantConfig;
import com.camelgames.iconserver.GameUtility;
import com.camelgames.messages.internalrpc.BaseRequestMessage;
import com.camelgames.messages.internalrpc.BaseResponseMessage;
import com.camelgames.messages.internalrpc.RPCSSOFindAllianceServerInfo;
import com.camelgames.messages.internalrpc.RPCSSOGetUserInfoFromIconServer;

public class SSOService {
    public static SSOService instance;

    public SSOService() {
        instance = this;
    }

    private <T extends BaseResponseMessage> T callSSO(BaseRequestMessage request, Class<T> responseClass) {
        T result = GameUtility.call(ConstantConfig.sso_server_url, request, responseClass);
        return result;
    }

    public RPCSSOGetUserInfoFromIconServer.Response getUserInfo(long userId) {
        RPCSSOGetUserInfoFromIconServer.Request request = new RPCSSOGetUserInfoFromIconServer.Request();
        request.id = userId;
        return callSSO(request, RPCSSOGetUserInfoFromIconServer.Response.class);
    }

    public RPCSSOFindAllianceServerInfo.Response getAllianceInfo(long allianceId) {
        RPCSSOFindAllianceServerInfo.Request request = new RPCSSOFindAllianceServerInfo.Request();
        request.allianceId = allianceId;
        return callSSO(request, RPCSSOFindAllianceServerInfo.Response.class);
    }

}
