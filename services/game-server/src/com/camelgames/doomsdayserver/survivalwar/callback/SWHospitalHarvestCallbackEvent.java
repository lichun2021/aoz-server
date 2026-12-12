package com.camelgames.doomsdayserver.survivalwar.callback;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWHospitalHarvest;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWHospitalHarvest;
import com.camelgames.doomsdayserver.service.LoggerService;

public class SWHospitalHarvestCallbackEvent extends SWCallbackEvent {
    public static Class<RPCSWHospitalHarvest.Response> clazz = RPCSWHospitalHarvest.Response.class;

    private RPCSWHospitalHarvest.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSWHospitalHarvest.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCSWHospitalHarvest-res:" + response);
        if (this.response.success) {
            this.sendUpdateUserMsg(this.response.userId, this.response.userData, this.response.sid);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }
}
