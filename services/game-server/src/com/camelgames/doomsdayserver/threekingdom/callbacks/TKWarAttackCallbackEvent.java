package com.camelgames.doomsdayserver.threekingdom.callbacks;

import com.camelgames.doomsdayserver.GameEnums.OperateTkWarLogType;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKWarAttack;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomService;

import java.util.ArrayList;
import java.util.Set;

public class TKWarAttackCallbackEvent extends TKCallbackEvent {

    public static Class<RPCTKWarAttack.Response> clazz = RPCTKWarAttack.Response.class;

    private RPCTKWarAttack.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCTKWarAttack.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCTKWarAttack-res:" + response);
        if (response.innerReq.itemId != null ) {
            RewardService.getInstance().pay(AccountService.instance.getUserInfo(response.userId), response.innerReq.itemId, 1);
            //ThreeKingdomService.instance.loadTkItemUseLog(response.userId, response.innerReq.warId, response.nodeId, response.innerReq.itemId);
            ThreeKingdomService.instance.log(response.userId, OperateTkWarLogType.AttackItem, 1);
        }
        response.defendAllianceId = response.innerReq.defendAllianceId;
        this.commitToSend(this.response);
        Set<Long> member = AllianceService.instance.getAllianceMemberIdList(response.innerReq.viewAlli.id);
        member.remove(response.userId);
        RPCTKWarAttack.Response res = new RPCTKWarAttack.Response();
        res.nodeId = response.nodeId;
        res.isAttackerWin = response.isAttackerWin;
        res.warScore = response.warScore;
        res.nodeScore = response.nodeScore;
        res.success = true;
        res.sid = 0;
        res.users = new ArrayList<Long>(member);
        res.warId = response.innerReq.warId;
        res.reportId = this.response.reportId;
        res.defenceBuffId = this.response.defenceBuffId;
        res.nodeSoldiers = this.response.nodeSoldiers;
        res.nodeId = this.response.nodeId;
        res.defendAllianceId = response.innerReq.defendAllianceId;
        if(response.formationList != null) {
        	res.formationList = response.formationList;
        }
        this.commitToSend(res);
        //注释掉新gvg记录allianceScore的位置
        //ThreeKingdomService.instance.log(response.userId, OperateTkWarLogType.AllianceScore, response.warScore);
       
            
        int killSoliderScore = response.killSoliderScore != null ? response.killSoliderScore : 0;
        int breakItemScore = response.breakItemScore != null ? response.breakItemScore : 0;
        int itemScore = response.itemScore != null ? response.itemScore : 0;
        if (killSoliderScore > 0) {
            ThreeKingdomService.instance.log(response.userId, OperateTkWarLogType.KillScore, killSoliderScore);
        }
        if (breakItemScore > 0) {
            ThreeKingdomService.instance.log(response.userId, OperateTkWarLogType.AttackBreakItemScore, breakItemScore);
        }
        if (itemScore > 0) {
            ThreeKingdomService.instance.log(response.userId, OperateTkWarLogType.AttackItemScore, itemScore);
        }
        ThreeKingdomService.instance.log(response.userId, OperateTkWarLogType.Score, killSoliderScore + breakItemScore + itemScore);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
