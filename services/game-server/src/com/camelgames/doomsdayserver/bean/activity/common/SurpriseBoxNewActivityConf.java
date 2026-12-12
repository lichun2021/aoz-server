package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;

public class SurpriseBoxNewActivityConf extends CommonActivityConf{
    public static final String rewardMailTitle = "3";
    public static final String rewardMailContent = "4";
    public static final String taskDesc = "5";
    public static final String refreshDesc = "6";
    public static final String popPanelTitle = "7";
    public static final String popPanelContent = "8";
    public static final String outerLink = "9";

    private Map<Integer, SurpriseBoxNewActivityConf.SubTaskConf> subTaskConfMap = Maps.newHashMap();
    private Map<Integer, Integer> subTaskTypeConfMap = Maps.newHashMap();
    private int cityLevel;

    @Override
    public void init() {
        parseSubTasks();
        parseBaseImage();
    }

    private void parseSubTasks() {
        elements("tasks").forEach(e -> {
            Row row = new Row(e);
            SurpriseBoxNewActivityConf.SubTaskConf conf = new SurpriseBoxNewActivityConf.SubTaskConf(row);
            subTaskConfMap.put(conf.taskId, conf);
            subTaskTypeConfMap.put(conf.type.id(), conf.taskId);
        });
    }

    private void parseBaseImage() {
        elements("base_image").forEach(e -> {
            Row row = new Row(e);
            this.cityLevel = ConfUtil.getDataLevel(row.getInt("CityLevel"));
        });
    }

    public class SubTaskConf {

        int taskId;
        TaskTypeEnum type;
        String taskDesc;
        int requireNum;
        int jumpId;
        List<Reward> rewards;

        public SubTaskConf(Row row) {
            this.taskId = row.getInt("taskId");
            this.type = IdEnum.get(TaskTypeEnum.class, row.getInt("type"));
            this.taskDesc = row.getString("taskdesc");
            this.requireNum = row.getInt("requirement");
            this.jumpId = row.getInt("jumpId");
            this.rewards = ConfUtil.parseRewardStr(row.getCellByName("rewards").getString());
        }

        public int getTaskId() {
            return taskId;
        }

        public TaskTypeEnum getType() {
            return type;
        }

        public String getTaskDesc() {
            return taskDesc;
        }

        public int getRequireNum() {
            return requireNum;
        }

        public int getJumpId() {
            return jumpId;
        }

        public List<Reward> getRewards() {
            return rewards;
        }
    }

    public Map<Integer, SubTaskConf> getSubTaskConfMap() {
        return subTaskConfMap;
    }

    public Map<Integer, Integer> getSubTaskTypeConfMap() {
        return subTaskTypeConfMap;
    }

    public int getCityLevel() {
        return cityLevel;
    }
}
