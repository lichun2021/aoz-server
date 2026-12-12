package com.camelgames.doomsdayserver.service.items.processor.box;

import com.camelgames.doomsdayserver.configs.GlobalType;

public class BadgeBoxProcessor extends AbsBoxProcessor {

    @Override
    public GlobalType type() {
        return GlobalType.itemBadgeBox;
    }

}