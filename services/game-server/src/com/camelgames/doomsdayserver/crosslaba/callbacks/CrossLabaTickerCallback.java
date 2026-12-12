package com.camelgames.doomsdayserver.crosslaba.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCrossLabaTicker;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.TickerNoticeService;

public class CrossLabaTickerCallback extends CLCallbackEvent {

    public static Class<RPCCrossLabaTicker.Response> clazz = RPCCrossLabaTicker.Response.class;

    private RPCCrossLabaTicker.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCCrossLabaTicker.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCCrossLabaTicker-res:" + response);
        if (this.response.success) {
            TickerNoticeService.instance.addLabaGemAward(this.response.str1, this.response.str2);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}