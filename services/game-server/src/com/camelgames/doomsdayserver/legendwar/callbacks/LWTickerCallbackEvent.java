package com.camelgames.doomsdayserver.legendwar.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWTicker;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTicker;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomWarService;

public class LWTickerCallbackEvent extends LWCallbackEvent {

    public static Class<RPCLWTicker.Response> clazz = RPCLWTicker.Response.class;

    private RPCLWTicker.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCLWTicker.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("LWTickerCallbackEvent-res:" + response);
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
        String key = this.getClass().getSimpleName() + "_" + this.response.tickerType;
        if (this.response.str1 != null) {
            key = key + "_" + this.response.str1;
        }
        if (this.response.str2 != null) {
            key = key + "_" + this.response.str2;
        }
        if (this.response.str3 != null) {
            key = key + "_" + this.response.str3;
        }
        if (this.response.str4 != null) {
            key = key + "_" + this.response.str4;
        }
        return key;
    }

}