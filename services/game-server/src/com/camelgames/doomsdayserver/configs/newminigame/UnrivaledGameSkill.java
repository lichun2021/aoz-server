package com.camelgames.doomsdayserver.configs.newminigame;

import com.camelgames.doomsdayserver.configs.Row;
import com.google.common.collect.Maps;

import java.util.Map;

public class UnrivaledGameSkill {
    private int id;
    private int heroId;
    private int unlockStar;
    private int criticalRate;
    private int criticalDamage;
    private Map<Integer, UnrivaledGameSkillLevel> levels = Maps.newHashMap();

    public void addLevel(Row row) {
        int l = row.getInt("level");
        UnrivaledGameSkillLevel level = levels.computeIfAbsent(l, k -> new UnrivaledGameSkillLevel());
        String type = row.getString("type");
        int value = row.getInt("value");
        if (type.equalsIgnoreCase("attack")) {
            level.setAttack(value);
        } else if (type.equalsIgnoreCase("cd")) {
            level.setCd(value);
        }
    }

    public static class UnrivaledGameSkillLevel {
        private int level;
        private Integer attack;
        private Integer cd;

        public int getLevel() {
            return level;
        }

        public void setLevel(int level) {
            this.level = level;
        }

        public Integer getAttack() {
            return attack;
        }

        public void setAttack(Integer attack) {
            this.attack = attack;
        }

        public Integer getCd() {
            return cd;
        }

        public void setCd(Integer cd) {
            this.cd = cd;
        }
    }

    public void init(Row row) {
        id = row.getInt("id");
        heroId = row.getInt("heroId");
        unlockStar = row.getInt("unlockStar");
        criticalRate = row.getInt("criticalRate");
        criticalDamage = row.getInt("criticalDamage");
    }

    public int getId() {
        return id;
    }

    public int getHeroId() {
        return heroId;
    }

    public int getUnlockStar() {
        return unlockStar;
    }

    public int getCriticalRate() {
        return criticalRate;
    }

    public int getCriticalDamage() {
        return criticalDamage;
    }

    public Map<Integer, UnrivaledGameSkillLevel> getLevels() {
        return levels;
    }
}
