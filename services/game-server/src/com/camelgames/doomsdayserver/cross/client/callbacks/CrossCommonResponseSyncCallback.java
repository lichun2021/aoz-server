package com.camelgames.doomsdayserver.cross.client.callbacks;

import java.util.Map.Entry;

import com.camelgames.doomsdayserver.messagepack.messages.ByteArrayResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.RPCCrossCommonResponseSync;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;

/**
 * 废弃,功能移动到CrossForwardOptimize
 */
@Deprecated
public class CrossCommonResponseSyncCallback extends CrossCallbackEvent {

    public static Class<RPCCrossCommonResponseSync.Response> clazz = RPCCrossCommonResponseSync.Response.class;

    private RPCCrossCommonResponseSync.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCCrossCommonResponseSync.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.error("deprecated method invoke CrossCommonResponseSyncCallback");
        for (Entry<String, byte[]> ent : this.response.syncDatas.entrySet()) {
            long uid = convertUserId(ent.getKey());
            ResponseMessage resp = new ByteArrayResponseMessage(ent.getValue());
            WorldMessageManager.instance.send(uid, resp);
            if (LoggerService.isTraceEnabled()) {
                LoggerService.trace("crossmsg CrossCommonResponseSync recv uniqueId:{} user:{},msg:{}", this.response.uuid, uid, resp.toString());
            }
        }
    }

    @Override
    public String getId() {
        return this.response.uuid;
    }

    public static long convertUserId(String s) {
        return Long.parseLong(s.substring(0, s.length() - 32));
    }

}
