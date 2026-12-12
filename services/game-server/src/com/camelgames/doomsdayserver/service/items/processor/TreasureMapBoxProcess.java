package com.camelgames.doomsdayserver.service.items.processor;

import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.items.processor.box.AbsBoxProcessor;

public class TreasureMapBoxProcess extends AbsBoxProcessor {

    @Override
    public GlobalType type() {
        return GlobalType.itemTreasureMapBox;
    }

}