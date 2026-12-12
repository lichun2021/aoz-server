package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.ActivityStatus;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class OpenWishActivityConf {

    protected ActivityBaseConf base;
    protected int time1;
    protected int time2;
    protected int time3;
    protected List<OpenWishActivityRewardConf> rulesList = Lists.newArrayList();

    private final String mail_title = "4";
    private final String mail_content = "5";

    public OpenWishActivityConf(ActivityBaseConf baseConf) {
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
            int level = row.getCellByName("level").getInt(0);
            if (level == 0)
                return;
            int cost = row.getCellByName("cost").getInt(0);

            Map<Integer, Integer> rewards = GameUtility.convertListStringToMap(row.getCellByName("reward").getString().trim().replace(";", ","));
            rulesList.add(new OpenWishActivityRewardConf(level, cost, rewards));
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
            time3 = row.getCellByName("time3").getInt(0);
        }
    }

    public class OpenWishActivityRewardConf {

        protected int level;
        protected int cost;
        protected Map<Integer, Integer> rewards = Maps.newHashMap();

        public OpenWishActivityRewardConf(int level, int cost, Map<Integer, Integer> rewards) {
            this.level = level;
            this.cost = cost;
            this.rewards = rewards;
        }

        public int getLevel() {
            return level;
        }

        public int getCost() {
            return cost;
        }

        public Map<Integer, Integer> getRewards() {
            return rewards;
        }

        public int min() {
            return GameUtility.min(rewards.keySet());
        }

        public int max() {
            return GameUtility.max(rewards.keySet());
        }

        public int randomMojo() {
            RandomElementFactory<Integer> fac = new RandomElementFactory();
            for (Entry<Integer, Integer> ent : rewards.entrySet()) {
                fac.add(ent.getKey(), ent.getValue());
            }
            return fac.get();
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
    
    public int getShowHour() {
        return time3;
    }

    public List<OpenWishActivityRewardConf> getRulesList() {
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

    public String getMailTitle(GameLanguage language) {
        return this.base.getl10nText(this.mail_title, language);
    }

    public String getMailContent(GameLanguage language) {
        return this.base.getl10nText(this.mail_content, language);
    }

}
