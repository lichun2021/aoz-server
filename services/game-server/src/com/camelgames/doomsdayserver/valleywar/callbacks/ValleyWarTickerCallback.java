package com.camelgames.doomsdayserver.valleywar.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarTicker;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTicker;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.LoggerService;

public class ValleyWarTickerCallback extends ValleyWarCallbackEvent {

    public static Class<RPCValleyWarTicker.Response> clazz = RPCValleyWarTicker.Response.class;

    private RPCValleyWarTicker.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCValleyWarTicker.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCValleyWarTicker-res:" + response);
        if (this.response.success) {
            ViewTicker ticker = new ViewTicker();
            ticker.type = this.response.tickerType;
            if (this.response.str1 != null)
                ticker.value1 = this.response.str1;
            if (this.response.str2 != null)
                ticker.value2 = this.response.str2;
            if (this.response.str3 != null)
                ticker.value3 = this.response.str3;
            if (this.response.str4 != null)
                ticker.value4 = this.response.str4;
            for (long uid : this.response.tickerUserIds) {
                CommonResponse.addUpdateView(uid, ticker);
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}