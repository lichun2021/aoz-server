package com.camelgames.doomsdayserver.service.items.processor.citybuff;

import com.camelgames.doomsdayserver.configs.GlobalType;

public final class FastNpcProcessor extends AbsCityBuffAccmulateProcessor {

    @Override
    public GlobalType type() {
        return GlobalType.itemFastNpc;
    }

}
