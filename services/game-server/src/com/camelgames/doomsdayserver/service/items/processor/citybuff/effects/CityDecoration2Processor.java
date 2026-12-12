package com.camelgames.doomsdayserver.service.items.processor.citybuff.effects;

import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.AbsCityDecorationProcessor;

public class CityDecoration2Processor extends AbsCityDecorationProcessor {

    @Override
    public GlobalType type() {
        return GlobalType.itemCityDecoration2;
    }
}
