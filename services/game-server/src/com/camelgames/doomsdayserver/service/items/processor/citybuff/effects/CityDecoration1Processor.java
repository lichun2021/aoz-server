package com.camelgames.doomsdayserver.service.items.processor.citybuff.effects;

import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.AbsCityDecorationProcessor;

public class CityDecoration1Processor extends AbsCityDecorationProcessor {

    @Override
    public GlobalType type() {
        return GlobalType.itemCityDecoration1Auto;
    }
}
