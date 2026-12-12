package com.camelgames.doomsdayserver.service.items.processor.citybuff.effects;

import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.AbsTitleSkinProcessor;

public class TitleEffectReceiveFlowerProcessor extends AbsTitleSkinProcessor {
    @Override
    public GlobalType type() {
        return GlobalType.itemTitleReceiveFlower;
    }
}
