package com.camelgames.doomsdayserver.expeditionwar.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWTicker;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTicker;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomWarService;

/**
 * TODO 跨服远征
 */
public class EWTickerCallbackEvent extends EWCallbackEvent {

    public static Class<RPCEWTicker.Response> clazz = RPCEWTicker.Response.class;

    private RPCEWTicker.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCEWTicker.Response) message;
    }

    @Override
    public void exec() {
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
            KingdomWarService.instance.addTicker(ticker);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}