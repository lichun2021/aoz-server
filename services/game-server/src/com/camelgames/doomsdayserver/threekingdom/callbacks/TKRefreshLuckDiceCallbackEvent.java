package com.camelgames.doomsdayserver.threekingdom.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.GameEnums.OperateTkWarLogType;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.threekingdom.TKDiceConf;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKRefreshLuckyDice;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomService;

public class TKRefreshLuckDiceCallbackEvent extends TKCallbackEvent {

    public static Class<RPCTKRefreshLuckyDice.Response> clazz = RPCTKRefreshLuckyDice.Response.class;

    private RPCTKRefreshLuckyDice.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCTKRefreshLuckyDice.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCTKRefreshLuckyDice-res:" + response);
        this.commitToSend(response);
        if (response.success) {
        	TKDiceConf diceConf = ConfigManager.getInstance().getTkDiceConfMap().get(response.innerReq.diceGid);
        	RewardService.getInstance().pay(AccountService.instance.getUserInfo(response.userId), GlobalType.tkWarShopCoin.id(), diceConf.getFresh());
            if(diceConf.getGid()==1) {
                ThreeKingdomService.instance.log(response.userId, OperateTkWarLogType.RefreshLuckyCoin, diceConf.getFresh());
            }else{
                ThreeKingdomService.instance.log(response.userId, OperateTkWarLogType.RefreshGoldCoin, diceConf.getFresh());
            }
            if(response.score>0){
                ThreeKingdomService.instance.log(response.userId, OperateTkWarLogType.Score, response.score);
                ThreeKingdomService.instance.log(response.userId, OperateTkWarLogType.RefreshDiceScore, response.score);
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
