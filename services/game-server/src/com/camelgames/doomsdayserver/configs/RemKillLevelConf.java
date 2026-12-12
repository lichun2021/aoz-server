package com.camelgames.doomsdayserver.configs;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class RemKillLevelConf extends MessageBase {

    int remId;
    int stage;
    List<Integer> soldiersPool = Lists.newArrayList();
    int soldiersPop;
    int exp;

    RandomElementFactory<Reward> reward1Fac = new RandomElementFactory<Reward>();
    RandomElementFactory<Integer> rewardCount1Fac = new RandomElementFactory<Integer>();
    RandomElementFactory<Reward> reward2Fac = new RandomElementFactory<Reward>();
    RandomElementFactory<Integer> rewardCount2Fac = new RandomElementFactory<Integer>();
    RandomElementFactory<Reward> reward3Fac = new RandomElementFactory<Reward>();
    RandomElementFactory<Integer> rewardCount3Fac = new RandomElementFactory<Integer>();

    //用于客户端显示的reward数据,count设置为0
    List<Reward> displayRewards = Lists.newArrayList();
    int power;

    public RemKillLevelConf() {

    }

    public void init(Row row) {
        remId = row.getInt("id");
        stage = ConfUtil.getDataLevel(row.getInt("stage"));

        soldiersPool = GameUtility.convertStringToList(row.getCellByName("soldiersPool").getString().replaceAll(";", ","), Integer.class);
        soldiersPop = row.getCellByName("soldiersPop").getInt();
        List<Reward> reward1 = Lists.newArrayList();
        List<Reward> reward2 = Lists.newArrayList();
        List<Reward> reward3 = Lists.newArrayList();
        parseReward(row, "reward1", reward1, reward1Fac);
        parseCount(row, "rewardCount1", rewardCount1Fac);
        parseReward(row, "reward2", reward2, reward2Fac);
        parseCount(row, "rewardCount2", rewardCount2Fac);
        parseReward(row, "reward3", reward3, reward3Fac);
        parseCount(row, "rewardCount3", rewardCount3Fac);
        List<Reward> combineRewards1 = RewardUtil.combine(reward1, reward2);
        List<Reward> combineRewards2 = RewardUtil.combine(combineRewards1, reward3);
        for (Reward r: combineRewards2) {
            displayRewards.add(new Reward(r.getId(), r.getLevel(), 0));
        }
        
        exp = row.getCellByName("exp").getInt(0);
        this.power = this.getAveragePower();
    }

    private void parseReward(Row row, String cellName, List<Reward> reward, RandomElementFactory<Reward> rewardFactory) {
        List<Integer> list = GameUtility.convertStringToList(row.getCellByName(cellName).getString().replaceAll(";", ","), Integer.class);
        for (int index = 0; index < list.size(); index += 4) {
            int gid = list.get(index);
            int level = ConfUtil.getDataLevel(list.get(index + 1));
            int count = list.get(index + 2);
            int prob = list.get(index + 3);

            reward.add(new Reward(gid, level, count));
            rewardFactory.add(new Reward(gid, level, count), prob);
        }
    }

    private void parseCount(Row row, String cellName, RandomElementFactory<Integer> rewardCountFactory) {
        List<Integer> list = GameUtility.convertStringToList(row.getCellByName(cellName).getString().replaceAll(";", ",").replaceAll("-", ","), Integer.class);
        for (int index = 0; index < list.size(); index += 2) {
            int count = list.get(index);
            int prob = list.get(index + 1);

            rewardCountFactory.add(count, prob);
        }
    }

    public List<Integer> getSoldiersPool() {
        return soldiersPool;
    }

    @MessageField(name = "pop")
    public int getSoldiersPop() {
        return soldiersPop;
    }

    public RandomElementFactory<Reward> getReward1Fac() {
        return reward1Fac;
    }

    public RandomElementFactory<Integer> getRewardCount1Fac() {
        return rewardCount1Fac;
    }

    public RandomElementFactory<Reward> getReward2Fac() {
        return reward2Fac;
    }

    public RandomElementFactory<Integer> getRewardCount2Fac() {
        return rewardCount2Fac;
    }
    
    public RandomElementFactory<Reward> getReward3Fac() {
        return reward3Fac;
    }

    public RandomElementFactory<Integer> getRewardCount3Fac() {
        return rewardCount3Fac;
    }

    public int getAveragePower() {
        double p = 0;
        for (int gid : this.soldiersPool) {
            WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(gid);
            p += this.soldiersPop * conf.getPower() / conf.getPopulation();
        }

        return (int) (p / this.soldiersPool.size());
    }

    public Map<Integer, Integer> randomSoliders() {
        int interval = 100;
        Map<Integer, Float> soliders = Maps.newHashMap();

        RandomElementFactory<Integer> fac = new RandomElementFactory<Integer>();
        for (int gid : this.soldiersPool) {
            fac.add(gid, 10);
        }
        for (int i = 1; i <= soldiersPop / interval; i += 1) {
            int gid = fac.get();
            float newCount = ((float) interval) / WarriorConfManager.getInstance().getWarriorConf(gid).getPopulation();
            if (soliders.containsKey(gid)) {
                newCount += soliders.get(gid);
            }
            soliders.put(gid, newCount);
        }

        Map<Integer, Integer> r = Maps.newHashMap();
        for (Entry<Integer, Float> entry : soliders.entrySet()) {
            r.put(entry.getKey(), (int) Math.ceil(entry.getValue()));
        }
        return r;
    }

    public List<Reward> getWinReward() {
        List<Reward> rewards = Lists.newArrayList();
        int count1 = rewardCount1Fac.get();
        for (int i = 0; i < count1; i++) {
            rewards.add(reward1Fac.get());
        }

        int count2 = rewardCount2Fac.get();
        for (int i = 0; i < count2; i++) {
            rewards.add(reward2Fac.get());
        }
        
        int count3 = rewardCount3Fac.get();
        for (int i = 0; i < count3; i++) {
            rewards.add(reward3Fac.get());
        }
        return RewardUtil.combine(rewards);
    }

    @MessageField(name = "xp")
    public int getExp() {
        return exp;
    }

    @MessageField(name = "r")
    public List<Reward> getDisplayRewards() {
        return displayRewards;
    }

    public int getRemId() {
        return remId;
    }

    @MessageField(name = "lv")
    public int getStage() {
        return stage;
    }

    @MessageField(name = "p")
    public int getPower() {
        return power;
    }

}
