package com.camelgames.doomsdayserver.race.callback;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.race.RPCAlliVsReportInfo;
import com.camelgames.doomsdayserver.service.LoggerService;

public class AlliVsReportInfoCallbackEvent extends AlliVsServerCallbackEvent {

    public static Class<RPCAlliVsReportInfo.Response> clazz = RPCAlliVsReportInfo.Response.class;

    private RPCAlliVsReportInfo.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCAlliVsReportInfo.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCAlliVsReportInfo-res:" + response);
        this.commitToSend(response);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.userId;
    }

}
