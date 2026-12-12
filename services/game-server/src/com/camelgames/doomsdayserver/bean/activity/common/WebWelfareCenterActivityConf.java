package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.google.common.collect.Lists;
import org.dom4j.Element;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class WebWelfareCenterActivityConf extends CommonActivityConf {

    private List<String> channel = Lists.newArrayList();
    private List<Reward> dailyReward = Lists.newArrayList();
    private List<Reward> downloadReward = Lists.newArrayList();

    @Override
    public void init() {
        parseRewards();
    }

    private void parseRewards() {
        Element root = base.getXml().getRootElement().element("task");
        if (root == null) return;

        List<Element> elements = root.elements();
        for (Element element : elements) {
            Row row = new Row(element);
            this.channel = Arrays.stream(row.getString("channel").split(";")).collect(Collectors.toList());
            this.dailyReward = ConfUtil.parseRewardStr(row.getString("first_login"));
            this.downloadReward = ConfUtil.parseRewardStr(row.getString("first_download_client"));
        }
    }

    public List<String> getChannel() {
        return channel;
    }

    public List<Reward> getDailyReward() {
        return dailyReward;
    }

    public List<Reward> getDownloadReward() {
        return downloadReward;
    }
}
