package com.camelgames.doomsdayserver.survivalwar.callback;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWTicker;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTicker;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.LoggerService;

import java.util.UUID;

public class SWTickerCallback extends SWCallbackEvent {
    public static Class<RPCSWTicker.Response> clazz = RPCSWTicker.Response.class;

    private RPCSWTicker.Response response;


    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSWTicker.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCSurvialWarTicker-res:" + response);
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
            if (this.response.str5 != null)
                ticker.value5 = this.response.str5;
            if (this.response.str6 != null)
                ticker.value6 = this.response.str6;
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
