package com.camelgames.doomsdayserver.supercarnival.callback;

import com.camelgames.doomsdayserver.GameEnums.OperateBattleType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.supercarnivalwar.RPCSuperCarnivalWarJoin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.supercarnivalwar.RPCSuperCarnivalWarJoinInternal;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.OperateLogService;
import com.camelgames.doomsdayserver.world.AllianceBattle;
import com.camelgames.doomsdayserver.world.AllianceBattleManager;
import com.camelgames.doomsdayserver.world.CityNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Lists;

public class SuperCarnivalWarJoinInternalCallback extends SuperCarnivalWarCallbackEvent {

    public static Class<RPCSuperCarnivalWarJoinInternal.Response> clazz = RPCSuperCarnivalWarJoinInternal.Response.class;

    private RPCSuperCarnivalWarJoinInternal.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSuperCarnivalWarJoinInternal.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCSuperCarnivalWarJoinInternal-res:" + response);
        if (this.response.success) {
            UserInfo userInfo = AccountService.instance.getUserInfo(response.innerReq.userId);

            LoggerService.debug("RPCSuperCarnivalWarJoinInternal-res:success");
            RPCSuperCarnivalWarJoin.Response resp = new RPCSuperCarnivalWarJoin.Response();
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

            OperateLogService.instance.logBattle(response.innerReq.userId, OperateBattleType.SpaceWar);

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
