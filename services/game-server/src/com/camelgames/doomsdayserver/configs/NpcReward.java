package com.camelgames.doomsdayserver.configs;

import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.Lists;

public class NpcReward {

    private List<ItemProb> items = Lists.newArrayList();
    private List<CountProb> counts = Lists.newArrayList();

    private RandomElementFactory<ItemProb> randomItemFactory = new RandomElementFactory<ItemProb>();
    private RandomElementFactory<CountProb> randomCountFactory = new RandomElementFactory<CountProb>();

    public NpcReward(String itemStr, String countStr) {
        this.items = parseItem(itemStr);
        this.counts = parseCount(countStr);

        for (ItemProb c : this.items) {
            randomItemFactory.add(c, c.probability);
        }

        for (CountProb c : this.counts) {
            randomCountFactory.add(c, c.probability);
        }
    }

    private List<ItemProb> parseItem(String str) {
        List<ItemProb> items = Lists.newArrayList();
        if (!StringUtil.isNullOrTrimEmpty(str)) {
            List<Integer> list = GameUtility.convertStringToList(str.replace(";", ","), Integer.class);
            for (int i = 0; i < list.size(); i += 4) {
                ItemProb item = new ItemProb();
                item.reward = new Reward(list.get(i + 0), ConfUtil.getDataLevel(list.get(i + 1)), list.get(i + 2));
                item.probability = list.get(i + 3);
                items.add(item);
            }
        }
        return items;
    }

    private List<CountProb> parseCount(String str) {
        List<CountProb> list = Lists.newArrayList();
        if (StringUtil.isNullOrTrimEmpty(str)) {
            CountProb c = new CountProb();
            c.count = 1;
            c.probability = 1000;
            list.add(c);
        } else {
            for (String strItem : str.replace("-", ",").split(";")) {
                if (StringUtils.isNotBlank(strItem)) {
                    String[] strs = strItem.trim().split(",");

                    CountProb item = new CountProb();
                    item.count = Integer.parseInt(strs[0]);
                    item.probability = Integer.parseInt(strs[1]);
                    list.add(item);
                }
            }
        }
        return list;
    }

    public List<ItemProb> getItems() {
        return items;
    }

    public List<CountProb> getCounts() {
        return counts;
    }

    public List<Reward> getAllRewards() {
        List<Reward> list = Lists.newArrayList();
        for (ItemProb temp : this.items) {
            list.add(temp.getReward());
        }
        return list;
    }

    public List<Reward> randomReward() {
        List<Reward> list = Lists.newArrayList();
        if (this.items.size() > 0) {
            int count = this.randomCountFactory.get().getCount();
            for (int i = 0; i < count; i++) {
                Reward reward = this.randomItemFactory.get().getReward();
                list.add(reward);
            }
        }
        return list;
    }

    static class ItemProb {
        private Reward reward;
        private int probability;

        public Reward getReward() {
            return reward;
        }

        public int getProbability() {
            return probability;
        }

    }

    static class CountProb {
        private int count;
        private int probability;

        public int getCount() {
            return count;
        }

        public int getProbability() {
            return probability;
        }

    }

}
