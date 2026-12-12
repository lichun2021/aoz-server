package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.List;
import java.util.Set;

import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

import com.camelgames.doomsdayserver.GameEnums.ActivityStatus;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenPowerActInfo;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.service.OpenPowerActService;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

public class OpenPowerActConf {

    protected ActivityBaseConf base;
    protected int beginHour;
    protected int finishHour;
    protected List<OpenPowerActTaskConf> tasks = Lists.newArrayList();
    protected List<OpenPowerActRankConf> ranks = Lists.newArrayList();

    public OpenPowerActConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        parseTasks();
        parseRanks();
        parseTime();
    }

    private void parseTasks() {
        Element root = base.getXml().getRootElement().element("tasks");
        if (root == null) {
            return;
        }
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);

            long power = row.getCellByName("target").getLong(0);
            if (power == 0)
                return;
            List<Reward> rewards = ConfUtil.parseRewardStr(row.getCellByName("reward").getString());
            tasks.add(new OpenPowerActTaskConf(power, rewards));
        }
    }

    private void parseRanks() {
        Element root = base.getXml().getRootElement().element("ranks");
        if (root == null) {
            return;
        }
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);

            int min = row.getCellByName("min").getInt(0);
            int max = row.getCellByName("max").getInt(0);
            if (min == 0 || max == 0)
                return;
            List<Reward> rewards = ConfUtil.parseRewardStr(row.getCellByName("reward").getString());
            ranks.add(new OpenPowerActRankConf(min, max, rewards));
        }
    }

    private void parseTime() {
        Element root = base.getXml().getRootElement().element("time");
        if (root == null) {
            return;
        }
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            String s = row.getCellByName("time1").getString();
            if (Strings.isNullOrEmpty(s))
                return;
            beginHour = row.getCellByName("time1").getInt();
            finishHour = row.getCellByName("time2").getInt();
        }
    }

    public class OpenPowerActTaskConf {

        protected long power;
        protected List<Reward> reward;

        public OpenPowerActTaskConf(long power, List<Reward> reward) {
            this.power = power;
            this.reward = reward;
        }

        public long getPower() {
            return power;
        }

        public List<Reward> getReward() {
            return reward;
        }

    }

    public class OpenPowerActRankConf {

        protected int min;
        protected int max;
        protected List<Reward> reward;

        public OpenPowerActRankConf(int min, int max, List<Reward> reward) {
            this.min = min;
            this.max = max;
            this.reward = reward;
        }

        public int getMin() {
            return min;
        }

        public int getMax() {
            return max;
        }

        public List<Reward> getReward() {
            return reward;
        }

    }

    public long getId() {
        return base.getId();
    }

    public ActivityBaseConf getBase() {
        return base;
    }

    public boolean isFinished() {
        return Time.nowInt() > this.base.getEndTime();
    }

    public boolean isStarted() {
        return Time.nowInt() > this.base.getBeginTime();
    }

    public int getBeginHour() {
        return beginHour;
    }

    public int getFinishHour() {
        return finishHour;
    }

    public List<OpenPowerActTaskConf> getTasks() {
        return tasks;
    }

    public int getLastRankIdx() {
        Set<Integer> sets = Sets.newHashSet();
        for (OpenPowerActRankConf conf : this.ranks) {
            sets.add(conf.getMin());
            sets.add(conf.getMax());
        }
        return Math.max(0, GameUtility.max(sets));
    }

    public List<Reward> getRankRewards(int rank) {
        List<Reward> list = Lists.newArrayList();
        for (OpenPowerActRankConf conf : this.ranks) {
            if (conf.getMin() <= rank && rank <= conf.getMax()) {
                list.addAll(conf.getReward());
            }
        }
        return list;
    }

    public OpenPowerActTaskConf getTask(long power) {
        for (OpenPowerActTaskConf task : this.tasks) {
            if (task.getPower() == power)
                return task;
        }
        return null;
    }

    public List<OpenPowerActRankConf> getRanks() {
        return ranks;
    }

    public ActivityExhibitionItem toExhibitonItem(GameLanguage language) {
        UserOpenPowerActInfo info = OpenPowerActService.instance.findActInfoByActId(this.getId());
        if (info == null || !info.isTimeValid())
            return null;
        if (this.base.isEnable() && this.base.getStatus() == ActivityStatus.Valid) {
            if (!StringUtils.isEmpty(this.base.getIcon()) && !StringUtils.isEmpty(this.base.getTitle(language)) && !StringUtils.isEmpty(this.base.getDesc(language))) {
                String desc = this.base.getDesc(language);
                String title = this.base.getTitle(language);
                ActivityExhibitionItem item = new ActivityExhibitionItem();
                item.background = this.base.getBackGround();
                item.icon = this.base.getIcon();
                item.id = this.base.getId();
                item.startTime = (int) (info.getStartTime() / Time.Second);
                item.endTime = (int) (info.getEndTime() / Time.Second);
                item.desc = desc;
                item.title = title;
                item.type = this.base.getType().id();
                return item;
            }
        }
        return null;
    }

}
