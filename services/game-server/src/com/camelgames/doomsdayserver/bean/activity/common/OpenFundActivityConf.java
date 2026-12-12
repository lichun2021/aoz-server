package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

import com.camelgames.doomsdayserver.GameEnums.ActivityStatus;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;

public class OpenFundActivityConf {

    protected ActivityBaseConf base;
    protected int time1;
    protected int time2;
    protected List<OpenFundActivityRewardConf> rulesList = Lists.newArrayList();

    public OpenFundActivityConf(ActivityBaseConf baseConf) {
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
            int level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
            List<Reward> rewards = ConfUtil.parseRewardStr(row.getCellByName("reward").getString());
            rulesList.add(new OpenFundActivityRewardConf(level, rewards));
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
            time1 = row.getCellByName("time1").getInt();
            time2 = row.getCellByName("time2").getInt();
        }
    }

    public class OpenFundActivityRewardConf {

        protected int level;
        protected List<Reward> reward = Lists.newArrayList();

        public OpenFundActivityRewardConf(int level, List<Reward> reward) {
            this.level = level;
            this.reward = reward;
        }

        public int getLevel() {
            return level;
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
        return time1;
    }

    public int getFinishHour() {
        return time2;
    }

    public List<OpenFundActivityRewardConf> getRulesList() {
        return rulesList;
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
