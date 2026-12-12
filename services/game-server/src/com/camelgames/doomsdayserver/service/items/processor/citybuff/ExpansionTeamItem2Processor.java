package com.camelgames.doomsdayserver.service.items.processor.citybuff;

import com.camelgames.doomsdayserver.configs.GlobalType;

public class ExpansionTeamItem2Processor extends AbsCityBuffAccMutexProcessor {

    @Override
    public GlobalType type() {
        return GlobalType.itemExpansionTeam2;
    }

}