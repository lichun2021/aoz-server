package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.tools.RandomElementFactory;

import java.util.ArrayList;
import java.util.List;

public class TrailShopConf extends MessageBase {
    int id;
    List<TrailShopWeight> weights = new ArrayList<>();
    List<Integer> discountProb = new ArrayList<>();
    int totalCount;

    public void init(Row row) {
        id = row.getInt("id");
        String[] weightStr = row.getString("IDWeight").replace(";", ",").split(",");
        for (int i = 0; i < weightStr.length; i += 4) {
            int gid = Integer.valueOf(weightStr[i]);
            int level = ConfUtil.getDataLevel(Integer.valueOf(weightStr[i + 1]));
            int count = Integer.valueOf(weightStr[i + 2]);
            int weight = Integer.valueOf(weightStr[i + 3]);
            weights.add(new TrailShopWeight(gid, level, count, weight));
        }
        discountProb = GameUtility.convertStringToList(row.getString("discount"), Integer.class);
        totalCount = row.getInt("num");
        if (totalCount > weights.size()) {
            throw new RuntimeException("trail_shop error! id " + id + " num > idWeight size");
        }
        if (discountProb.size() < totalCount) {
            for (int i = discountProb.size(); i < totalCount; i++) {
                discountProb.add(100);
            }
        }
    }

    public static class TrailShopWeight {
        private Reward reward;
        private int weight;

        public TrailShopWeight(int gid, int level, int count, int weight) {
            this.reward = new Reward(gid, level, count);
            this.weight = weight;
        }

        public Reward getReward() {
            return reward;
        }

        public int getWeight() {
            return weight;
        }

    }

    public static class TrailShopGoods extends MessageBase {
        private Reward reward;
        private int discount;

        public TrailShopGoods() {
        }

        public TrailShopGoods(Reward reward, int discount) {
            this.reward = reward;
            this.discount = discount;
        }

        @MessageField(name = "r")
        public Reward getReward() {
            return reward;
        }

        @MessageField(name = "d")
        public int getDiscount() {
            return discount;
        }

        public void buyItem(int count) {
            reward = new Reward(reward.getId(), reward.getLevel(), reward.getCount() - count);
        }
    }

    public List<TrailShopGoods> randomShop() {
        List<TrailShopGoods> shop = new ArrayList<>();
        List<TrailShopWeight> probs = new ArrayList<>(weights);
        List<Integer> discountProbs = new ArrayList<>(discountProb);
        randomShop(shop, probs, discountProbs, totalCount);
        return shop;
    }

    private void randomShop(List<TrailShopGoods> shop, List<TrailShopWeight> probs, List<Integer> discountProbs, int leftCount) {
        RandomElementFactory<Integer> fac = new RandomElementFactory<Integer>();
        for (int i = 0; i < probs.size(); i++) {
            TrailShopWeight prob = probs.get(i);
            fac.add(i, prob.getWeight());
        }
        int idx = fac.get();
        TrailShopWeight goods = probs.remove(idx);
        fac = new RandomElementFactory<>();
        for (int i = 0; i < discountProbs.size(); i++) {
            fac.add(i, 10);
        }
        idx = fac.get();
        int discount = discountProbs.remove(idx);
        shop.add(new TrailShopGoods(goods.reward.clone(), discount));
        leftCount--;
        if (leftCount > 0) {
            randomShop(shop, probs, discountProbs, leftCount);
        }
    }

    public int getId() {
        return id;
    }

    public List<TrailShopWeight> getWeights() {
        return weights;
    }

    public List<Integer> getDiscountProb() {
        return discountProb;
    }

    public int getTotalCount() {
        return totalCount;
    }
}
