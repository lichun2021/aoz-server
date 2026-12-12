package com.camelgames.doomsdayserver.crosskingdomwar.callbacks;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.CrossKingdomWarResult;
import com.camelgames.doomsdayserver.GameEnums.KingdomWarStatus;
import com.camelgames.doomsdayserver.cross.client.callbacks.CrossCallbackEvent;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarDataManager;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarFightService;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarMailManager;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomWar;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar.RPCCrossKingdomWarDeclare;
import com.camelgames.doomsdayserver.service.LoggerService;

public class CrossKingdomWarDeclareCallback extends CrossCallbackEvent {

    public static Class<RPCCrossKingdomWarDeclare.Response> clazz = RPCCrossKingdomWarDeclare.Response.class;

    private RPCCrossKingdomWarDeclare.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCCrossKingdomWarDeclare.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCCrossKingdomWarDeclare-res:" + response);
        if (response.success && response.warId != null) {
            CrossKingdomWar war = CrossKingdomWarDataManager.instance.getWarMap().get(response.warId);
            if (war == null) {
                war = new CrossKingdomWar();
                war.setId(response.warId);
                war.setAttackServerId(response.attackServerId);
                war.setDefendServerId(response.defendServerId);
                war.setStartTime(response.startTime);
                war.setFinishTime(response.finishTime);
                war.setWeekStart(response.weekStart);
                war.setLoopStart(response.loopStart);
                war.setOpenUser(response.openUser);
                war.setCreateTime(response.createTime);
                war.setAttackAlliance(response.attackAlliance);
                war.setDefendAlliance(response.defendAlliance);
                war.setStatus(IdEnum.get(KingdomWarStatus.class, response.status));
                war.setAttackOldXp(response.attackOldXp);
                war.setAttackNewXp(response.attackNewXp);
                war.setDefendOldXp(response.defendOldXp);
                war.setDefendNewXp(response.defendNewXp);
                war.setScores(response.scores);
                war.setAttackKingId(response.attackKingId);
                war.setDefendKingId(response.defendKingId);
                war.setDeclareMail(response.declareMail);
                war.setRemindMail(response.remindMail);
                war.setRewardMail(response.rewardMail);
                war.setOccupyMail(response.occupyMail);
                war.setResult(IdEnum.get(CrossKingdomWarResult.class, response.result));
                war.setAttackWinAllianceId(response.attackWinAllianceId);
                war.setDefendWinAllianceId(response.defendWinAllianceId);
                CrossKingdomWarDataManager.instance.addWar(war);
            }
            CrossKingdomWarMailManager.instance.trySendDeclareMail(war);

            if (!war.isDefSvrInWar()) {
                this.commitToSend(this.response);
            }

            CrossKingdomWarFightService.instance.syncWarView(war);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
