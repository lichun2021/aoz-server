package com.camelgames.doomsdayserver.spacewar.callbacks;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.SpaceWarResult;
import com.camelgames.doomsdayserver.GameEnums.SpaceWarStatus;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarCreate;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.SpaceWarActivityManager;
import com.camelgames.doomsdayserver.spacewar.SpaceWarDataManager;
import com.camelgames.doomsdayserver.spacewar.SpaceWarFightService;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWar;

public class STWarCreateCallback extends STWarCallbackEvent {

    public static Class<RPCSTWarCreate.Response> clazz = RPCSTWarCreate.Response.class;

    private RPCSTWarCreate.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSTWarCreate.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCSTWarCreate-res:" + response);
        if (response.success) {
            SpaceWar war = SpaceWarDataManager.instance.getWarMap().get(this.response.warId);
            if (war == null) {
                war = new SpaceWar();
                war.setId(response.warId);
                war.setAttackServerId(this.response.attackServerId);
                war.setDefendServerId(this.response.defendServerId);
                war.setStartTime(this.response.startTime);
                war.setFinishTime(this.response.finishTime);
                war.setWeekStart(this.response.weekStart);
                war.setLoopStart(this.response.loopStart);
                war.setStatus(IdEnum.get(SpaceWarStatus.class, this.response.status));
                war.setResult(IdEnum.get(SpaceWarResult.class, this.response.result));
                war.setAttackScore(this.response.attackScore);
                war.setDefendScore(this.response.defendScore);
                war.setAttackKick(this.response.attackKick);
                war.setDefendRecall(this.response.defendRecall);
                war.setDefendKick(this.response.defendKick);
                war.setAttackRecall(this.response.attackRecall);
                war.setAttackDeclared(this.response.attackDeclared);
                war.setDefendDeclared(this.response.defendDeclared);
                war.setAttackReminded(this.response.attackReminded);
                war.setDefendReminded(this.response.defendReminded);
                war.setAttackRewarded(this.response.attackRewarded);
                war.setDefendRewarded(this.response.defendRewarded);
                war.setRevengeWar(this.response.revengeWar);
                war.setRevengeMail(this.response.revengeMail);
                SpaceWarDataManager.instance.addWar(war);
            }

            SpaceWarActivityManager.instance.updateAct();
            SpaceWarFightService.instance.updateView();
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
