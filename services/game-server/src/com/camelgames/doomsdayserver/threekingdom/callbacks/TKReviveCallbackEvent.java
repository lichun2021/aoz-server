package com.camelgames.doomsdayserver.threekingdom.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKRevive;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;

public class TKReviveCallbackEvent extends TKCallbackEvent {

    public static Class<RPCTKRevive.Response> clazz = RPCTKRevive.Response.class;

    private RPCTKRevive.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCTKRevive.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCTKRevive-res:" + response);
        this.commitToSend(response);
        if (response.success) {
        	RewardService.getInstance().pay(AccountService.instance.getUserInfo(response.userId), GlobalType.tkReviveItem.id(), 1);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
