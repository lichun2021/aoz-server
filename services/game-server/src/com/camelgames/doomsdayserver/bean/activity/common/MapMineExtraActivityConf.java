package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.ArrayList;
import java.util.List;

import org.dom4j.Element;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.rewardpool.RewardRandomCountAndRandomTypePool;
import com.camelgames.doomsdayserver.bean.activity.rewardpool.RewardRandomPool;
import com.camelgames.doomsdayserver.configs.FarmPointConfManager;
import com.camelgames.doomsdayserver.configs.Row;

public class MapMineExtraActivityConf extends CommonActivityConf {
    protected List<Probability> probValues = new ArrayList<Probability>();

    public void init() {
        Element root = base.getXml().getRootElement().element("task");
        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            probValues.add(new Probability(row));
        }
    }

    public List<Reward> getRewards(int gid, int count) {
        int resourceCount = FarmPointConfManager.getInstance().getResourceLoad(gid, count);
        for (int i = this.probValues.size() - 1; this.probValues.size() > 0 && i >= 0; i--) {
            if (this.probValues.get(i).isInProbability(resourceCount)) {
                return this.probValues.get(i).getRandomReward();
            }
        }
        return new ArrayList<Reward>();
    }

    private class Probability {
        private int minBase;
        private List<RewardRandomPool> rewardProbs = new ArrayList<RewardRandomPool>();

        public Probability(Row row) {
            minBase = row.getCellByName("min_count").getInt();            
            RewardRandomCountAndRandomTypePool pool1 = new RewardRandomCountAndRandomTypePool();
            pool1.setRewardProbability(row.getCellByName("bonus_reward").getString(), row.getCellByName("probability").getString());
            rewardProbs.add(pool1);
        }

        public boolean isInProbability(int resourceCount) {
            return resourceCount >= minBase;
        }

        public List<Reward> getRandomReward() {
            List<Reward> rewards = new ArrayList<Reward>();
            for (RewardRandomPool prob : rewardProbs) {
                rewards.addAll(prob.getRandomReward());
            }
            return rewards;
        }

    }
}
