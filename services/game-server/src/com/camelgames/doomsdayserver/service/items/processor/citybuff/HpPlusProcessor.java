package com.camelgames.doomsdayserver.service.items.processor.citybuff;

import com.camelgames.doomsdayserver.configs.GlobalType;

public final class HpPlusProcessor extends AbsCityBuffAccMutexProcessor {

    @Override
    public GlobalType type() {
        return GlobalType.itemHpPlus;
    }

}
