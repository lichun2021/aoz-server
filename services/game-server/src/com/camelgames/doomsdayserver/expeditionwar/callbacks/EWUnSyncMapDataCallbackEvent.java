package com.camelgames.doomsdayserver.expeditionwar.callbacks;

import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCVoidResponse;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWUnSyncMapData;

/**
 * TODO 跨服远征
 */
public class EWUnSyncMapDataCallbackEvent extends EWCallbackEvent {

    public static Class<RPCEWUnSyncMapData.Response> clazz = RPCEWUnSyncMapData.Response.class;

    private RPCEWUnSyncMapData.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCEWUnSyncMapData.Response) message;
    }

    @Override
    public void exec() {
        if (this.response.success) {
            RPCVoidResponse resp = new RPCVoidResponse();
            resp.setAction(RPCAction.unSyncMapData.id());
            resp.success = true;
            resp.sid = this.response.sid;
            this.commitToSend(this.response.userId, resp);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.userId;
    }

}
