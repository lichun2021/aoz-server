package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.google.common.collect.Lists;
import org.dom4j.Element;

import java.util.List;

public class CommunityActivityConf extends CommonActivityConf {

    private int popTimes;
    private int visible = 0;
    private List<Reward> rewards = Lists.newArrayList();

    @Override
    public void init() {
        parseBaseImage();
    }

    private void parseBaseImage() {
        Element root = base.getXml().getRootElement().element("base_image");
        if (root == null) {
            return;
        }
        List<Element> elements = root.elements();
        for (Element element : elements) {
            Row row = new Row(element);
            this.popTimes = row.getInt("num");
            this.visible = row.getInt("hide", 0);
            this.rewards = ConfUtil.parseRewardStr(row.getString("rewards"));
        }
    }

    public int getPopTimes() {
        return popTimes;
    }

    public int getVisible() {
        return visible;
    }

    public List<Reward> getRewards() {
        return rewards;
    }
}
