package com.camelgames.legendwarserver.service;

import java.util.List;
import java.util.Set;

import com.camelgames.legendwarserver.bean.LegendWarArmy;
import com.camelgames.legendwarserver.bean.LegendWarTroop;
import com.camelgames.legendwarserver.world.LegendMapNode;
import com.camelgames.legendwarserver.world.LegendMapNodeManager;
import com.camelgames.legendwarserver.world.WorldLegendMessageManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.ServerEnums.MarchTimeType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendBackReinforce;
import com.google.common.collect.Sets;

public class LegendSkillService {

    public static LegendSkillService instance = new LegendSkillService();

    public void useRecallAllTroop(long userId, long warId) {
        LegendWarArmy army = LegendArmyService.instance.getUserArmy(userId); // 取玩家所有的部队之前,锁点处理
        List<LegendWarTroop> troops = LegendTroopService.instance.getTroopInfoList(userId);
        for (LegendWarTroop troopInfo : troops) {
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
                if (LegendTroopService.instance.isWithdraw(troopInfo)) {
                    LegendTroopService.instance.speedUpTroop(troopInfo, 3000, 3000);
                } else if (troopInfo.getStatus() == TroopStatus.stay && troopInfo.getMarchType() == MarchType.reinforce) {
                    LegendTroopService.instance.sendBackMarch(troopInfo.getUserId(), troopInfo.getId(), MarchTimeType.Second_3);

                    Set<Long> users = Sets.newHashSet();
                    LegendMapNode fromNode = LegendMapNodeManager.getInstance(warId).getMapNodeRead(troopInfo.getFromNodeId());
                    LegendMapNode toNode = LegendMapNodeManager.getInstance(warId).getMapNodeRead(troopInfo.getToNodeId());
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
                        msg.reinforce = LegendCityNodeService.instance.getReinforceTroops(uid);
                        msg.success = true;
                        msg.error = RPCErrorType.Success.id();
                        msg.userId = uid;
                        WorldLegendMessageManager.instance.sendToUser(uid, msg);
                    }
                } else {
                    LegendTroopService.instance.withdraw(troopInfo, MarchTimeType.Second_3);
                }
            }
        }
    }

}
