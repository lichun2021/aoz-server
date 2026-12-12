package com.camelgames.doomsdayserver.crosskingdomwar.schedule;

import java.util.Set;

import com.camelgames.doomsdayserver.Rect;
import com.camelgames.doomsdayserver.ServerEnums.CityMoveType;
import com.camelgames.doomsdayserver.ServerEnums.MarchTimeType;
import com.camelgames.doomsdayserver.bean.NpcNodeInfo;
import com.camelgames.doomsdayserver.bean.ResourceNodeInfo;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarFlagService;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarService;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomWar;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomWarClearBlacklandFlag;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.FarmService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.VisitNpcService;
import com.camelgames.doomsdayserver.service.battle.NpcService;
import com.camelgames.doomsdayserver.world.HalloweenNode;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.NpcNode;
import com.camelgames.doomsdayserver.world.ResourceNode;
import com.camelgames.doomsdayserver.world.TerritoryManager;
import com.camelgames.doomsdayserver.world.WaterMonsterNode;
import com.camelgames.doomsdayserver.world.WorldMapManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Sets;

/**
 * 在战斗开始前30分钟，按以下规则清空黑土地： 
 * 
 * 清除所有矿，正在采集的队伍遣返至城堡； 
 * 
 * 清除所有正在行军的队伍并遣返至城堡； 
 * 
 * 正在战斗的队伍，等战斗结束后遣返； 
 * 
 * 清除所有在黑土地上的城堡，将其城堡迁至其联盟领地内的随机点。若无联盟，则迁至黑土外的随机一点，
 * 
 * 邮件： 标题：城堡移动 内容：由于远征战斗即将开始，您的城堡被强制搬出黑土地以外，给您带来的不便敬请谅解！ 附件：高级迁城*1
 * 
 */
public class ClearBlackLandEvent extends ScheduleEvent {

    private Set<Long> clearUsers = Sets.newHashSet();

    @Override
    public void exec() {
        try {
            clearUsers.clear();
            long now = Time.nowLong();
            CrossKingdomWar war = CrossKingdomWarService.instance.getCurrentWar();
            if (war != null && war.isDefSvrInWar() && war.getStartTime() - GlobalConf.instance.getKingdomCrossWarClearBlackLandTime() <= now && now <= war.getFinishTime()) {
                boolean clearCity = true;
                if (war.getStartTime() - GlobalConf.instance.getKingdomCrossWarMoveCityTime() <= now && now <= war.getFinishTime()) {
                    clearCity = false;
                }
                Rect blackLand = WorldMapManager.instance.getBlacklandRect();
                Rect kingdomLand = WorldMapManager.instance.getKingdomLandRect();
                for (int x = (int) blackLand.left; x < blackLand.right; x++) {
                    for (int y = (int) blackLand.top; y < blackLand.bottom; y++) {
                        if (kingdomLand.isIntersect(x, y))
                            continue;
                        long nodeId = MapNode.toId(x, y);
                        MapNode node = MapNodeManager.getInstance().getMapNodeRead(nodeId);
                        if (node == null || node.getType() == null)
                            continue;
                        switch (node.getType()) {
                        case mapFoodMine:
                        case mapOilMine:
                        case mapRareEarthMine:
                        case mapIronMine:
                        case mapMojoMine:
                            deleteNormalResourceNode(nodeId);
                            break;
                        case mapNpc1:
                            deleteNpcNode(nodeId);
                            break;
                        case mapNpc5:
                        case mapNpc5_1:
                        case mapNpc5_2:
                            deleteWaterMonsterNode(nodeId);
                            break;
                        case mapCity:
                            if (clearCity) {
                                deleteCityNode(war, nodeId);
                            }
                            break;
                        case mapVisitNPC:
                            deleteVisitNpcNode(nodeId);
                            break;
                        default:
                            break;
                        }
                    }
                }
            }
        } catch (Throwable t) {
            LoggerService.debug(this.getId() + " error", t);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    private void deleteNormalResourceNode(long nodeId) {
        MapNode node = MapNodeManager.getInstance().getMapNodeWrite(nodeId);
        ResourceNode resourceNode = (ResourceNode) node;
        if (resourceNode.hasDefencing()) {
            for (TroopInfo troop : TroopService.instance.getDefendTroopList(nodeId)) {
                FarmService.instance.finishFarm(troop, MarchTimeType.Calc);
            }
        }
        resourceNode.delete();

        ResourceNodeInfo nodeInfo = FarmService.instance.getResourceNodeInfoByNodeId(resourceNode.getId());
        if (nodeInfo != null) {
            FarmService.instance.delete(nodeInfo);
        }
    }

    private void deleteCityNode(CrossKingdomWar war, long nodeId) {
        MapNode node = MapNodeManager.getInstance().getMapNodeRead(nodeId);
        UserInfo user = AccountService.instance.getUserInfo(node.getUserId());
        if (clearUsers.contains(user.getId()))
            return;
        if (WorldUserManager.getInstance().hasBattleTroop(user.getId())) {
            return;
        }
        TroopService.instance.safeRemoveTroops(user.getId());
        Long moveTo = null;
        Set<Long> emptyNodes = TerritoryManager.instance.getAllEmptyNodeInAllianceTerritory(user.getAllianceId());
        if (emptyNodes.size() > 0) {
            RandomElementFactory<Long> factory = new RandomElementFactory<Long>();
            for (long t : emptyNodes) {
                factory.add(t, 100);
            }
            moveTo = factory.get();
        }
        WorldMapManager.instance.moveTo(user, CityMoveType.CrossKingdomWarKickoutBlankland, moveTo);

        CrossKingdomWarClearBlacklandFlag flag = CrossKingdomWarFlagService.instance.findBlacklandFlag(war.getId(), user.getId());
        if (flag == null) {
            flag = new CrossKingdomWarClearBlacklandFlag();
            flag.setUserId(user.getId());
            flag.setWarId(war.getId());
            CrossKingdomWarFlagService.instance.createBlacklandFlag(flag);
            CrossKingdomWarFlagService.instance.trySendKickoutBlacklandMail(user.getId());
        }
        clearUsers.add(user.getId());
    }

    private void deleteNpcNode(long nodeId) {
        MapNode node = MapNodeManager.getInstance().getMapNodeWrite(nodeId);

        NpcNode n = (NpcNode) node;
        n.delete();
        NpcNodeInfo nodeInfo = NpcService.instance.getNpcNodeInfoByNodeId(node.getId());
        NpcService.instance.delete(nodeInfo);
    }

    private void deleteWaterMonsterNode(long nodeId) {
        MapNode node = MapNodeManager.getInstance().getMapNodeWrite(nodeId);
        WaterMonsterNode w = (WaterMonsterNode) node;
        NpcService.instance.deleteWaterMonster(w);
    }

    private void deleteVisitNpcNode(long nodeId) {
        MapNode node = MapNodeManager.getInstance().getMapNodeWrite(nodeId);
        HalloweenNode w = (HalloweenNode) node;
        VisitNpcService.instance.deleteHalloweenNPCInfo(w);
    }

}
