package com.camelgames.iconserver.service;

import com.alibaba.fastjson.JSON;
import com.camelgames.iconserver.GameUtility;
import com.camelgames.iconserver.IconUpload;
import com.camelgames.iconserver.bean.UserIconInfo;
import com.camelgames.iconserver.messagepack.messages.internalrpc.RPCCheckUserToken;
import com.camelgames.iconserver.messagepack.messages.internalrpc.RPCGmSyncFlag;
import com.camelgames.iconserver.messagepack.messages.internalrpc.RPCGmSyncIcon;
import com.camelgames.messages.internalrpc.RPCSSOFindAllianceServerInfo;
import com.camelgames.messages.internalrpc.RPCSSOGetUserInfoFromIconServer;
import com.google.common.collect.Lists;

public class GameService {

    public static GameService instance;
    private IconUpload iconUpload;
    public GameService() {
        instance = this;
    }
    
    public IconUpload getIconUpload() {
        return iconUpload;
    }

    public void setIconUpload(IconUpload iconUpload) {
        this.iconUpload = iconUpload;
    }

    public boolean checkUserToken(long userId, String token, long alliId) {
        boolean success = true;
        String internalHttpUrl;
        if (userId != 0) {
            RPCSSOGetUserInfoFromIconServer.Response response = SSOService.instance.getUserInfo(userId);
            internalHttpUrl = response.server.getInternalHttpUrl();

        } else {
            RPCSSOFindAllianceServerInfo.Response response = SSOService.instance.getAllianceInfo(alliId);
            internalHttpUrl = response.serverInfo.getInternalHttpUrl();
        }

        RPCCheckUserToken.Request gameRequest = new RPCCheckUserToken.Request();
        gameRequest.userId = userId;
        gameRequest.token = token;
        gameRequest.allianceId = alliId;
        RPCCheckUserToken.Response r = GameUtility.call(internalHttpUrl, gameRequest, RPCCheckUserToken.Response.class);
        success = r.state;
        return success;
    }

    public boolean syncIcon(UserIconInfo iconInfo) {
        boolean success = true;
        try {
            RPCSSOGetUserInfoFromIconServer.Response response = SSOService.instance.getUserInfo(iconInfo.getUserId());

            RPCGmSyncIcon.Request gameRequest = new RPCGmSyncIcon.Request();
            gameRequest.iconList = JSON.toJSONString(Lists.newArrayList(iconInfo.toSnap()));

            GameUtility.call(response.server.getInternalHttpUrl(), gameRequest, RPCGmSyncIcon.Response.class);
        } catch (Exception exp) {
            exp.printStackTrace();
            success = false;
        }
        return success;
    }

    public boolean syncFlag(UserIconInfo iconInfo) {
        boolean success = true;
        try {
            RPCSSOFindAllianceServerInfo.Response response = SSOService.instance.getAllianceInfo(iconInfo.getUserId());

            RPCGmSyncFlag.Request gameRequest = new RPCGmSyncFlag.Request();
            gameRequest.iconList = JSON.toJSONString(Lists.newArrayList(iconInfo.toSnap()));

            GameUtility.call(response.serverInfo.getInternalHttpUrl(), gameRequest, RPCGmSyncFlag.Response.class);
        } catch (Exception exp) {
            exp.printStackTrace();
            success = false;
        }
        return success;
    }

    public boolean syncShareStr(UserIconInfo iconInfo) {
        boolean success = true;
        try {
//            RPCSSOGetUserInfoFromIconServer.Response response = SSOService.instance.getUserInfo(iconInfo.getUserId());
//
//            RPCGmSyncShareStr.Request gameRequest = new RPCGmSyncShareStr.Request();
//            gameRequest.imgUser = iconInfo.getUserId();
//            gameRequest.imageUrl = (ConstantConfig.downloadIconHttpUrl + "" + iconInfo.getId() + ".jpg").replace("\\", "");
//
//            GameUtility.call(response.server.getInternalHttpUrl(), gameRequest, RPCGmSyncShareStr.Response.class);
        } catch (Exception exp) {
            exp.printStackTrace();
            success = false;
        }
        return success;
    }

    public boolean uploadIcon(UserIconInfo iconInfo, byte[] fileUpload) {
    	return this.iconUpload.put(iconInfo, fileUpload);
    }
}
