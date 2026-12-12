package com.camelgames.doomsdayserver.configs;

import java.util.List;
import java.util.Map;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class PetConfs extends MessageBase {

    @MessageField(name = "sps")
    public Map<Integer, List<PetPassiveSpellConf>> getBuildings() {
        return ConfigManager.getInstance().getShenshouSpellMap();
    }

    @MessageField(name = "lvl")
    public Map<Integer, List<PetConf>> getPetConfigs() {
        return ConfigManager.getInstance().getPetConfMap();
    }

    @MessageField(name = "adv")
    public Map<Integer, List<PetAdvanceConf>> getPetAdvanceConfigs() {
        return ConfigManager.getInstance().getPetAdvancdConfMap();
    }

}
