package com.camelgames.doomsdayserver.configs.blackfriday;

import java.util.List;
import java.util.Map;

import org.dom4j.Element;

import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.Row;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

/**
 * @Title: BigHitConf
 * @ClassName: com.camelgames.doomsdayserver.configs.blackfriday.BigHitConf.java
 * @Description: 黄金暴击活动配置
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-10-14
 */
public class BigHitActivityConf extends CommonActivityConf {

    public BigHitActivityConf() {
    }

    public BigHitActivityConf(ActivityBaseConf conf) {
        this.base = conf;
        this.init();
    }

    private String baseImg;
    private int baseMojo;
    private int broadcastMojoVal;
    private final Map<Integer, BigHitTaskConf> taskMap = Maps.newHashMap();
    private final List<BigHitRateConf> rateConfs = Lists.newArrayList();
    private final Map<Integer, Integer> taskTypeTaskIdMap = Maps.newHashMap();
    private int groupId;
    private int defaultGroupId = 0;//默认的分组Id
    private int theme;//主题


    @Override
    public void init() {
        parseBase();
        parseTask();
        parseHitRate();
        parseGroupId();
    }

    private void parseBase() {
        Element root = base.getXml().getRootElement().element("base_image");
        Element child = (Element) root.elements().get(0);
        Row row = new Row(child);
        baseImg = row.getString("icon");
        baseMojo = row.getInt("baseMojo");
        broadcastMojoVal = row.getInt("broadcastMojoVal");
        theme = row.getInt("theme");
    }

    private void parseTask() {
        Element root = base.getXml().getRootElement().element("tasks");
        if (root == null) return;

        List<Element> childElements = root.elements();
        int size = childElements.size();
        for (int i = 0; i < size; i++) {
            Row row = new Row(childElements.get(i));
            BigHitTaskConf taskConf = new BigHitTaskConf();
            taskConf.init(row);
            taskMap.put(taskConf.getId(), taskConf);
            taskTypeTaskIdMap.put(taskConf.getType(), taskConf.getId());

        }
    }

    private void parseHitRate() {
        Element root = base.getXml().getRootElement().element("crit");
        if (root == null) return;

        List<Element> childElements = root.elements();
        int size = childElements.size();
        for (int i = 0; i < size; i++) {
            Row row = new Row(childElements.get(i));
            BigHitRateConf rateConf = new BigHitRateConf();
            rateConf.init(row);
            rateConfs.add(rateConf);

        }
    }

    private void parseGroupId() {
        Element root = base.getXml().getRootElement().element("match_groups");

        List<Element> elementList = base.getXml().getRootElement().elements();
        if (root == null) return;

        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        for (Element element : childElements) {
            Row row = new Row(element);
            int groupId = row.getCellByName("groupId").getInt();
            String[] serverIds = row.getCellByName("servers").getString().split(",");
            for (String s : serverIds) {
                int serverId = Integer.parseInt(s);
                if (serverId == ConstantConfig.server_id) {
                    this.groupId = groupId;
                    return;
                } else {
                    if (defaultGroupId < groupId) {
                        defaultGroupId = groupId;
                    }
                }

            }
        }

        if (this.groupId == 0) {
            groupId = defaultGroupId;
        }


    }

    public String getBaseImg() {
        return baseImg;
    }

    public Map<Integer, BigHitTaskConf> getTaskMap() {
        return taskMap;
    }

    public List<BigHitRateConf> getRateConfs() {
        return rateConfs;
    }


    public int getBaseMojo() {
        return baseMojo;
    }

    public Map<Integer, Integer> getTaskTypeTaskIdMap() {
        return taskTypeTaskIdMap;
    }

    public int getBroadcastMojoVal() {
        return broadcastMojoVal;
    }

    public int getGroupId() {
        return groupId;
    }

    public int getTheme() {
        return theme;
    }
}
