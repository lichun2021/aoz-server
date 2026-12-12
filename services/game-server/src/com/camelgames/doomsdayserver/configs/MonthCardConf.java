package com.camelgames.doomsdayserver.configs;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.google.common.collect.Lists;

public class MonthCardConf extends PaymentConf {
    protected List<Reward> rewards;
    protected int gems;
    protected List<Integer> buffs = Lists.newArrayList();

    public MonthCardConf(Row row, int index) {
        super(row, index);
        this.rewards = ConfUtil.parseRewardStr(row.getCellByName("rewards").getString());
        this.gems = row.getCellByName("gems").getInt(0);
        this.buffs = GameUtility.convertStringToList(row.getCellByName("buffs").getString().replace(";", ","), Integer.class);
    }

    public void setRewards(List<Reward> rewards) {
        this.rewards = rewards;
    }

    public List<Reward> getRewards() {
        return Collections.unmodifiableList(rewards);
    }

    public int getGems() {
        return gems;
    }

    public void setGems(int gems) {
        this.gems = gems;
    }

    public List<Integer> getBuffs() {
        return buffs;
    }

    public void setBuffs(List<Integer> buffs) {
        this.buffs = buffs;
    }

    public int getEffectValue(TechEffectType type) {
        int count = 0;
        for (int i = 0; i < buffs.size(); i += 2) {
            if (buffs.get(i) == type.id()) {
                count += buffs.get(i + 1);
            }
        }
        return count;
    }

    public Map<Integer, Integer> getEffectMap() {
        Map<Integer, Integer> map = new HashMap<Integer, Integer>();
        for (int i = 0; i < buffs.size(); i += 2) {
            GameUtility.addAnyValue(map, buffs.get(i), buffs.get(i + 1));
        }
        return map;
    }

}
