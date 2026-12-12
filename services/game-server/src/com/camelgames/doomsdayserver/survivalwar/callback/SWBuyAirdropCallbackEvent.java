package com.camelgames.doomsdayserver.survivalwar.callback;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWAirdropBuy;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;

public class SWBuyAirdropCallbackEvent extends SWCallbackEvent {

    public static Class<RPCSWAirdropBuy.Response> clazz = RPCSWAirdropBuy.Response.class;

    private RPCSWAirdropBuy.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSWAirdropBuy.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCSWAirdropBuy-res:" + response);
        if (this.response.success) {
            long userId = this.response.userId;
            UserInfo userInfo = AccountService.instance.getUserInfo(userId);
            int cost = this.response.airdrop.price;
            GameEnums.SurvivalWarBuyLog logType = GameEnums.SurvivalWarBuyLog.forFree;
            if (cost > 0) {
                RewardService.getInstance().pay(userInfo, GlobalType.survivalCoupons.id(), cost);
                logType = GameEnums.SurvivalWarBuyLog.costCoin;
            }
            int gid = this.response.innerReq.gid;
            int level = this.response.innerReq.level;
            SurvivalWarService.instance.recordAirdropLog(userId, gid, level, 1, cost, this.response.innerReq.warStatus);
            SurvivalWarService.instance.log(GameEnums.SurvivalWarLog.airDrop, userId, gid, level, 1, logType, cost);
            this.commitToSend(userId, this.response);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}
