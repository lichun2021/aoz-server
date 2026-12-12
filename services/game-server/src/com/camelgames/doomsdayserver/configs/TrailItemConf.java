package com.camelgames.doomsdayserver.configs;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.EmergencyTrainingItemType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class TrailItemConf extends MessageBase {
    int gid;
    int type;
    String icon;
    List<TrailItemLevelConf> levelConfs = new ArrayList<>();
    // 在活动背包内显示
    int inBag;

    public static class TrailItemLevelConf extends MessageBase {
        int gid;
        int level;
        List<Integer> effectValue = new ArrayList<>();
        int gold;

        public void init(Row row) {
            gid = row.getInt("gid");
            level = ConfUtil.getDataLevel(row.getInt("level"));
            effectValue = GameUtility.convertStringToList(row.getString("effectValue"), Integer.class);
            gold = row.getInt("gold");
        }

        @MessageField(name = "g")
        public int getGid() {
            return gid;
        }

        @MessageField(name = "l")
        public int getLevel() {
            return level;
        }

        @MessageField(name = "e")
        public List<Integer> getEffectValue() {
            return effectValue;
        }

        @MessageField(name = "p")
        public int getGold() {
            return gold;
        }
    }

    public void init(Row row) {
        gid = row.getInt("gid");
        type = row.getInt("type");
        icon = row.getString("icon");
        inBag = row.getInt("inBag");
    }

    @MessageField(name = "g")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "t")
    public int getType() {
        return type;
    }

    @MessageField(name = "ic")
    public String getIcon() {
        return icon;
    }

    @MessageField(name = "level")
    public List<TrailItemLevelConf> getLevelConfs() {
        return levelConfs;
    }

    @MessageField(name = "ib")
    public int getInBag() {
        return inBag;
    }

    public void addLevelConf(Row row) {
        TrailItemLevelConf lvConf = new TrailItemLevelConf();
        lvConf.init(row);
        levelConfs.add(lvConf);
    }

    public TrailItemLevelConf getLevelConf(int level) {
        for (TrailItemLevelConf lvlConf : this.levelConfs) {
            if (lvlConf.getLevel() == level)
                return lvlConf;
        }
        throw RPCExceptions.unknow();
    }

    public Object getValue(int level) {
        switch (IdEnum.get(EmergencyTrainingItemType.class, getType())) {
            case BOMB: {
                return 0;
            }
            case BUFF: {
                TrailItemLevelConf levelConf = getLevelConf(level);
                List<Integer> buffGroups = Lists.newArrayList();
                for (int i = 0; i < 3; i++) {
                    buffGroups.add(randomBuffGroups(levelConf, buffGroups));
                }
                return buffGroups;
            }
            case SOLDIER_INCREASE:
            case BUFF_ENHANCE_FORCE: {
                return getLevelConf(level).effectValue.get(0);
            }
            case SOLDIER_REDUCTION:
            case SOLDIER_INCREASE_PREFERENCE: {
                return getLevelConf(level).effectValue;
            }
            case BUFF2: {
                TrailItemLevelConf levelConf = getLevelConf(level);
                Map<Integer, Integer> effectValue = GameUtility.convertIntListToMap(levelConf.effectValue);
                RandomElementFactory<Integer> random = new RandomElementFactory<>();
                for (Map.Entry<Integer, Integer> eff : effectValue.entrySet()) {
                    random.add(eff.getKey(), eff.getValue());
                }
                return random.get();
            }
        }
        return 0;
    }

    private Integer randomBuffGroups(TrailItemLevelConf levelConf, List<Integer> skillConfs) {
        Map<Integer, Integer> effectValue = GameUtility.convertIntListToMap(levelConf.effectValue);
        RandomElementFactory<Integer> random = new RandomElementFactory<>();
        for (Map.Entry<Integer, Integer> eff : effectValue.entrySet()) {
            if (skillConfs.contains(eff.getKey())) {
                continue;
            }
            random.add(eff.getKey(), eff.getValue());
        }
        return random.get();
    }
}
