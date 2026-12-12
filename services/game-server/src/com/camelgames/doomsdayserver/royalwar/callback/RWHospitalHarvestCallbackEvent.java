package com.camelgames.doomsdayserver.royalwar.callback;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWHospitalHarvest;
import com.camelgames.doomsdayserver.service.LoggerService;

public class RWHospitalHarvestCallbackEvent extends RWCallbackEvent {
    public static Class<RPCRWHospitalHarvest.Response> clazz = RPCRWHospitalHarvest.Response.class;

    private RPCRWHospitalHarvest.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCRWHospitalHarvest.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCRWHospitalHarvest-res:" + response);
        if (this.response.success) {
            this.sendUpdateUserMsg(this.response.userId, this.response.userData, this.response.sid);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }
}
