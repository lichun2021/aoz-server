package com.camelgames.doomsdayserver.raid.battlelogic;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.battlefield.BattleFieldBattleResult;
import com.camelgames.doomsdayserver.battlefield.DefaultBattleFinishProcessor;
import com.camelgames.doomsdayserver.battlefield.DefaultBattleLogic;
import com.camelgames.doomsdayserver.battlefield.bean.BattleUnit;
import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMapNode;
import com.camelgames.doomsdayserver.battlefield.world.BattlefieldNodeBattle;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.alliraid.AlliPveBattleReportResult;
import com.camelgames.doomsdayserver.bean.alliraid.AlliPveTroopInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleRetreatUser;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCSendAlliBattleQuickFightResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCUpdateAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWithdrawAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCUpdateAlliBattle.Response;
import com.camelgames.doomsdayserver.raid.AlliancePveReplayService;
import com.camelgames.doomsdayserver.raid.BattleFieldViewService;
import com.camelgames.doomsdayserver.raid.manager.AllianceRaidMailManager;
import com.camelgames.doomsdayserver.raid.schedule.AlliPveHeaderCaptureEvent;
import com.camelgames.doomsdayserver.raid.schedule.RetreatBattleFightEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AlliPveTroopService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.battle.BattleEngineWrapper;
import com.camelgames.doomsdayserver.world.WorldAlliPveWatcherManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;

public class AlliPveBattleService extends DefaultBattleFinishProcessor {
    public static AlliPveBattleService instance;
    BattleEngineWrapper engineWrapper = new BattleEngineWrapper();

    public AlliPveBattleService() {
        instance = this;
    }

    public DefaultBattleLogic getBattleLogic() {
        return battleLogic;
    }

    public void setBattleLogic(DefaultBattleLogic battleLogic) {
        this.battleLogic = battleLogic;
    }

    @Override
    protected void processEndBattleMessage(BattlefieldNodeBattle battle, boolean isAttackWin, BattleFieldMapNode mapNode, List<BattleUnit> winTroops, List<BattleUnit> loseTroops, List<Long> fightUsers) {
        List<Long> userIds = WorldAlliPveWatcherManager.getInstance().getWatchersInWar(mapNode.getAllianceWarId());
        RPCUpdateAlliBattle.Response res = BattleFieldViewService.instance.createEndBattleData(battle.getNodeId(), battle, winTroops, loseTroops, false, isAttackWin);
        for (Long uid : userIds) {
            RPCUpdateAlliBattle.Response resBak = (Response) res.clone();
            resBak.updateData.selfInBattle = fightUsers.contains(uid);
            WorldMessageManager.instance.send(uid, resBak);
        }
        AlliancePveReplayService.instance.createMessage(res.updateData, mapNode.getAllianceWarId());
    }

    @Override
    protected void sendReportResultMessage(Map<Integer, List<Long>> reportResultIds, long allianceWarId) {
        for (List<Long> temp : reportResultIds.values()) {
            for (long rid : temp) {
                AlliPveBattleReportResult result = AlliPveTroopService.instance.getReportResult(rid);
                if (result != null) {
                    AllianceRaidMailManager.tryPushAlliRaidReportMail(result);
                }
            }
        }
    }

    public RPCWithdrawAlliBattle.Response startRetreatBattle(BattlefieldNodeBattle battle, long userId) {
        for (BattleRetreatUser retreatUser : battle.getRetreatUsers()) {
            if (retreatUser.userId == userId) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }
        }
        WorldUser warUser = WorldUserManager.getInstance().getUserRead(userId);
        BattleRetreatUser retreatUser = new BattleRetreatUser();
        retreatUser.time = Time.nowLong() + ConstantConfig.battle_retreat_time * Time.Second;
        retreatUser.frame = (int) ((retreatUser.time - battle.getStartTime()) / ConstantConfig.battle_frame_time);
        retreatUser.userId = userId;
        retreatUser.armySourceId = warUser.getAllianceId();
        battle.addRetreatUser(retreatUser);
        battle.update();
        LoggerService.debug("battleRetreat battleId:{},user:{},frame:{},time:{}", battle.getId(), userId, retreatUser.frame, retreatUser.time);
        ScheduleEventManager.instance.submit(new RetreatBattleFightEvent(battle.getId(), retreatUser.time));
        BattleFieldMapNode mapNode = battleLogic.getReadNode(battle.getNodeId());

        RPCWithdrawAlliBattle.Response response = BattleFieldViewService.instance.createWithdrawAlliBattle(retreatUser, mapNode);
        List<Long> watchers = battleLogic.getNodeBattleWatchers(battle.getId());
        watchers.remove(userId);
        WorldMessageManager.instance.send(watchers, response);

        AlliPveTroopInfo troop = AlliPveTroopService.instance.getAlliPveTroopByUser(userId);
        troop.setRetreat(true);
        AlliPveTroopService.instance.update(troop);
        return response;
    }

    // 如果玩家处于battle状态,返回战斗id
    public long getCurrentBattleId(long userId) {
        AlliPveTroopInfo troop = AlliPveTroopService.instance.getAlliPveTroopByUser(userId);
        if (troop != null && troop.getStatus() == TroopStatus.battle) {
            // nodeId正确性 确认
            long nodeId = troop.getToNodeId();
            BattleFieldMapNode mapNode = battleLogic.getReadNode(nodeId);
            if (mapNode.isInBattle() && mapNode.hasTroopId(troop.getId())) {
                return mapNode.getBattleId();
            }
        }
        return 0;
    }

    @Override
    protected void sendQuickFightMsg(BattleFieldBattleResult battleResult, BattleFieldMapNode mapNode, BattlefieldNodeBattle battle) {
        RPCSendAlliBattleQuickFightResult.Response resultRes = BattleFieldViewService.instance.createSendQuickFightBattleResult(battle.getFirstAttackerId(), battleResult.isAttackerWin, mapNode
                .getNodeId());
        WorldMessageManager.instance.send(WorldAlliPveWatcherManager.getInstance().getWatchersInWar(mapNode.getAllianceWarId()), resultRes);

    }

    @Override
    protected void finishWar(BattleFieldMapNode mapNode, long winner, BattleFieldBattleResult battleResult) {
        ScheduleEventManager.instance.submit(new AlliPveHeaderCaptureEvent(winner != UserInfo.NPC_USER, mapNode.getId(), mapNode.getAllianceWarId()));
    }

    @Override
    protected BattleFieldBattleResult processBattleResult(BattlefieldNodeBattle battle) {
        return AlliPveBattleResultService.instance.processBattleResult(battle);
    }

    @Override
    protected boolean checkBattleValid(BattleFieldMapNode mapNode, BattlefieldNodeBattle battle) {
      
        return true;
    }
}
