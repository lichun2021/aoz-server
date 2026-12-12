package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.CodeDevice;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCCheckCode;
import com.camelgames.messages.internalrpc.BaseRequestMessage;
import com.camelgames.messages.internalrpc.BaseResponseMessage;

import java.util.List;

public class CheckCodeService {

    public static CheckCodeService instance;
    private GameStorageManager storageManager;
    public CheckCodeService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    private <T extends BaseResponseMessage> T callActivityServer(BaseRequestMessage request, Class<T> responseClass) {
        T result = GameUtility.call(ConstantConfig.activity_server_url, request, responseClass);
        return result;
    }

    public RPCCheckCode.Response checkCode(UserInfo user, String code) {

        RPCCheckCode.Request request = new RPCCheckCode.Request();
        request.code = code;
        request.userId = user.getId();
        request.serverId = ConstantConfig.server_id;
        request.level = CityService.instance.getCityLevel(user.getId());
        request.createTime = user.getCreateTime();
        request.channel = user.getLoginChannel();

        return callActivityServer(request, RPCCheckCode.Response.class);
    }

    public List<CodeDevice> findDevices(String code) {
        return this.storageManager.getDbTool().queryList("select * from " + CodeDevice.EntryTableName + " where gift_code=?", CodeDevice.class, new Object[] { code });
    }

    public void create(CodeDevice device) {
        this.storageManager.create(device);
    }


}
