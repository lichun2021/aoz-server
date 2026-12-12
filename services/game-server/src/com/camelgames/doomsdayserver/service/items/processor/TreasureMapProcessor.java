package com.camelgames.doomsdayserver.service.items.processor;

import java.util.List;
import java.util.Set;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.Rect;
import com.camelgames.doomsdayserver.bean.AllianceBuildingInfo;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.TreasureNodeInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.chat.AllianceChat;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ChatService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.TreasureService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.TerritoryManager;
import com.camelgames.doomsdayserver.world.WorldMapManager;
import com.camelgames.doomsdayserver.world.WorldMapRegion;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

public class TreasureMapProcessor extends UsableItemProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not join alliance", user.getId());
        Assertion.isFalse(user.isJumpedCrossWar(), RPCErrorType.ErrorItemLimitInCrossServerBattle, "user %d is join stwar , not allowed to use item", user.getId());
        int cityLevel = CityService.instance.getCityLevel(userId);
        Assertion.isTrue(cityLevel >= GlobalConf.instance.getTreasureMineCityLevel(), RPCErrorType.ErrorDataError, "user %d city leve is %d", userId, cityLevel);

        TreasureService.instance.checkJoinAlliTimeLimit(userId);
        TreasureService.instance.checkTreasureNodeCount(user.getAllianceId());

        long nodeId = randomNodeId(user.getAllianceId());

        TreasureNodeInfo node = WorldMapRegion.createTreasureNode(nodeId, GlobalType.mapTreasureMine.id(), 0, user.getId(), user.getAllianceId());
        Assertion.notNull(node, RPCErrorType.ErrorDataError, "create treasure node error");

        AllianceChat chatMsg = ChatService.instance.addAllianceSummonTreasure(user, node);
        ChatService.instance.pushAllianceChatToAlliance(chatMsg);
        
        List<Integer> list = Lists.newArrayList();
        list.add(node.getGid());
        list.add(node.getLevel());
        list.add(MapNode.idToX(nodeId));
        list.add(MapNode.idToY(nodeId));
        return list;
    }

    @Override
    public GlobalType type() {
        return GlobalType.itemTreasureMap;
    }

    private long randomNodeId(long allianceId) {
        AllianceBuildingInfo allianceCity = AllianceBuildingService.instance.getAllianceBuilding(allianceId, GlobalType.mapAllianceCity);
        Assertion.isTrue(allianceCity != null && !allianceCity.isDemolished(), RPCErrorType.ErrorSummonMonster3, "alliance %d major city limit", allianceId);

        Set<Long> emptyNodes = TerritoryManager.instance.getAllEmptyNodeInAllianceTerritory(allianceId);
        Assertion.isTrue(emptyNodes.size() > 0, RPCErrorType.ErrorAlliTreasureLimit2, "alliance %d territory is empty", allianceId);

        RandomElementFactory<Long> factory = new RandomElementFactory<Long>();
        if (factory.isEmpty()) {
            for (long nodeId : emptyNodes) {
                factory.add(nodeId, 1000);
            }
        }
        return factory.get();
    }

}