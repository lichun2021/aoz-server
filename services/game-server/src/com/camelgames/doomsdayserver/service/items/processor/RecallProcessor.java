package com.camelgames.doomsdayserver.service.items.processor;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;

public final class RecallProcessor extends UsableItemProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        Assertion.isTrue(count == 1, "item use error");
        long troopId = Long.valueOf(params[0].toString());
        TroopService.instance.recallMarch(userId, troopId);
        return null;
    }

    @Override
    public GlobalType type() {
        return GlobalType.itemRecall;
    }

}
