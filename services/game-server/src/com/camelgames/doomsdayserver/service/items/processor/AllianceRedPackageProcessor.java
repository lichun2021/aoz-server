package com.camelgames.doomsdayserver.service.items.processor;

import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;

public class AllianceRedPackageProcessor extends UsableItemProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        
        return null;
    }

    @Override
    public GlobalType type() {
        return GlobalType.itemRegPackage;
    }

}
