package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.Lists;

import java.util.Arrays;
import java.util.List;

public class TrailRandomEventValueConf extends MessageBase {
    private int id;
    private int type;
    private String value;
    private String text1;
    private String text2;

    public void init(Row row) {
        this.id = row.getInt("id");
        this.type = row.getInt("type");
        this.value = row.getString("value");
        this.text1 = row.getString("text1");
        this.text2 = row.getString("text2");
    }

    public int getId() {
        return id;
    }

    public int getType() {
        return type;
    }

    public Object getValue() {
        switch (GameEnums.EmergencyTrainingEventType.get(getType())) {
            case HERO_SKILL: {
                // 格式: gid,level,weight;...
                // RandomElementFactory<SkillConf> random = new RandomElementFactory<>();
                // for (String arr : this.value.split(";")) {
                //     String[] v = arr.split(",");
                //     random.add(new SkillConf(Integer.parseInt(v[0]), Integer.parseInt(v[1])), Integer.parseInt(v[2]));
                // }
                // return random.get();
                List<SkillConf> skillConfs = Lists.newArrayList();
                for (String arr : this.value.split(";")) {
                    String[] v = arr.split(",");
                    skillConfs.add(new SkillConf(Integer.parseInt(v[0]), Integer.parseInt(v[1]), Integer.parseInt(v[2])));
                }
                return skillConfs;
            }
            case ITEM: {
                // 格式: box-gid,weight;...
                RandomElementFactory<Integer> random = new RandomElementFactory<>();
                for (String arr : this.value.split(";")) {
                    String[] v = arr.split(",");
                    random.add(Integer.parseInt(v[0]), Integer.parseInt(v[1]));
                }
                return random.get();
            }
            case SOLDIER_INCREASE:
            case SOLDIER_REDUCTION:
            case EXPANDED_MAP:
            {
                return Integer.parseInt(this.value);
            }
        }
        return null;
    }

    public String getText1() {
        return text1;
    }

    public String getText2() {
        return text2;
    }

    public static class SkillConf {
        private final int gid;
        private final int quality;
        private final int weight;

        public SkillConf(int gid, int quality, int weight) {
            this.gid = gid;
            this.quality = quality;
            this.weight = weight;
        }

        public int getGid() {
            return gid;
        }

        public int getQuality() {
            return quality;
        }

        public int getWeight() {
            return weight;
        }

        public List<Integer> toList() {
            return Arrays.asList(gid, quality);
        }
    }
}
