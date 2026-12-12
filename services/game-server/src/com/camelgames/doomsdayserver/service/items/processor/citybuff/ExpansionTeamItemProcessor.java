package com.camelgames.doomsdayserver.service.items.processor.citybuff;

import com.camelgames.doomsdayserver.configs.GlobalType;

public class ExpansionTeamItemProcessor extends AbsCityBuffAccMutexProcessor {

    @Override
    public GlobalType type() {
        return GlobalType.itemExpansionTeam;
    }

}
