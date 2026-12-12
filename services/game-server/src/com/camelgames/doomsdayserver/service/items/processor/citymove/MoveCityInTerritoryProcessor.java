package com.camelgames.doomsdayserver.service.items.processor.citymove;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.Rect;
import com.camelgames.doomsdayserver.ServerEnums.CityMoveType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.MapBuildingConfManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;
import com.camelgames.doomsdayserver.world.AllianceRelationManager;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.TerritoryManager;
import com.camelgames.doomsdayserver.world.WorldMapManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;

public class MoveCityInTerritoryProcessor extends UsableItemProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        Assertion.isTrue(count == 1, "item use error");
        UserInfo user = AccountService.instance.getUserInfo(userId);
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not join an alliance", userId);
        List<Integer> list = GameUtility.convertStringToList(params[0].toString(), Integer.class);

        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
        Assertion.isFalse(worldUser.isJoinCrossWar(), RPCErrorType.ErrorCrossKingdomWarMoveCtiy, "user %d is joining cross kingdom war", userId);

        long fromNodeId = user.getCityNodeId();
        long toNodeId = MapNode.toId(list.get(0), list.get(1));

        WorldMapManager.instance.checkMoveCityCondition(user, toNodeId);

        long fromAllianceId = TerritoryManager.instance.getTerritoryCurrentAlliance(fromNodeId);
        long toAllianceId = TerritoryManager.instance.getTerritoryCurrentAlliance(toNodeId);

        Rect fromRect = MapBuildingConfManager.getInstance().getRect(GlobalType.mapCity.id(), fromNodeId);
        Rect toRect = MapBuildingConfManager.getInstance().getRect(GlobalType.mapCity.id(), toNodeId);

        Assertion.isTrue(TerritoryManager.instance.isInFriendOrSelfTerritory(fromRect, user.getAllianceId()), RPCErrorType.ErrorMoveCityTerritory1, "");
        Assertion.isTrue(TerritoryManager.instance.isInFriendOrSelfTerritory(toRect, user.getAllianceId()), RPCErrorType.ErrorMoveCityTerritory2, "");

        Assertion.isTrue(TerritoryManager.instance.getAllianceTerritories(toAllianceId, false).length >= GlobalConf.instance.getMinMoveCityInTerritorySize(), RPCErrorType.ErrorMoveCityTerritory4, "");

        if (fromAllianceId != user.getAllianceId()) {
            Assertion.isTrue(AllianceRelationManager.instance.isFamilyAlliance(fromAllianceId, user.getAllianceId()), RPCErrorType.ErrorMoveCityTerritory1, "");
        }
        if (toAllianceId != user.getAllianceId()) {
            Assertion.isTrue(AllianceRelationManager.instance.isFamilyAlliance(toAllianceId, user.getAllianceId()), RPCErrorType.ErrorMoveCityTerritory2, "");
        }
        TroopService.instance.safeRemoveTroops(user.getId());
        WorldMapManager.instance.moveTo(user, CityMoveType.TerritoryMove, toNodeId);
        return null;
    }

    @Override
    public GlobalType type() {
        return GlobalType.itemMoveCityInTerritory;
    }
}
