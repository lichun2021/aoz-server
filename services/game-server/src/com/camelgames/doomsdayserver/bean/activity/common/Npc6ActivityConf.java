package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.ArrayList;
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

public class Npc6ActivityConf {

    protected ActivityBaseConf base;
    protected Map<Integer, Npc6ZoneConf> zones = Maps.newHashMap();
    protected List<Npc6RewardConf> rewards = Lists.newArrayList();
    protected int maxTimes = 0;

    public Npc6ActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        this.parseRewardConf();
        this.parseMapConf();
        this.parseConstants();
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

    private void parseRewardConf() {
        Element root = base.getXml().getRootElement().element("task");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Npc6RewardConf conf = new Npc6RewardConf();
            conf.init(new Row(child));
            this.rewards.add(conf);
        }
    }

    private void parseMapConf() {
        Element root = base.getXml().getRootElement().element("mobmap");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Npc6ZoneConf conf = new Npc6ZoneConf();
            conf.init(new Row(child));
            this.zones.put(conf.getZoneID(), conf);
        }
    }

    public class Npc6ZoneConf {

        int zoneID;
        int eventNpcCount;
        String eventNpcPool;

        public void init(Row row) {
            zoneID = row.getCellByName("zoneID").getInt();
            eventNpcCount = row.getCellByName("eventNpcCount").getInt();
            eventNpcPool = row.getCellByName("eventNpcPool").getString();
        }

        public int getZoneID() {
            return zoneID;
        }

        public int getEventNpcCount() {
            return eventNpcCount;
        }

        public String getEventNpcPool() {
            return eventNpcPool;
        }

    }

    public class Npc6RewardConf {

        int level;
        List<Reward> reward1 = Lists.newArrayList();
        RandomElementFactory<Integer> amount2 = new RandomElementFactory<Integer>();
        RandomElementFactory<Reward> reward2 = new RandomElementFactory<Reward>();

        public void init(Row row) {
            level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
            reward1 = ConfUtil.parseRewardStr(row.getCellByName("reward1").getString());

            List<Integer> amount2List = GameUtility.convertStringToList(row.getCellByName("amount2").getString().replaceAll(";", ","), Integer.class);
            for (int index = 0; index < amount2List.size(); index += 2) {
                int count = amount2List.get(index);
                int prob = amount2List.get(index + 1);
                amount2.add(count, prob);
            }

            List<Integer> reward2List = GameUtility.convertStringToList(row.getCellByName("reward2").getString().replaceAll(";", ","), Integer.class);
            for (int index = 0; index < reward2List.size(); index += 4) {
                int gid = reward2List.get(index);
                int level = ConfUtil.getDataLevel(reward2List.get(index + 1));
                int count = reward2List.get(index + 2);
                int prob = reward2List.get(index + 3);

                reward2.add(new Reward(gid, level, count), prob);
            }
        }

        public List<Reward> randomReward() {
            List<Reward> ret = Lists.newArrayList();
            ret.addAll(reward1);
            int count = amount2.get();
            for (int index = 1; index <= count; index++) {
                ret.add(reward2.get());
            }
            return RewardUtil.combine(ret);
        }

        public int getLevel() {
            return level;
        }

    }

    public ActivityBaseConf getBase() {
        return base;
    }

    public Map<Integer, Npc6ZoneConf> getZones() {
        return zones;
    }

    public long getId() {
        return base.getId();
    }

    public boolean isFinished() {
        return Time.nowInt() > this.base.getEndTime();
    }

    public boolean isStarted() {
        return Time.nowInt() > this.base.getBeginTime();
    }

    public int getMaxTimes() {
        return maxTimes;
    }

    public List<Reward> getRewardByLevel(int level) {
        for (Npc6RewardConf conf : this.rewards) {
            if (conf.getLevel() == level)
                return conf.randomReward();
        }
        return new ArrayList<Reward>();
    }

}
