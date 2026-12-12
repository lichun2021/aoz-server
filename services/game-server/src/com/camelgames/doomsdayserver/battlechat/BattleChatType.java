package com.camelgames.doomsdayserver.battlechat;

import com.camelgames.GameEnum;

public enum BattleChatType implements GameEnum {

    AlliBattle(1),

    SpaceWar(2),

    LegendWar(3),

    ExpeditionWar(4),

    RoyalWar(5),

    GiveFlower(6),
    
    ;

    private final int id;

    private BattleChatType(int id) {
        this.id = id;
    }

    @Override
    public int id() {
        return this.id;
    }

}
