package com.camelgames.doomsdayserver.legendwar.callbacks;

import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCVoidResponse;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWUnSyncMapData;
//import com.camelgames.doomsdayserver.survialwar.SurvialPressureTest;

public class LWUnSyncMapDataCallbackEvent extends LWCallbackEvent {

    public static Class<RPCLWUnSyncMapData.Response> clazz = RPCLWUnSyncMapData.Response.class;

    private RPCLWUnSyncMapData.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCLWUnSyncMapData.Response) message;
    }

    @Override
    public void exec() {
        if (this.response.success) {
            RPCVoidResponse resp = new RPCVoidResponse();
            resp.setAction(RPCAction.unSyncMapData.id());
            resp.success = true;
            resp.sid = this.response.sid;
            this.commitToSend(this.response.userId, resp);
//            SurvialPressureTest.addMsg(this.response.userId, this.response.users, "RPCLWUnSyncMapData.Response");
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.userId;
    }

}
