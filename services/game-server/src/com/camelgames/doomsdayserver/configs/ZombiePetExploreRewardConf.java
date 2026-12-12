package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.Lists;

public class ZombiePetExploreRewardConf extends MessageBase {
    int id;
    int gid;
    int quality;
    int healthLevel;
    int weight;
    int time;
    List<Integer> baseItem;
    List<Integer> item1;
    List<Integer> item2;
    
    int num;

    public void init(Row row) {
        id = row.getCellByName("id").getInt();
        gid = row.getCellByName("gid").getInt();
        quality = row.getCellByName("quality").getInt();
        healthLevel = ConfUtil.getDataLevel(row.getCellByName("healthLevel").getInt());
        weight = row.getCellByName("weight").getInt();
        time = row.getCellByName("time").getInt();
        baseItem = GameUtility.convertStringToList(row.getCellByName("baseItem").getString().replace(";", ","), Integer.class);
        item1 = GameUtility.convertStringToList(row.getCellByName("item1").getString().replace(";", ","), Integer.class);
        item2 = GameUtility.convertStringToList(row.getCellByName("item2").getString().replace(";", ","), Integer.class);
        
        num = row.getCellByName("num").getInt();
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }
    
    @MessageField(name = "id")
    public int getId() {
        return id;
    }
    
    @MessageField(name = "qua")
    public int getQuality() {
        return quality;
    }

    @MessageField(name = "he_lv")
    public int getHealthLevel() {
        return healthLevel;
    }

    @MessageField(name = "w")
    public int getWeight() {
        return weight;
    }
    
    @MessageField(name = "time")
    public int getTime() {
        return time;
    }
    
    @MessageField(name = "ba_it")
    public List<Integer> getBaseItem() {
        return baseItem;
    }

    @MessageField(name = "it1")
    public List<Integer> getItem1() {
        return item1;
    }
    
    @MessageField(name = "it2")
    public List<Integer> getItem2() {
        return item2;
    }
    
    @MessageField(name = "num")
    public Integer getNum() {
        return num;
    }
    
    public List<Reward> randomRewards(){
        List<Reward> rewards = Lists.newArrayList();
        List<Reward> baseRewards = Lists.newArrayList();
        List<Reward> rewards1 = Lists.newArrayList();
        List<Reward> rewards2 = Lists.newArrayList();
        
        for (int index = 0; index < baseItem.size(); index += 3) {
            Reward reward = new Reward(baseItem.get(index), ConfUtil.getDataLevel(baseItem.get(index + 1)), baseItem.get(index + 2));
            baseRewards.add(reward);
        }
        
        RandomElementFactory<Reward> randoms1 = new RandomElementFactory<Reward>();
        RandomElementFactory<Reward> randoms2 = new RandomElementFactory<Reward>();
        for (int index = 0; index < item1.size(); index += 4) {
            Reward reward = new Reward(item1.get(index), ConfUtil.getDataLevel(item1.get(index + 1)), item1.get(index + 2));
            int probs = item1.get(index + 3);
            randoms1.add(reward, probs);
        }
        
        for (int index = 0; index < item2.size(); index += 4) {
            Reward reward = new Reward(item2.get(index), ConfUtil.getDataLevel(item2.get(index + 1)), item2.get(index + 2));
            int probs = item2.get(index + 3);
            randoms2.add(reward, probs);
        }
        rewards1.add(randoms1.get());
        rewards2.add(randoms2.get());
        
        RewardUtil.combine(rewards, rewards1);
        RewardUtil.combine(rewards, rewards2);
        
        return rewards;
    }
}
