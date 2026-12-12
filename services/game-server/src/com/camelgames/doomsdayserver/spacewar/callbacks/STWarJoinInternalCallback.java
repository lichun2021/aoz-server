package com.camelgames.doomsdayserver.spacewar.callbacks;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarJoin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarJoinInternal;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.AllianceBattle;
import com.camelgames.doomsdayserver.world.AllianceBattleManager;
import com.camelgames.doomsdayserver.world.CityNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Lists;

public class STWarJoinInternalCallback extends STWarCallbackEvent {

    public static Class<RPCSTWarJoinInternal.Response> clazz = RPCSTWarJoinInternal.Response.class;

    private RPCSTWarJoinInternal.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSTWarJoinInternal.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCSTWarJoinInternal-res:" + response);
        if (this.response.success) {
            UserInfo userInfo = AccountService.instance.getUserInfo(response.innerReq.userId);

            LoggerService.trace("RPCSTWarJoinInternal-res:success");
            RPCSTWarJoin.Response resp = new RPCSTWarJoin.Response();
            resp.sid = this.response.sid;
            resp.success = true;
            resp.userId = this.response.innerReq.userId;
            if (this.response.allianceBattles != null) {
                resp.commonResponse.getCreate().allianceBattles = this.response.allianceBattles;
            }
            AllianceBattle allianceBattle = AllianceBattleManager.getInstance().getAllianceBattle(userInfo.getAllianceId());
            if (allianceBattle != null) {
                resp.commonResponse.getDelete().allianceBattles = Lists.newArrayList(allianceBattle.getAllTroopIds().keySet());
            }
            this.commitToSend(resp);

            WorldUserManager.getInstance().refreshUser(response.innerReq.userId);

            CityNode cityNode = (CityNode) MapNodeManager.getInstance().getMapNodeWrite(userInfo.getCityNodeId());
            MapNodeManager.getInstance().sendMapNodeMessage(cityNode);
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
