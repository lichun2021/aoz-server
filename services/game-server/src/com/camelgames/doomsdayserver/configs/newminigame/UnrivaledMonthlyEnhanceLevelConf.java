package com.camelgames.doomsdayserver.configs.newminigame;

import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class UnrivaledMonthlyEnhanceLevelConf extends MessageBase {

    private int level;
    private int cost;
    private int attack;
    private int health;
    private int scoreRate;

    public void init(Row row) {
        this.level = row.getInt("level");
        this.cost = row.getInt("cost");
        this.attack = row.getInt("attack");
        this.health = row.getInt("health");
        this.scoreRate = row.getInt("scoreRate");
    }

    @MessageField(name = "le")
    public int getLevel() {
        return level;
    }

    @MessageField(name = "co")
    public int getCost() {
        return cost;
    }

    @MessageField(name = "att")
    public int getAttack() {
        return attack;
    }

    @MessageField(name = "he")
    public int getHealth() {
        return health;
    }

    @MessageField(name = "s_r")
    public int getScoreRate() {
        return scoreRate;
    }
}
