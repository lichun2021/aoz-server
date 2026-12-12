package com.camelgames.doomsdayserver.crosskingdomwar.callbacks;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar.RPCCrossKingdomWarJoin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar.RPCCrossKingdomWarJump;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.CityNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;

public class CrossKingdomWarJumpCallback extends CrossKingdomWarCallbackEvent {

    public static Class<RPCCrossKingdomWarJump.Response> clazz = RPCCrossKingdomWarJump.Response.class;

    private RPCCrossKingdomWarJump.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCCrossKingdomWarJump.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCCrossKingdomWarJump-res:" + response);
        if (this.response.success) {
            LoggerService.debug("RPCCrossKingdomWarJump-res:success");
            RPCCrossKingdomWarJoin.Response resp = new RPCCrossKingdomWarJoin.Response();
            resp.sid = this.response.sid;
            resp.success = true;
            resp.userId = this.response.innerReq.userId;
            this.commitToSend(resp);
            
            UserInfo userInfo = AccountService.instance.getUserInfo(response.innerReq.userId);
            
            WorldUserManager.getInstance().refreshUser(response.innerReq.userId);
            
            CityNode cityNode = (CityNode) MapNodeManager.getInstance().getMapNodeWrite(userInfo.getCityNodeId());
            cityNode.update();
        } else {
            LoggerService.debug("RPCCrossKingdomWarJump-res:failed");
        }
    }

    @Override
    public String getId() {
        if (this.response.innerReq == null) {
            return this.getClass().getSimpleName();
        }
        return this.getClass().getSimpleName() + "_" + this.response.innerReq.userId;
    }

}
