package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.List;
import java.util.Map;

import org.dom4j.Element;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class WaterMonsterActivityConf {

    protected ActivityBaseConf base;
    protected Map<Integer, WaterMonsterRewardConf> rewards = Maps.newHashMap();
    protected int maxTimes = 0;
    public WaterMonsterActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        this.parseRewardConf();
        parseConstants();
    }

    private void parseRewardConf() {
        Element root = base.getXml().getRootElement().element("task");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            WaterMonsterRewardConf conf = new WaterMonsterRewardConf();
            conf.init(row);
            this.rewards.put(conf.level, conf);         
        }
    }
    private void parseConstants() {
        Element root = base.getXml().getRootElement().element("constants");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            String s = row.getCellByName("maxTimes").getString();
            if (Strings.isNullOrEmpty(s))
                return;
            maxTimes = row.getCellByName("maxTimes").getInt();
        }
    }

    public class WaterMonsterRewardConf {
        int level;
        int proportion;
        List<Integer> reward1List = Lists.newArrayList();
        List<Integer> reward2List = Lists.newArrayList();
        List<Integer> amount2List = Lists.newArrayList();
        List<Integer> killReward1List = Lists.newArrayList();
        List<Integer> killReward2List = Lists.newArrayList();

        public void init(Row row) {
            level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
            proportion = row.getCellByName("proportion").getInt();
            reward1List = GameUtility.convertStringToList(row.getCellByName("reward1").getString().replaceAll(";", ","), Integer.class);
            reward2List = GameUtility.convertStringToList(row.getCellByName("reward2").getString().replaceAll(";", ","), Integer.class);
            amount2List = GameUtility.convertStringToList(row.getCellByName("amount2").getString().replaceAll(";", ","), Integer.class);
            killReward1List = GameUtility.convertStringToList(row.getCellByName("killreward1").getString().replaceAll(";", ","), Integer.class);
            killReward2List = GameUtility.convertStringToList(row.getCellByName("killreward2").getString().replaceAll(";", ","), Integer.class);
        }

        public List<Reward> getKillReward() {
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

        public List<Reward> getDamageReward(long damageScore) {
            List<Reward> list = Lists.newArrayList();
            int count = (int)(damageScore / proportion);
            if (count <= 0)
                return list;
            for (int i = 0; i < reward1List.size(); i += 3) {
                list.add(new Reward(reward1List.get(i), ConfUtil.getDataLevel(reward1List.get(i + 1)), reward1List.get(i + 2) * count));
            }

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

    }

    public long getId() {
        return this.base.getId();
    }

    public boolean isFinished() {
        return Time.nowInt() > this.base.getEndTime();
    }

    public boolean isStarted() {
        return Time.nowInt() > this.base.getBeginTime();
    }

    public ActivityBaseConf getBase() {
        return this.base;
    }

    public Map<Integer, WaterMonsterRewardConf> getRewards() {
        return rewards;
    }
    public int getMaxTimes() {
        return maxTimes;
    }
}
