package com.camelgames.doomsdayserver.configs.newminigame;

import com.camelgames.doomsdayserver.configs.Row;

public class UnrivaledGameHero {
    private int id;
    private int life;
    private int attackRange;
    private int attack;
    private int power2life;
    private int power2attack;
    private int baseCriticalRate;

    public void init(Row row) {
        id = row.getInt("id");
        life = row.getInt("life");
        attackRange = row.getInt("attackRange");
        attack = row.getInt("attack");
        power2life = row.getInt("power2life");
        power2attack = row.getInt("power2attack");
        baseCriticalRate = row.getInt("baseCriticalRate");
    }

    public int getId() {
        return id;
    }

    public int getLife() {
        return life;
    }

    public int getAttackRange() {
        return attackRange;
    }

    public int getAttack() {
        return attack;
    }

    public int getPower2life() {
        return power2life;
    }

    public int getPower2attack() {
        return power2attack;
    }

    public int getBaseCriticalRate() {
        return baseCriticalRate;
    }
}
