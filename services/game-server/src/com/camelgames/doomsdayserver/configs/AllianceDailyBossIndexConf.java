package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.Lists;

public class AllianceDailyBossIndexConf extends MessageBase {
    int index;
    int level; //仅仅是显示用，没有实际含义
    int bossId;
    long power;
    List<AllianceDailyBossHpConf> hpConfs = Lists.newArrayList();

    List<Reward> damageRewards = Lists.newArrayList();
    int damage;
    int nextIndex;

    List<Reward> baseRewards = Lists.newArrayList(); //保底奖励
    int randomRewardDamage; //随机奖励的伤害阈值
    RandomElementFactory<Reward> randomRewardFactory; //随机奖励池

    public void init(Row row) {
        index = row.getCellByName("index").getInt();
        level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
        bossId = row.getCellByName("bossid").getInt();
        power = row.getCellByName("BOSSpower").getLong(0);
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

    public int getRandomRewardDamage() {
        return randomRewardDamage;
    }

    @MessageField(name = "ind")
    public int getIndex() {
        return index;
    }

    @MessageField(name = "lv")
    public int getLevel() {
        return level;
    }

    @MessageField(name = "gid")
    public int getBossId() {
        return bossId;
    }

    @MessageField(name = "p")
    public long getPower() {
        return power;
    }

    @MessageField(name = "hp_confs")
    public List<AllianceDailyBossHpConf> getConfs() {
        return hpConfs;
    }

    public void addHpConf(AllianceDailyBossHpConf conf) {
        hpConfs.add(conf);
    }

    public void check() {
        Assertion.isTrue(hpConfs.size() > 0, "allianceDailyBossIndexConf error! no hp conf! index=%d", index);
        Assertion.isTrue(hpConfs.get(hpConfs.size() - 1).getHpPercent() == 0, "allianceDailyBossIndexConf error! last conf hp not 0! index=%d", index);
        for (int i = 0; i < hpConfs.size() - 1; ++i) {
            AllianceDailyBossHpConf conf1 = hpConfs.get(i);
            AllianceDailyBossHpConf conf2 = hpConfs.get(i + 1);
            Assertion.isTrue(conf1.getHpPercent() > conf2.getHpPercent(), "allianceDailyBossIndexConf error! index=%d  hp1=%d hp2=%d", index,
                    conf1.getHpPercent(), conf2.getHpPercent());
        }
    }

    public List<Reward> getDamageFixAndBaseRewards(long d) {
        List<Reward> rewards = new ArrayList<>(getDamageFixRewards(d));
        
        for (Reward r: this.baseRewards) {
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

    public List<AllianceDailyBossHpConf> getAvailableHpConfs(double oldHpPercent, double newHpPercent) {
        int oldIndex = this.hpConfs.size();
        int newIndex = this.hpConfs.size();
        for (int index = 0; index < hpConfs.size(); index++) {
            if (oldIndex == hpConfs.size() && hpConfs.get(index).getHpPercent() < oldHpPercent) {
                oldIndex = index;
            }
            if (hpConfs.get(index).getHpPercent() < newHpPercent) {
                newIndex = index;
                break;
            }
        }
        return Collections.unmodifiableList(hpConfs.subList(oldIndex, newIndex));
    }

    public int getNextIndex() {
        return nextIndex;
    }

    public void setNextIndex(int nextIndex) {
        this.nextIndex = nextIndex;
    }

}
