package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.Lists;

public class SummonMonsterRewardConf {

    int gid;
    int level;
    int proportion;
    List<Integer> reward1List = Lists.newArrayList();
    List<Integer> reward2List = Lists.newArrayList();
    List<Integer> amount2List = Lists.newArrayList();
    List<Integer> killReward1List = Lists.newArrayList();
    List<Integer> killReward2List = Lists.newArrayList();

    public void init(Row row) {
        gid = row.getCellByName("GID").getInt();
        level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
        proportion = row.getCellByName("proportion").getInt();
        reward1List = GameUtility.convertStringToList(row.getCellByName("reward1").getString().replaceAll(";", ","), Integer.class);
        reward2List = GameUtility.convertStringToList(row.getCellByName("reward2").getString().replaceAll(";", ","), Integer.class);
        amount2List = GameUtility.convertStringToList(row.getCellByName("amount2").getString().replaceAll(";", ","), Integer.class);
        killReward1List = GameUtility.convertStringToList(row.getCellByName("killreward1").getString().replaceAll(";", ","), Integer.class);
        killReward2List = GameUtility.convertStringToList(row.getCellByName("killreward2").getString().replaceAll(";", ","), Integer.class);
    }

    private List<Reward> getKillReward() {
        List<Reward> list = Lists.newArrayList();
        RandomElementFactory<Integer> factory1 = new RandomElementFactory<Integer>();
        for (int i = 0; i < killReward2List.size(); i += 2) {
            factory1.add(killReward2List.get(i), killReward2List.get(i + 1));
        }
        RandomElementFactory<Reward> factory2 = new RandomElementFactory<Reward>();
        for (int i = 0; i < killReward1List.size(); i += 4) {
            factory2.add(new Reward(killReward1List.get(i), ConfUtil.getDataLevel(killReward1List.get(i + 1)), killReward1List.get(i + 2)), killReward1List.get(i + 3));
        }
        int rdmCount = factory1.get();
        for (int i = 0; i < rdmCount; i++) {
            Reward rdm = factory2.get();
            list.add(new Reward(rdm.getId(), rdm.getLevel(), rdm.getCount()));
        }
        return RewardUtil.combine(list);
    }

    private List<Reward> getDamageReward(int count) {
        List<Reward> list = Lists.newArrayList();
        if (count <= 0)
            return list;
        RandomElementFactory<Reward> factory3 = new RandomElementFactory<Reward>();
        for (int i = 0; i < reward1List.size(); i += 4) {
            factory3.add(new Reward(reward1List.get(i), ConfUtil.getDataLevel(reward1List.get(i + 1)), reward1List.get(i + 2) * count), reward1List.get(i + 3));
        }
        list.add(factory3.get());

        RandomElementFactory<Integer> factory1 = new RandomElementFactory<Integer>();
        for (int i = 0; i < amount2List.size(); i += 2) {
            factory1.add(amount2List.get(i), amount2List.get(i + 1));
        }
        RandomElementFactory<Reward> factory2 = new RandomElementFactory<Reward>();
        for (int i = 0; i < reward2List.size(); i += 4) {
            factory2.add(new Reward(reward2List.get(i), ConfUtil.getDataLevel(reward2List.get(i + 1)), reward2List.get(i + 2)), reward2List.get(i + 3));
        }
        for (int size = 0; size < count; size++) {
            int rdmCount = factory1.get();
            for (int i = 0; i < rdmCount; i++) {
                Reward rdm = factory2.get();
                list.add(new Reward(rdm.getId(), rdm.getLevel(), rdm.getCount()));
            }
        }
        return RewardUtil.combine(list);
    }

    public static List<Reward> getKillReward(int gid, int level) {
        List<Reward> list = Lists.newArrayList();
        for (SummonMonsterRewardConf conf : ConfigManager.getInstance().getSummonMonsterRewardConfs()) {
            if (conf.level == level && conf.gid == gid) {
                list.addAll(conf.getKillReward());
            }
        }
        return list;
    }

    public static List<Reward> getDamageReward(int gid, int level, long damagePersent) {
        List<Reward> list = Lists.newArrayList();

        SummonMonsterDamageConf damageConf = null;
        for (SummonMonsterDamageConf conf : ConfigManager.getInstance().getSummonMonsterDamageConfList()) {
            if (conf.getGid() == gid && conf.getLevel() == level) {
                if (damagePersent >= conf.getMinDamage()) {
                    damageConf = conf;
                    break;
                }
            }
        }
        if (damageConf != null) {
            for (SummonMonsterRewardConf conf : ConfigManager.getInstance().getSummonMonsterRewardConfs()) {
                if (conf.level == level && conf.gid == gid) {
                    list.addAll(conf.getDamageReward(damageConf.getRewardCount()));
                }
            }
        }
        return list;
    }

    public static List<Reward> getMinReward(long userId) {
        return MonsterMinRewardConf.getMinReward(userId, ConfigManager.getInstance().getSummonMonsterMinRewardConfs());
    }

}
