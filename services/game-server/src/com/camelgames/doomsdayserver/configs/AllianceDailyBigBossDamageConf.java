package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewActivityRankRewards;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.messages.MessageBase;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.Lists;

public class AllianceDailyBigBossDamageConf extends MessageBase {


    List<Reward> damageRewards = Lists.newArrayList();
    int damage;

    //保底奖励
    List<Reward> baseRewards = Lists.newArrayList();
    //随机奖励的伤害阈值
    int randomRewardDamage;
    //随机奖励池
    RandomElementFactory<Reward> randomRewardFactory;


    public void init(Row row) {
        damage = row.getCellByName("needDamage").getInt();
        damageRewards = ConfUtil.parseRewardStr(row.getCellByName("damageReward").getString());

        baseRewards = ConfUtil.parseRewardStr(row.getCellByName("baseReward").getString());
        randomRewardDamage = row.getCellByName("needDamage1").getInt(0);

        List<Integer> list = GameUtility.convertStringToList(row.getCellByName("randomReward").getString("").replaceAll(";", ","), Integer.class);
        randomRewardFactory = new RandomElementFactory<>();
        for (int index = 0; index < list.size(); index += 4) {
            int gid = list.get(index);
            int level = ConfUtil.getDataLevel(list.get(index + 1));
            int count = list.get(index + 2);
            int prob = list.get(index + 3);
            randomRewardFactory.add(new Reward(gid, level, count), prob);
        }
    }

    public List<Reward> getDamageFixAndBaseRewards(long d) {
        List<Reward> rewards = new ArrayList<>(getDamageFixRewards(d));

        for (Reward r : this.baseRewards) {
            RewardUtil.combine(rewards, r);
        }

        return rewards;
    }

    private List<Reward> getDamageFixRewards(long d) {
        if (d <= 0) {
            return new ArrayList<Reward>();
        } else {
            long c = (d - 1) / damage + 1;
            int count = (int) Math.min(c, GlobalConf.instance.getMaxAllianceDailyBossDamageRewardCount());
            return count > 1 ? RewardUtil.multiRewards(damageRewards, count) : Collections.unmodifiableList(damageRewards);
        }
    }


    public List<Reward> getDamageRandomRewards(long d) {
        if (d <= 0 || this.randomRewardDamage == 0) {
            return new ArrayList<Reward>();
        } else {
            long c = (d - 1) / this.randomRewardDamage + 1;
            int count = (int) Math.min(c, GlobalConf.instance.getMaxAllianceDailyBossDamageRandomRewardCount());
            List<Reward> rewards = Lists.newArrayList();
            for (int i = 0; i < count; ++i) {
                rewards.add(this.randomRewardFactory.get());
            }
            return rewards;
        }
    }

    public int getRandomRewardDamage() {
        return randomRewardDamage;
    }

    public ViewActivityRankRewards toView() {
        ViewActivityRankRewards view = new ViewActivityRankRewards();
        view.rewards = baseRewards;
        return view;
    }

}
