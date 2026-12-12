package com.camelgames.doomsdayserver.spacewar.callbacks;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarService;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarLeave;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarLeaveInternal;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.world.AllianceBattleManager;
import com.camelgames.doomsdayserver.world.CityNode;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;

public class STWarLeaveInternalCallback extends STWarCallbackEvent {

    public static Class<RPCSTWarLeaveInternal.Response> clazz = RPCSTWarLeaveInternal.Response.class;

    private RPCSTWarLeaveInternal.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSTWarLeaveInternal.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCSTWarLeaveInternal-res:" + response);
        if (this.response.success) {
            LoggerService.trace("RPCSTWarLeaveInternal-res:success");
            UserInfo userInfo = AccountService.instance.getUserInfo(response.innerReq.userId);
            WorldUserManager.getInstance().refreshUser(response.innerReq.userId);
            CrossKingdomWarService.instance.backToLocalServer(userInfo);

            RPCSTWarLeave.Response resp = new RPCSTWarLeave.Response();
            resp.sid = this.response.sid;
            resp.success = true;
            resp.userId = this.response.innerReq.userId;
            resp.commonResponse.getUpdate().userInfo = ViewService.instance.createSimplestUserInfoView(userInfo.getId());
            resp.commonResponse.getUpdate().x = MapNode.idToX(userInfo.getCityNodeId());
            resp.commonResponse.getUpdate().y = MapNode.idToY(userInfo.getCityNodeId());
            if (this.response.allianceBattles != null) {
                resp.commonResponse.getDelete().allianceBattles = this.response.allianceBattles;
            }
            resp.commonResponse.getCreate().allianceBattles = AllianceBattleManager.getInstance().createAllianceBattleViewList(userInfo);
            this.commitToSend(resp);

            CommonResponse.updateUserSimpleView(userInfo.getId());

            WorldUserManager.getInstance().refreshUser(response.innerReq.userId);

            CityNode cityNode = (CityNode) MapNodeManager.getInstance().getMapNodeWrite(userInfo.getCityNodeId());
            MapNodeManager.getInstance().sendMapNodeMessage(cityNode);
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
