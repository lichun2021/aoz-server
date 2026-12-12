package com.camelgames.doomsdayserver.threekingdom.callbacks;

import java.util.ArrayList;
import java.util.Set;
import java.util.UUID;

import com.camelgames.doomsdayserver.GameEnums.OperateTkWarLogType;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.threekingdom.TKDiceConf;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKOpenLuckyDice;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomService;

public class TKOpenLuckDiceCallbackEvent extends TKCallbackEvent {

    public static Class<RPCTKOpenLuckyDice.Response> clazz = RPCTKOpenLuckyDice.Response.class;

    private RPCTKOpenLuckyDice.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCTKOpenLuckyDice.Response) message;
    }

    @Override
    public void exec() {
    	
        LoggerService.debug("RPCTKOpenLuckyDice-res:" + response);
        this.commitToSend(response);
        
        if (response.success) {
        	TKDiceConf diceConf = ConfigManager.getInstance().getTkDiceConfMap().get(response.innerReq.diceGid);
        	RewardService.getInstance().pay(AccountService.instance.getUserInfo(response.userId), GlobalType.tkWarShopCoin.id(), diceConf.getCost());
        	Set<Long> member = AllianceService.instance.getAllianceMemberIdList(response.innerReq.alliId);
            member.remove(response.userId);
            RPCTKOpenLuckyDice.Response res = new RPCTKOpenLuckyDice.Response();
            res.warFormation = response.warFormation;
            res.users = new ArrayList<Long>(member);
            res.success = true;
            res.sid = 0;
            res.innerReq = response.innerReq;
            if(diceConf.getGid() == 1) {
                ThreeKingdomService.instance.log(response.userId, OperateTkWarLogType.BuyLuckyCoin, diceConf.getCost());
            }else{
                ThreeKingdomService.instance.log(response.userId, OperateTkWarLogType.BuyGoldCoin, diceConf.getCost());
            }

            if(response.score>0){
                ThreeKingdomService.instance.log(response.userId, OperateTkWarLogType.Score, response.score);
                ThreeKingdomService.instance.log(response.userId, OperateTkWarLogType.OpenDiceScore, response.score);
            }
            this.commitToSend(res);
        }
        
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
