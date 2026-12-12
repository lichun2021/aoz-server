package com.camelgames.doomsdayserver.configs;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.BattleFieldBuffType;

public class AllianceWarNodeBuffConf {
    private int count;
    private double effect;
    private BattleFieldBuffType type;

    public AllianceWarNodeBuffConf(int count, int type, double effect) {
        this.count = count;
        this.effect = effect;
        this.type = IdEnum.get(BattleFieldBuffType.class, type);
    }

    public int getCount() {
        return count;
    }

    public double getEffect() {
        return effect;
    }

    public BattleFieldBuffType getType() {
        return type;
    }

    public boolean isRandomNotGood() {
        return type == BattleFieldBuffType.Random || type == BattleFieldBuffType.RandomBad;
    }

}
