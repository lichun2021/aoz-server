package com.camelgames.doomsdayserver.threekingdom.callbacks;

import java.util.ArrayList;
import java.util.Set;

import com.camelgames.doomsdayserver.GameEnums.OperateTkWarLogType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKSpy;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomService;

public class TKSpyCallbackEvent extends TKCallbackEvent {

    public static Class<RPCTKSpy.Response> clazz = RPCTKSpy.Response.class;
    
    private RPCTKSpy.Response response;
    
    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCTKSpy.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCTKSpy-res:" + response);
        if (response.success) {
            costItem(response.userId);
        }
        response.nodeId = response.innerReq.nodeId;
        this.commitToSend(response);
        
        Set<Long> member = AllianceService.instance.getAllianceMemberIdList(response.innerReq.atkAlliId);
        member.remove(response.userId);
        RPCTKSpy.Response res = new RPCTKSpy.Response();
        res.view = response.view;
        res.users = new ArrayList<Long>(member);
        res.success = true;
        res.sid = 0;
        res.nodeId = response.innerReq.nodeId;
        res.innerReq = response.innerReq;
        ThreeKingdomService.instance.log(response.userId, OperateTkWarLogType.SpyScore, response.addScore);
        ThreeKingdomService.instance.log(response.userId, OperateTkWarLogType.Score, response.addScore);
        this.commitToSend(res);
    }
    
    private void costItem(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        RewardService.getInstance().pay(user, GlobalType.tkWarShopCoin.id(), response.cost);
    }
 
}
