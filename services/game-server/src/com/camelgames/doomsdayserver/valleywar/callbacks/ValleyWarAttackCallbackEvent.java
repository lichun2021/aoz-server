package com.camelgames.doomsdayserver.valleywar.callbacks;

import com.camelgames.doomsdayserver.GameEnums.OperateValleyWarLogType;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarAttack;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.valleywar.ValleyWarService;

import java.util.ArrayList;
import java.util.Set;

public class ValleyWarAttackCallbackEvent extends ValleyWarCallbackEvent {

    public static Class<RPCValleyWarAttack.Response> clazz = RPCValleyWarAttack.Response.class;

    private RPCValleyWarAttack.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCValleyWarAttack.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCValleyWarAttack-res:" + response);
        if (response.innerReq.itemId != null ) {
            RewardService.getInstance().pay(AccountService.instance.getUserInfo(response.userId), response.innerReq.itemId, 1);
            ValleyWarService.instance.loadValleyItemUseLog(response.userId, response.innerReq.warId, response.nodeId, response.innerReq.itemId);
            ValleyWarService.instance.log(response.userId, OperateValleyWarLogType.AttackItem, 1);
        }
        this.commitToSend(this.response);
        if (response.isAttackerWin) {
            Set<Long> member = AllianceService.instance.getAllianceMemberIdList(response.innerReq.viewAlli.id);
            member.remove(response.userId);
            RPCValleyWarAttack.Response res = new RPCValleyWarAttack.Response();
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
            res.nodePower = this.response.nodePower;
            this.commitToSend(res);
            ValleyWarService.instance.log(response.userId, OperateValleyWarLogType.AllianceScore, response.nodeScore);
        } else {
            Set<Long> member = AllianceService.instance.getAllianceMemberIdList(response.innerReq.viewAlli.id);
            member.remove(response.userId);
            RPCValleyWarAttack.Response res = new RPCValleyWarAttack.Response();
            res.isAttackerWin = response.isAttackerWin;
            res.success = true;
            res.sid = 0;
            res.users = new ArrayList<Long>(member);
            res.warId = response.innerReq.warId;
            res.reportId = this.response.reportId;
            res.defenceBuffId = this.response.defenceBuffId;
            res.nodeSoldiers = this.response.nodeSoldiers;
            res.nodeId = this.response.nodeId;
            res.nodePower = this.response.nodePower;
            this.commitToSend(res);
        }
        int killSoliderScore = response.killSoliderScore != null ? response.killSoliderScore : 0;
        int breakItemScore = response.breakItemScore != null ? response.breakItemScore : 0;
        int itemScore = response.itemScore != null ? response.itemScore : 0;
        if (killSoliderScore > 0) {
            ValleyWarService.instance.log(response.userId, OperateValleyWarLogType.KillScore, killSoliderScore);
        }
        if (breakItemScore > 0) {
            ValleyWarService.instance.log(response.userId, OperateValleyWarLogType.AttackBreakItemScore, breakItemScore);
        }
        if (itemScore > 0) {
            ValleyWarService.instance.log(response.userId, OperateValleyWarLogType.AttackItemScore, itemScore);
        }
        ValleyWarService.instance.log(response.userId, OperateValleyWarLogType.Score, killSoliderScore + breakItemScore + itemScore);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
