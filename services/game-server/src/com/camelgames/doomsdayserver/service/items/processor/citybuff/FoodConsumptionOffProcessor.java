package com.camelgames.doomsdayserver.service.items.processor.citybuff;

import com.camelgames.doomsdayserver.configs.GlobalType;

public final class FoodConsumptionOffProcessor extends AbsCityBuffAccmulateProcessor {

    @Override
    public GlobalType type() {
        return GlobalType.itemFoodConsumptionOff;
    }

}
