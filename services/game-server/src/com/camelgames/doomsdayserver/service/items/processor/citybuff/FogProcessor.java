package com.camelgames.doomsdayserver.service.items.processor.citybuff;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.rpc.RPCErrorType;

public final class FogProcessor extends AbsCityBuffCoverProcessor {
    
    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        Assertion.isFalse(LegendWarService.instance.isUserJoinWar(userId), RPCErrorType.ErrorLegendWarLimit, "user %d is join legend war, not allowed to use shield or fog", userId);
        super.doUse(userId, gid, level, count, params);

        return null;
    }

    @Override
    public GlobalType type() {
        return GlobalType.itemFog;
    }

}
