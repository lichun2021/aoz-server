package com.camelgames.expeditionwarserver.service;

import java.util.List;
import java.util.Set;

import com.camelgames.expeditionwarserver.bean.ExpeditionWarArmy;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarTroop;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNode;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNodeManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionMessageManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.ServerEnums.MarchTimeType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendBackReinforce;
import com.google.common.collect.Sets;

public class ExpeditionSkillService {

    public static ExpeditionSkillService instance = new ExpeditionSkillService();

    public void useRecallAllTroop(long userId, long warId) {
        ExpeditionWarArmy army = ExpeditionArmyService.instance.getUserArmy(userId);// 取玩家所有的部队之前,锁点处理
        List<ExpeditionWarTroop> troops = ExpeditionTroopService.instance.getTroopInfoList(userId);
        for (ExpeditionWarTroop troopInfo : troops) {
            if (troopInfo.getMarchType() == MarchType.crownMarch) {
                continue;
            }
            if (troopInfo.getStatus() == TroopStatus.waitingAttack || troopInfo.getStatus() == TroopStatus.battle) {
                continue;
            }
            if (troopInfo.getMarchType() == MarchType.rally || troopInfo.getMarchType() == MarchType.joinRally) {
                if (troopInfo.getStatus() == TroopStatus.rallying || troopInfo.isInRallyMarching()) {
                    continue;
                }
            }
            if (troopInfo.getStatus() == TroopStatus.marching || troopInfo.getStatus() == TroopStatus.stay) {
                if (ExpeditionTroopService.instance.isWithdraw(troopInfo)) {
                    ExpeditionTroopService.instance.speedUpTroop(troopInfo, 3000, 3000);
                } else if (troopInfo.getStatus() == TroopStatus.stay && troopInfo.getMarchType() == MarchType.reinforce) {
                    ExpeditionTroopService.instance.sendBackMarch(troopInfo.getUserId(), troopInfo.getId(), MarchTimeType.Second_3);

                    Set<Long> users = Sets.newHashSet();
                    ExpeditionMapNode fromNode = ExpeditionMapNodeManager.getInstance(warId).getMapNodeRead(troopInfo.getFromNodeId());
                    ExpeditionMapNode toNode = ExpeditionMapNodeManager.getInstance(warId).getMapNodeRead(troopInfo.getToNodeId());
                    if (fromNode != null) {
                        users.add(fromNode.getUserId());
                    }
                    if (toNode != null) {
                        users.add(toNode.getUserId());
                    }
                    users.remove(UserInfo.NO_USER);
                    users.remove(UserInfo.ADMIN_USER);
                    users.remove(UserInfo.NPC_USER);

                    for (long uid : users) {
                        RPCSendBackReinforce.Response msg = new RPCSendBackReinforce.Response();
                        msg.reinforce = ExpeditionCityNodeService.instance.getReinforceTroops(uid);
                        msg.success = true;
                        msg.error = RPCErrorType.Success.id();
                        msg.userId = uid;
                        WorldExpeditionMessageManager.instance.sendToUser(uid, msg);
                    }
                } else {
                    ExpeditionTroopService.instance.withdraw(troopInfo, MarchTimeType.Second_3);
                }
            }
        }
    }

}
