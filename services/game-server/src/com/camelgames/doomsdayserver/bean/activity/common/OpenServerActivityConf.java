package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

import com.camelgames.doomsdayserver.GameEnums.ActivityStatus;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.OpenServerActType;
import com.camelgames.doomsdayserver.GameEnums.OpenServerStarType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;

public class OpenServerActivityConf {

    protected ActivityBaseConf base;
    protected int beginHour;
    protected int finishHour;
    protected List<OpenServerActivityRuleConf> rulesList = Lists.newArrayList();
    protected List<Reward> totalRewards = Lists.newArrayList();

    public OpenServerActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        parseRules();
        parseTime();
    }

    private void parseRules() {
        Element root = base.getXml().getRootElement().element("rules");
        if (root == null) {
            return;
        }
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);

            int gid = row.getCellByName("quest").getInt(0);
            if (gid == 0)
                return;
            int level = row.getCellByName("star").getInt();
            int count = row.getCellByName("count").getInt(0);
            if (gid == 201326710) {
                count = ConfUtil.getDataLevel(count);
            }
            List<Reward> rewards = ConfUtil.parseRewardStr(row.getCellByName("reward").getString());
            rulesList.add(new OpenServerActivityRuleConf(gid, level, count, rewards));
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
            totalRewards = ConfUtil.parseRewardStr(row.getCellByName("totalRewards").getString());
        }
    }

    public class OpenServerActivityRuleConf {

        protected int gid;
        protected int level;
        protected int count;
        protected List<Reward> reward;

        public OpenServerActivityRuleConf(int gid, int level, int count, List<Reward> reward) {
            this.gid = gid;
            this.level = level;
            this.count = count;
            this.reward = reward;
        }

        public int getGid() {
            return gid;
        }

        public int getLevel() {
            return level;
        }

        public int getCount() {
            return count;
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

    public List<OpenServerActivityRuleConf> getRulesList() {
        return rulesList;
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

    public OpenServerActivityRuleConf getRule(OpenServerActType gid, OpenServerStarType star) {
        for (OpenServerActivityRuleConf rule : rulesList) {
            if (rule.getGid() == gid.id() && rule.getLevel() == star.id()) {
                return rule;
            }
        }
        return null;
    }

    public List<Reward> getTotalRewards() {
        return totalRewards;
    }

    public ActivityExhibitionItem toExhibitonItem(GameLanguage language) {
        if (this.base.isEnable() && this.base.getStatus() == ActivityStatus.Valid) {
            if (!StringUtils.isEmpty(this.base.getIcon()) && !StringUtils.isEmpty(this.base.getTitle(language)) && !StringUtils.isEmpty(this.base.getDesc(language))) {
                String desc = this.base.getDesc(language);
                String title = this.base.getTitle(language);
                ActivityExhibitionItem item = new ActivityExhibitionItem();
                item.background = this.base.getBackGround();
                item.icon = this.base.getIcon();
                item.id = this.base.getId();
                item.startTime = this.base.getBeginTime();
                item.endTime = this.base.getEndTime();
                item.desc = desc;
                item.title = title;
                item.type = this.base.getType().id();
                return item;
            }
        }
        return null;
    }

}
