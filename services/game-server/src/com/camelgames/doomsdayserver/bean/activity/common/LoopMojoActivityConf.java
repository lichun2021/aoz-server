package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.List;

import org.dom4j.Element;

import com.camelgames.doomsdayserver.GameEnums.ActivityStatus;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.google.common.collect.Lists;

public class LoopMojoActivityConf {

    private final String mail_title = "4";
    private final String mail_content = "5";

    protected ActivityBaseConf base;
    protected List<LoopMojoActivityRewardConf> rules = Lists.newArrayList();

    public LoopMojoActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        parseRules();
    }

    private void parseRules() {
        Element root = base.getXml().getRootElement().element("rules");
        if (root == null) {
            return;
        }
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            int lvl = row.getCellByName("level").getInt(0);
            if (lvl == 0)
                return;
            int count = row.getCellByName("count").getInt(0);
            int mojo = row.getCellByName("mojo").getInt();
            List<Reward> rewards = ConfUtil.parseRewardStr(row.getCellByName("reward").getString());
            rules.add(new LoopMojoActivityRewardConf(lvl, count, mojo, rewards));
        }
    }

    public class LoopMojoActivityRewardConf {

        private int level;
        private int count;
        private int mojo;
        private List<Reward> rewards = Lists.newArrayList();

        public LoopMojoActivityRewardConf(int level, int count, int mojo, List<Reward> rewards) {
            this.level = level;
            this.count = count;
            this.mojo = mojo;
            this.rewards = rewards;
        }

        public int getLevel() {
            return level;
        }

        public int getCount() {
            return count;
        }

        public int getMojo() {
            return mojo;
        }

        public List<Reward> getRewards() {
            return rewards;
        }

    }

    public ActivityBaseConf getBase() {
        return base;
    }

    public List<LoopMojoActivityRewardConf> getRules() {
        return rules;
    }

    public long getId() {
        return base.getId();
    }

    public boolean isExhibition() {
        if (base.isEnable() && base.getStatus() == ActivityStatus.Valid && this.base.isViewValid()) {
            return true;
        }
        return false;
    }

    public String getMailTitle(GameLanguage language) {
        return this.base.getl10nText(this.mail_title, language);
    }

    public String getMailContent(GameLanguage language) {
        return this.base.getl10nText(this.mail_content, language);
    }

    public String getText(GameLanguage language) {
        return this.base.getl10nText(ActivityBaseConf.contentTextId, language);
    }

}
