package com.camelgames.doomsdayserver.service.items.processor.citymove;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.WorldMapManager;

public class MoveCityAdvanceProcessor extends UsableItemProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        Assertion.isTrue(count == 1, "item use error");
        List<Integer> list = GameUtility.convertStringToList(params[0].toString(), Integer.class);
        long moveTo = MapNode.toId(list.get(0), list.get(1));
        int serverId = list.get(2);
        WorldMapManager.instance.advanceMoveCity(userId, serverId, moveTo);
        return null;
    }

    @Override
    public GlobalType type() {
        return GlobalType.itemMoveCityAdvance;
    }

}
