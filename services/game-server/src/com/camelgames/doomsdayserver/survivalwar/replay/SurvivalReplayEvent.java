package com.camelgames.doomsdayserver.survivalwar.replay;

import com.camelgames.GameEnum;

public enum SurvivalReplayEvent implements GameEnum {
    InitNode(100),

    InitAlli(200),

    OccupyNode(300),

    BattleNode(400),

    InitUser(500),

    Troop(600),

    Score(700),

            ;

    private final int id;

    private SurvivalReplayEvent(int id) {
        this.id = id;
    }

    @Override
    public int id() {
        return this.id;
    }
}
