package com.camelgames.doomsdayserver.royalwar.callback;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWAddWallHp;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWAirdropBuy;
import com.camelgames.doomsdayserver.royalwar.RoyalWarService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.items.ItemService;

public class RWBuyAirdropCallbackEvent extends RWCallbackEvent {

    public static Class<RPCRWAirdropBuy.Response> clazz = RPCRWAirdropBuy.Response.class;

    private RPCRWAirdropBuy.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCRWAirdropBuy.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCRWAirdropBuy-res:" + response);
        if (this.response.success) {
            long userId = this.response.userId;
            UserInfo userInfo = AccountService.instance.getUserInfo(userId);
            int cost = this.response.airdrop.price;
            if(cost > 0) {
            	RewardService.getInstance().pay(userInfo, GlobalType.itemRWCoin.id(), cost);
            }
            
            RoyalWarService.instance.recordAirdropLog(userId, this.response.innerReq.gid, this.response.innerReq.level, 1, cost, this.response.innerReq.warStatus);
            
            this.commitToSend(userId, this.response);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}
