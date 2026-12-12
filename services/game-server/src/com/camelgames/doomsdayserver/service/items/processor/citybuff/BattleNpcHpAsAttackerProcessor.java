package com.camelgames.doomsdayserver.service.items.processor.citybuff;

import com.camelgames.doomsdayserver.configs.GlobalType;

public final class BattleNpcHpAsAttackerProcessor extends AbsCityBuffAccmulateProcessor {

    @Override
    public GlobalType type() {
        return GlobalType.itemBattleNpcHpAsAttacker;
    }

}
