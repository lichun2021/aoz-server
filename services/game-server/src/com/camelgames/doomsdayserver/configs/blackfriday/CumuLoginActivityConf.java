package com.camelgames.doomsdayserver.configs.blackfriday;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.dom4j.Element;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.configs.Row;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

/**
 * @Title: CumuLoginActivityConf
 * @ClassName: com.camelgames.doomsdayserver.configs.blackfriday.CumuLoginActivityConf.java
 * @Description: 黑五累登活动配置
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-10-18
 */
public class CumuLoginActivityConf extends CommonActivityConf {

    public CumuLoginActivityConf() {
    }

    public CumuLoginActivityConf(ActivityBaseConf conf) {
        this.base = conf;
        this.init();
    }

    private String baseImg;
    private LocalDateTime buyEndDateTime;
    private List<Reward> freeRewards;
    private final Map<Integer, CumuLoginRuleConf> ruleConfMap = Maps.newHashMap();
    private List<CumuLoginRuleConf> ruleConfList = Lists.newArrayList();
    private String str;
    private String takeEndTimeStr;
    private int theme;


    @Override
    public void init() {
        parseBase();
        parseRule();
    }

    private void parseBase() {
        Element root = base.getXml().getRootElement().element("base_image");
        Element child = (Element) root.elements().get(0);
        Row row = new Row(child);
        baseImg = row.getString("icon");

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String buyEndTimeStr = row.getString("EndTime");
        buyEndDateTime = LocalDateTime.parse(buyEndTimeStr, dtf);
        str = buyEndTimeStr;

        takeEndTimeStr = row.getString("TakeEndTime", "2021-11-30 00:00:00");
        theme = row.getInt("theme");
    }

    private void parseRule() {
        Element root = base.getXml().getRootElement().element("reward");
        if (root == null) return;

        List<Element> childElements = root.elements();
        int size = childElements.size();
        for (int i = 0; i < size; i++) {
            Row row = new Row(childElements.get(i));
            CumuLoginRuleConf ruleConf = new CumuLoginRuleConf();
            ruleConf.init(row);
            ruleConfMap.put(ruleConf.getDay(), ruleConf);
            ruleConfList.add(ruleConf);
        }

        freeRewards = ruleConfMap.get(0).getRewards();

        ruleConfList = Collections.unmodifiableList(ruleConfList);
    }

    public String getBaseImg() {
        return baseImg;
    }


    public LocalDateTime getBuyEndDateTime() {
        return buyEndDateTime;
    }

    public List<Reward> getFreeRewards() {
        return freeRewards;
    }

    public Map<Integer, CumuLoginRuleConf> getRuleConfMap() {
        return ruleConfMap;
    }

    public List<CumuLoginRuleConf> getRuleConfList() {
        return ruleConfList;
    }

    public String getStr() {
        return str;
    }

    public String getTakeEndTimeStr() {
        return takeEndTimeStr;
    }

    public int getTheme() {
        return theme;
    }
}
