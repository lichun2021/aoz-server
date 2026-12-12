package com.camelgames.doomsdayserver.service.items.processor.citybuff.effects;

import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.AbsTitleSkinProcessor;

public class TitleEffectPresidentProcessor extends AbsTitleSkinProcessor {

    @Override
    public GlobalType type() {
        return GlobalType.itemTitlePresident;
    }

    @Override
    protected long getExpireTime(int gid, int level, int count, Object... params) {
        return params == null || params.length == 0 ? -1 : ((Number) params[0]).longValue();
    }
}
