package com.camelgames.doomsdayserver.bean.activity.common;

import java.text.MessageFormat;
import java.util.List;
import java.util.Map;

import org.dom4j.Element;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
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

public class VisitNpcActivityConf {

    private final String activityTitleId = "6";
    private final String timeId = "7";
    private final String mailTitleId = "8";
    private final String mailContentId = "9";

    protected ActivityBaseConf base;
    protected Map<Integer, VisitNpcZoneConf> zones = Maps.newHashMap();
    protected List<VisitNpcRewardConf> rewards = Lists.newArrayList();
    protected int maxTimes = 50;

    public VisitNpcActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        this.parseRewardConf();
        this.parseMapConf();
        this.parseConstants();
    }

    private void parseRewardConf() {
        Element root = base.getXml().getRootElement().element("task");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            VisitNpcRewardConf conf = new VisitNpcRewardConf();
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
            VisitNpcZoneConf conf = new VisitNpcZoneConf();
            conf.init(new Row(child));
            this.zones.put(conf.getZoneID(), conf);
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

    public class VisitNpcZoneConf {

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

    public class VisitNpcRewardConf {

        int minLv;
        int maxLv;
        RandomElementFactory<Reward> rewards = new RandomElementFactory<Reward>();
        RandomElementFactory<Integer> counts = new RandomElementFactory<Integer>();

        public void init(Row row) {
            minLv = ConfUtil.getDataLevel(row.getCellByName("min_lv").getInt());
            maxLv = ConfUtil.getDataLevel(row.getCellByName("max_lv").getInt());

            List<Integer> rewardList = GameUtility.convertStringToList(row.getCellByName("Reward1").getString().replaceAll(";", ","), Integer.class);
            for (int index = 0; index < rewardList.size(); index += 4) {
                int gid = rewardList.get(index);
                int level = ConfUtil.getDataLevel(rewardList.get(index + 1));
                int count = rewardList.get(index + 2);
                int prob = rewardList.get(index + 3);

                rewards.add(new Reward(gid, level, count), prob);
            }

            List<Integer> countList = GameUtility.convertStringToList(row.getCellByName("Count1").getString().replace(";", ","), Integer.class);
            for (int index = 0; index < countList.size(); index += 2) {
                int count = countList.get(index);
                int prob = countList.get(index + 1);
                counts.add(count, prob);
            }
        }

        public int getMinLv() {
            return minLv;
        }

        public int getMaxLv() {
            return maxLv;
        }

        public List<Reward> randoms() {
            List<Reward> ret = Lists.newArrayList();
            int count = counts.get();
            for (int index = 1; index <= count; index++) {
                ret.add(rewards.get());
            }
            return RewardUtil.combine(ret);
        }

    }

    public ActivityBaseConf getBase() {
        return base;
    }

    public Map<Integer, VisitNpcZoneConf> getZones() {
        return zones;
    }

    public List<VisitNpcRewardConf> getRewards() {
        return rewards;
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

    public VisitNpcRewardConf getRewardByLevel(int level) {
        for (VisitNpcRewardConf conf : this.rewards) {
            if (conf.getMinLv() <= level && conf.getMaxLv() >= level)
                return conf;
        }
        return null;
    }

    public String getMailTitle(GameLanguage language) {
        return base.getl10nText(mailTitleId, language);
    }

    public String getMailContent(GameLanguage language) {
        String msg = base.getl10nText(mailContentId, language);
        String npcName = getNpcName(language);
        String time2 = base.getl10nText(timeId, language);
        return MessageFormat.format(msg, npcName, time2);
    }

    public String getNpcName(GameLanguage language) {
        return base.getl10nText(activityTitleId, language);
    }

    public int getMaxTimes() {
        return maxTimes;
    }

}
