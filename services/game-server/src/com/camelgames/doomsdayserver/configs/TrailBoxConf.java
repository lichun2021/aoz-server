package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.base.Strings;

import java.util.ArrayList;
import java.util.List;

public class TrailBoxConf extends MessageBase {
    int id;
    List<List<TrailBoxWeight>> weights = new ArrayList<>();

    public static class TrailBoxWeight {
        private Reward reward;
        private int weight;

        public Reward getReward() {
            return reward;
        }

        public int getWeight() {
            return weight;
        }

        public TrailBoxWeight(int gid, int level, int count, int weight) {
            this.reward = new Reward(gid, level, count);
            this.weight = weight;
        }
    }

    public void init(Row row) {
        id = row.getInt("id");
        for (int i = 1; i <= 4; i++) {
            String value = row.getString("value" + i);
            if (! Strings.isNullOrEmpty(value)) {
                List<TrailBoxWeight> prob = new ArrayList<>();
                String[] arr = value.replace(";", ",").split(",");
                for (int j = 0; j < arr.length; j += 4) {
                    int gid = Integer.valueOf(arr[j]);
                    int level = ConfUtil.getDataLevel(Integer.valueOf(arr[j + 1]));
                    int count = Integer.valueOf(arr[j + 2]);
                    int weight = Integer.valueOf(arr[j + 3]);
                    prob.add(new TrailBoxWeight(gid, level, count, weight));
                }
                weights.add(prob);
            }
        }
    }

    public List<Reward> randomBox() {
        List<Reward> rewards = new ArrayList<>();
        for (List<TrailBoxWeight> probs : weights) {
            RandomElementFactory<Reward> fac = new RandomElementFactory<Reward>();
            for (TrailBoxWeight prob : probs) {
                fac.add(prob.getReward(), prob.getWeight());
            }
            rewards.add(fac.get());
        }
        return rewards;
    }

    public int getId() {
        return id;
    }

    public List<List<TrailBoxWeight>> getWeights() {
        return weights;
    }
}
