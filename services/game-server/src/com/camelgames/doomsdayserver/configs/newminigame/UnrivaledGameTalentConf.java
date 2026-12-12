package com.camelgames.doomsdayserver.configs.newminigame;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.ArrayList;
import java.util.List;

public class UnrivaledGameTalentConf extends MessageBase {
    private int group;
    private int id;
    private String name;
    private String icon;
    private List<UnrivaledGameTalentLevelConf> levelConfs = new ArrayList<>();

    public void init(Row row) {
        group = row.getInt("group");
        id = row.getInt("id");
        name = row.getString("name");
        icon = row.getString("icon");
    }

    @MessageField(name = "g")
    public int getGroup() {
        return group;
    }

    @MessageField(name = "id")
    public int getId() {
        return id;
    }

    @MessageField(name = "n")
    public String getName() {
        return name;
    }

    @MessageField(name = "ic")
    public String getIcon() {
        return icon;
    }

    @MessageField(name = "lc")
    public List<UnrivaledGameTalentLevelConf> getLevelConfs() {
        return levelConfs;
    }

    public UnrivaledGameTalentLevelConf getLevelConf(int level) {
        for (UnrivaledGameTalentLevelConf conf : levelConfs) {
            if (conf.getLevel() == level) {
                return conf;
            }
        }
        return null;
    }

    public int getMaxLevel() {
        return levelConfs.size() - 1;
    }

    public void addLevelConf(UnrivaledGameTalentLevelConf conf) {
        this.levelConfs.add(conf);
    }

    public static class UnrivaledGameTalentLevelConf extends MessageBase {
        private int level;
        private List<Integer> effect;
        private List<Reward> cost;

        public void init(Row row) {
            level = ConfUtil.getDataLevel(row.getInt("level"));
            effect = GameUtility.convertStringToList(row.getString("effect"), Integer.class);
            cost = RewardUtil.from(row.getString("cost"));
        }

        @MessageField(name = "l")
        public int getLevel() {
            return level;
        }

        @MessageField(name = "e")
        public List<Integer> getEffect() {
            return effect;
        }

        @MessageField(name = "c")
        public List<Reward> getCost() {
            return cost;
        }
    }
}
