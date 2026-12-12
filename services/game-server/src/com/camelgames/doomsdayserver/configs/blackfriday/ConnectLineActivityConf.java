package com.camelgames.doomsdayserver.configs.blackfriday;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.configs.MailExtConf;
import com.camelgames.doomsdayserver.configs.MailExtConf.MailPicture;
import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

/**
 * @ClassName BlackFridayConnectConf
 * @BelongPackage com.camelgames.doomsdayserver.configs.blackfriday
 * @Description: 黑五连线配置
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2021/10/12
 * @Version V1.1.0
 */
public class ConnectLineActivityConf extends CommonActivityConf {

    public ConnectLineActivityConf() {
    }

    public ConnectLineActivityConf(ActivityBaseConf conf) {
        this.base = conf;
        this.init();
    }

    private String baseImg;
    private int type;
    private final Map<Integer, ConnectLineTaskConf> taskMap = Maps.newHashMap();
    private final List<ConnectLineTaskConf> taskConfList = Lists.newArrayList();
    private final Map<Integer, ConnectLineLineConf> lineMap = Maps.newHashMap();
    private final List<ConnectLineLineConf> lineConfList = Lists.newArrayList();
    private final Map<Integer, ConnectLineProcessConf> processMap = Maps.newHashMap();
    private final Map<Integer, List<Integer>> taskTypeTaskId1Map = Maps.newHashMap();
    private final Map<Integer, List<Integer>> taskTypeTaskId2Map = Maps.newHashMap();
    private final Map<Integer, List<Integer>> taskTypeTaskId3Map = Maps.newHashMap();
    private final Map<Integer, List<Integer>> taskTypeTaskId4Map = Maps.newHashMap();
    private final Map<Integer, List<Integer>> taskTypeTaskId5Map = Maps.newHashMap();
    private List<Integer> lvlRewardKeys = Lists.newArrayList();
    private int minTaskId = 10001;
    private int theme;
    private int maxStage = 1;
    // 配套活动
    private long relyActivityId;
    // 1:此活动不在活动中心显示
    private int visible = 0;
    // 指定邮件的icon和banner
    private MailExtConf mailExtConf;


    @Override
    public void init() {
        parseBase();
        parseTask();
        parseLine();
        parseProcess();
    }

    private void parseBase() {
        Element root = base.getXml().getRootElement().element("base_image");
        Element child = (Element) root.elements().get(0);
        Row row = new Row(child);
        baseImg = row.getString("icon");
        type = row.getInt("type");
        theme = row.getInt("theme");
        visible = row.getInt("hide", 0);
        MailExtConf mailExtConf = new MailExtConf();
        String iconName = row.getCellByName("icon_name").getString("");
        if (StringUtils.isNotBlank(iconName)) {
            MailPicture iconConf = new MailPicture();
            iconConf.setName(iconName);
            iconConf.setSize(row.getCellByName("icon_size").getInt());
            iconConf.setPosition(row.getCellByName("icon_position").getString());
            mailExtConf.icon = iconConf;
        }
        String bannerName = row.getCellByName("banner_name").getString("");
        if (StringUtils.isNotBlank(bannerName)) {
            MailPicture bannerConf = new MailPicture();
            bannerConf.setName(bannerName);
            mailExtConf.banner = bannerConf;
        }
        if (mailExtConf.icon != null || mailExtConf.banner != null) {
            this.mailExtConf = mailExtConf;
        }
    }

