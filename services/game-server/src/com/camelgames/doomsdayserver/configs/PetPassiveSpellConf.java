package com.camelgames.doomsdayserver.configs;

public class PetPassiveSpellConf extends PassiveSpellConf {

    public float getPetEffectValue() {
        return effectValue * ConstantConfig.base_percent_value;
    }
}
