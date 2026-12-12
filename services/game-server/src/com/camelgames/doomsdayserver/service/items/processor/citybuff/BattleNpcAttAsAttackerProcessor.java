package com.camelgames.doomsdayserver.service.items.processor.citybuff;

import com.camelgames.doomsdayserver.configs.GlobalType;

public final class BattleNpcAttAsAttackerProcessor extends AbsCityBuffAccmulateProcessor {

    @Override
    public GlobalType type() {
        return GlobalType.itemBattleNpcAttAsAttacker;
    }

}