    private void parseTask() {
        Element root = base.getXml().getRootElement().element("tasks");
        if (root == null) return;

        List<Element> childElements = root.elements();
        int size = childElements.size();
        for (int i = 0; i < size; i++) {
            Row row = new Row(childElements.get(i));
            ConnectLineTaskConf taskConf = new ConnectLineTaskConf();
            taskConf.init(row);
            taskMap.put(taskConf.getId(), taskConf);
            taskConfList.add(taskConf);

            int caseNum = taskConf.getId() / 10000;

            switch (caseNum) {
                case 1:
                    putInTaskTypeMap(taskTypeTaskId1Map, taskConf);
                    break;
                case 2:
                    putInTaskTypeMap(taskTypeTaskId2Map, taskConf);
                    break;
                case 3:
                    putInTaskTypeMap(taskTypeTaskId3Map, taskConf);
                    break;
                case 4:
                    putInTaskTypeMap(taskTypeTaskId4Map, taskConf);
                    break;
                case 5:
                    putInTaskTypeMap(taskTypeTaskId5Map, taskConf);
                    break;
                default:
                    LoggerService.error("Connect line canot find the conf map ");
                    throw new RuntimeException();

            }


            if (taskConf.getId() < minTaskId) {
                minTaskId = taskConf.getId();
            }


        }

        maxStage = taskConfList.size() / 16;
    }

    private void putInTaskTypeMap(Map<Integer, List<Integer>> taskTypeTaskIdMap, ConnectLineTaskConf taskConf) {
        if (taskTypeTaskIdMap.get(taskConf.getType()) == null) {
            List<Integer> taskIds = Lists.newArrayList();
            taskIds.add(taskConf.getId());
            taskTypeTaskIdMap.put(taskConf.getType(), taskIds);
        } else {
            List<Integer> taskIds = taskTypeTaskIdMap.get(taskConf.getType());
            taskIds.add(taskConf.getId());
            taskTypeTaskIdMap.put(taskConf.getType(), taskIds);
        }
    }

    private void parseLine() {
        Element root = base.getXml().getRootElement().element("line_rewards");
        if (root == null) return;


        List<Element> childElements = root.elements();
        int size = childElements.size();
        for (int i = 0; i < size; i++) {
            Row row = new Row(childElements.get(i));
            ConnectLineLineConf lineConf = new ConnectLineLineConf();
            lineConf.init(row);
            lineMap.put(lineConf.getId(), lineConf);
            lineConfList.add(lineConf);

        }


    }

    private void parseProcess() {
        Element root = base.getXml().getRootElement().element("progress_reward");
        if (root == null) return;


        List<Element> childElements = root.elements();
        int size = childElements.size();
        for (int i = 0; i < size; i++) {
            Row row = new Row(childElements.get(i));
            ConnectLineProcessConf processConf = new ConnectLineProcessConf();
            processConf.init(row);
            processMap.put(processConf.getNum(), processConf);
            lvlRewardKeys.add(processConf.getNum());
        }
        Collections.sort(lvlRewardKeys);
        lvlRewardKeys = Collections.unmodifiableList(lvlRewardKeys);
    }

    public String getBaseImg() {
        return baseImg;
    }

    public Map<Integer, ConnectLineTaskConf> getTaskMap() {
        return taskMap;
    }

    public Map<Integer, ConnectLineLineConf> getLineMap() {
        return lineMap;
    }

    public Map<Integer, ConnectLineProcessConf> getProcessMap() {
        return processMap;
    }

    public Map<Integer, List<Integer>> getTaskTypeTaskIdMap(int curStage) {
        switch (curStage) {
            case 1:
                return taskTypeTaskId1Map;
            case 2:
                return taskTypeTaskId2Map;
            case 3:
                return taskTypeTaskId3Map;
            case 4:
                return taskTypeTaskId4Map;
            case 5:
                return taskTypeTaskId5Map;
        }
        return taskTypeTaskId1Map;
    }

    public int getType() {
        return type;
    }

    public List<ConnectLineTaskConf> getTaskConfList() {
        return taskConfList;
    }

    public List<ConnectLineLineConf> getLineConfList() {
        return lineConfList;
    }

    public int getMinTaskId() {
        return minTaskId;
    }

    public List<Integer> getLvlRewardKeys() {
        return lvlRewardKeys;
    }

    public int getTheme() {
        return theme;
    }

    public long getRelyActivityId() {
        return relyActivityId;
    }

    public void setRelyActivityId(long relyActivityId) {
        this.relyActivityId = relyActivityId;
    }

    public int getMaxStage() {
        return maxStage;
    }

    public int getVisible() {
        return visible;
    }

    public MailExtConf getMailExtConf() {
        return mailExtConf;
    }
}
