package com.camelgames.survialwarserver.service;

import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.ServerEnums;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendBackReinforce;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarFlagUser;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.survialwarserver.bean.SurvivalWarArmy;
import com.camelgames.survialwarserver.bean.SurvivalWarTroop;
import com.camelgames.survialwarserver.world.SurvivalMapNode;
import com.camelgames.survialwarserver.world.SurvivalMapNodeManager;
import com.camelgames.survialwarserver.world.WorldSurvivalMessageManager;
import com.google.common.collect.Sets;

import java.util.List;
import java.util.Set;

public class SurvivalSkillService {

    public static SurvivalSkillService instance = new SurvivalSkillService();

    public void useRecallAllTroop(long userId, long warId) {
        SurvivalWarArmy army = SurvivalArmyService.instance.getUserArmy(userId);
        List<SurvivalWarTroop> troops = SurvivalTroopService.instance.getTroopInfoList(userId);
        SurvivalWarFlagUser flagUser = SurvivalWarFlagService.instance.findFlagUser(userId, warId);
        for (SurvivalWarTroop troopInfo : troops) {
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
                if (SurvivalTroopService.instance.isWithdraw(troopInfo)) {
                    SurvivalTroopService.instance.speedUpTroop(troopInfo, 3000, 3000);
                } else if (troopInfo.getStatus() == TroopStatus.stay && troopInfo.getMarchType() == MarchType.reinforce) {
                    SurvivalTroopService.instance.sendBackMarch(troopInfo.getUserId(), troopInfo.getId(), ServerEnums.MarchTimeType.Second_3);
                    Set<Long> users = Sets.newHashSet();
                    SurvivalMapNode fromNode = SurvivalMapNodeManager.getInstance(warId).getMapNodeRead(troopInfo.getFromNodeId());
                    SurvivalMapNode toNode = SurvivalMapNodeManager.getInstance(warId).getMapNodeRead(troopInfo.getToNodeId());
                    if (fromNode != null) {
                        users.add(fromNode.getUserId());
                    }
                    if (toNode != null) {
                        users.add(toNode.getUserId());
                    }
                    users.remove(UserInfo.NO_USER);
                    users.remove(UserInfo.ADMIN_USER);
                    users.remove(UserInfo.NPC_USER);
                    users.remove(UserInfo.SW_MONSTER);
                    for (long uid : users) {
                        RPCSendBackReinforce.Response msg = new RPCSendBackReinforce.Response();
                        msg.reinforce = SurvivalNodeService.instance.getReinforceTroops(uid);
                        msg.success = true;
                        msg.error = RPCErrorType.Success.id();
                        msg.userId = uid;
                        WorldSurvivalMessageManager.instance.sendToUser(uid, msg);
                    }
                } else {
                    SurvivalTroopService.instance.withdraw(troopInfo, ServerEnums.MarchTimeType.Second_3);
                }
            }
        }
    }
}
