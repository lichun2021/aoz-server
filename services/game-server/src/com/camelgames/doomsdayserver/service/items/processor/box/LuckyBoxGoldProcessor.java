package com.camelgames.doomsdayserver.service.items.processor.box;

import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.items.processor.box.AbsBoxProcessor;

public class LuckyBoxGoldProcessor extends AbsBoxProcessor {

    @Override
    public GlobalType type() {
        return GlobalType.itemLuckyBoxGold;
    }

}