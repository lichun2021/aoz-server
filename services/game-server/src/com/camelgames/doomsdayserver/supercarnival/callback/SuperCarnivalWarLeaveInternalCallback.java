package com.camelgames.doomsdayserver.supercarnival.callback;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarService;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.supercarnivalwar.RPCSuperCarnivalWarLeave;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.supercarnivalwar.RPCSuperCarnivalWarLeaveInternal;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.supercarnival.schedules.SuperCarnivalTreatEvent;
import com.camelgames.doomsdayserver.world.AllianceBattleManager;
import com.camelgames.doomsdayserver.world.CityNode;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;

public class SuperCarnivalWarLeaveInternalCallback extends SuperCarnivalWarCallbackEvent {

    public static Class<RPCSuperCarnivalWarLeaveInternal.Response> clazz = RPCSuperCarnivalWarLeaveInternal.Response.class;

    private RPCSuperCarnivalWarLeaveInternal.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSuperCarnivalWarLeaveInternal.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCSuperCarnivalWarLeaveInternal-res:" + response);
        if (this.response.success) {
            LoggerService.debug("RPCSTWarLeaveInternal-res:success");
            UserInfo userInfo = AccountService.instance.getUserInfo(response.innerReq.userId);
            WorldUserManager.getInstance().refreshUser(response.innerReq.userId);
            CrossKingdomWarService.instance.backToLocalServer(userInfo);

            RPCSuperCarnivalWarLeave.Response resp = new RPCSuperCarnivalWarLeave.Response();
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
            
            SuperCarnivalTreatEvent.submitEvent(userInfo.getId());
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
