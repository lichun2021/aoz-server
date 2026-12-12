package com.camelgames.royalwarserver.service;

import java.util.List;
import java.util.Set;

import com.camelgames.royalwarserver.bean.RoyalWarArmy;
import com.camelgames.royalwarserver.bean.RoyalWarTroop;
import com.camelgames.royalwarserver.world.RoyalMapNode;
import com.camelgames.royalwarserver.world.RoyalMapNodeManager;
import com.camelgames.royalwarserver.world.WorldRoyalMessageManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.ServerEnums.MarchTimeType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendBackReinforce;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarFlagUser;
import com.google.common.collect.Sets;

public class RoyalSkillService {

    public static RoyalSkillService instance = new RoyalSkillService();

    public void useRecallAllTroop(long userId, long warId) {
        RoyalWarArmy army = RoyalArmyService.instance.getUserArmy(userId); // 取玩家所有的部队之前,锁点处理
        List<RoyalWarTroop> troops = RoyalTroopService.instance.getTroopInfoList(userId);
        RoyalWarFlagUser flagUser = RoyalWarFlagService.instance.findFlagUser(userId, warId);
        for (RoyalWarTroop troopInfo : troops) {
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
                if (RoyalTroopService.instance.isWithdraw(troopInfo)) {
                    RoyalTroopService.instance.speedUpTroop(troopInfo, 3000, 3000);
                } else if (troopInfo.getStatus() == TroopStatus.stay && troopInfo.getMarchType() == MarchType.reinforce) {
                    RoyalTroopService.instance.sendBackMarch(troopInfo.getUserId(), troopInfo.getId(), MarchTimeType.Second_3);

                    Set<Long> users = Sets.newHashSet();
                    RoyalMapNode fromNode = RoyalMapNodeManager.getInstance(warId,flagUser.getBattleField()).getMapNodeRead(troopInfo.getFromNodeId());
                    RoyalMapNode toNode = RoyalMapNodeManager.getInstance(warId,flagUser.getBattleField()).getMapNodeRead(troopInfo.getToNodeId());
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
                        msg.reinforce = RoyalCityNodeService.instance.getReinforceTroops(uid);
                        msg.success = true;
                        msg.error = RPCErrorType.Success.id();
                        msg.userId = uid;
                        WorldRoyalMessageManager.instance.sendToUser(uid, msg);
                    }
                } else {
                    RoyalTroopService.instance.withdraw(troopInfo, MarchTimeType.Second_3);
                }
            }
        }
    }

}
