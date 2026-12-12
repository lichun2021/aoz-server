package com.camelgames.doomsdayserver.configs;

import java.util.List;
import java.util.Map;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class TitanConfs extends MessageBase {

    @MessageField(name = "tsc")
    public Map<Integer, List<TitanPassiveSpellConf>> getBuildings() {
        return ConfigManager.getInstance().getTitanSpellMap();
    }

    @MessageField(name = "lvl")
    public Map<Integer, List<TitanConf>> getTitanConfigs() {
        return ConfigManager.getInstance().getTitanConfMap();
    }

    @MessageField(name = "adv")
    public Map<Integer, List<TitanAdvanceConf>> getTitianAdvanceConfigs() {
        return ConfigManager.getInstance().getTitanAdvancdConfMap();
    }

}
