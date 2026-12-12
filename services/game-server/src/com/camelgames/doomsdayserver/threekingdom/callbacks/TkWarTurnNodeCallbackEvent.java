package com.camelgames.doomsdayserver.threekingdom.callbacks;

import java.util.ArrayList;
import java.util.Set;
import java.util.UUID;

import com.camelgames.doomsdayserver.GameEnums.OperateTkWarLogType;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKTurnNode;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomService;

public class TkWarTurnNodeCallbackEvent extends TKCallbackEvent {

    public static Class<RPCTKTurnNode.Response> clazz = RPCTKTurnNode.Response.class;

    private RPCTKTurnNode.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCTKTurnNode.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCTKTurnNode-res:" + response);
        this.commitToSend(response);

        Set<Long> member = AllianceService.instance.getAllianceMemberIdList(response.innerReq.alliId);
        member.remove(response.userId);
        RPCTKTurnNode.Response res = new RPCTKTurnNode.Response();
        res.warFormation = response.warFormation;
        res.users = new ArrayList<Long>(member);
        res.success = true;
        res.sid = 0;
        res.realmScore = response.realmScore;
        res.innerReq = response.innerReq;
        if(response.score> 0) {
            ThreeKingdomService.instance.log(response.userId, OperateTkWarLogType.Score, response.score);
            ThreeKingdomService.instance.log(response.userId, OperateTkWarLogType.TurnNodeScore, response.score);
        }
        this.commitToSend(res);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
