package com.camelgames.doomsdayserver.cross.client.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCHarvestAlliHospital;
import com.camelgames.doomsdayserver.service.AlliBattleService;

public class HarvestAlliHospitalCallback extends CrossCallbackEvent {

    public static Class<RPCHarvestAlliHospital.Response> clazz = RPCHarvestAlliHospital.Response.class;

    private RPCHarvestAlliHospital.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCHarvestAlliHospital.Response) message;
    }

    @Override
    public void exec() {
        AlliBattleService.instance.tryPushAlliBattleUserData(this.response.userId);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.userId;
    }

}
