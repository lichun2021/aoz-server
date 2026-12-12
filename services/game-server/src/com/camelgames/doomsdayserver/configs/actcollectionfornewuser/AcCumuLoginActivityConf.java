package com.camelgames.doomsdayserver.configs.actcollectionfornewuser;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.configs.blackfriday.CumuLoginRuleConf;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import org.dom4j.Element;

/**
 * @Title: CumuLoginActivityConf
 * @ClassName: com.camelgames.doomsdayserver.configs.blackfriday.CumuLoginActivityConf.java
 * @Description: 黑五累登活动配置
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-10-18
 */
public class AcCumuLoginActivityConf extends CommonActivityConf {

    public AcCumuLoginActivityConf() {
    }

    public AcCumuLoginActivityConf(ActivityBaseConf conf) {
        this.base = conf;
        this.init();
    }

    private String baseImg;
    private List<Reward> freeRewards;
    private final Map<Integer, CumuLoginRuleConf> ruleConfMap = Maps.newHashMap();
    private List<CumuLoginRuleConf> ruleConfList = Lists.newArrayList();
    private int theme;

    private int minCityLv ;
    private int durationSecs;

    private Integer canBuyDurationSecs;
    private Integer canTakeFreeDurationSecs;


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

        theme = row.getInt("theme");
        minCityLv = ConfUtil.getDataLevel(row.getInt("minCityLv", 0));

        canTakeFreeDurationSecs = row.getInt("CanTakeFreeDurationDays", 7) * 24*3600;
        canBuyDurationSecs = row.getInt("CanBuyDurationDays", 7) * 24*3600;
        durationSecs = canBuyDurationSecs + 7 *24*3600;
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


    public List<Reward> getFreeRewards() {
        return freeRewards;
    }

    public Map<Integer, CumuLoginRuleConf> getRuleConfMap() {
        return ruleConfMap;
    }

    public List<CumuLoginRuleConf> getRuleConfList() {
        return ruleConfList;
    }



    public int getTheme() {
        return theme;
    }

    public int getMinCityLv() {
        return minCityLv;
    }

    public int getDurationSecs() {
        return durationSecs;
    }

    public Integer getCanTakeFreeDurationSecs() {
        return canTakeFreeDurationSecs;
    }

    public Integer getCanBuyDurationSecs() {
        return canBuyDurationSecs;
    }
}
