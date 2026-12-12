package com.camelgames.doomsdayserver.royalwar.callback;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWInspire;
import com.camelgames.doomsdayserver.royalwar.RoyalWarService;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;

public class RWInspireCallbackEvent extends RWCallbackEvent {
    public static Class<RPCRWInspire.Response> clazz = RPCRWInspire.Response.class;

    private RPCRWInspire.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCRWInspire.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCRWInspire-res:" + response);
        if (response.success) {
            if (this.response.pay > 0) {
                UserInfo user = AccountService.instance.getUserInfo(this.response.userId);
                RewardService.getInstance().pay(user, GlobalType.itemRWCoin.id(), this.response.pay);
                RoyalWar war = RoyalWarService.instance.getCurrentWar();
                if (war != null) {
                    RoyalWarService.instance.recordCoinLog(user.getId(), this.response.pay, war.getStatus(), "inspire");
                }
            }
            this.commitToSend(response);
        }
    }
}
