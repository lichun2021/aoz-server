package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;
public class SurpriseBoxActivityConf extends CommonActivityConf {

    public static final String popPanelText = "3";
    public static final String rewardMailTitle = "4";
    public static final String rewardMailContent = "5";
    public static final String outerLink = "6";

    private Map<Integer, SubTaskConf> subTaskConfMap = Maps.newHashMap();
    private Map<Integer, Integer> subTaskTypeConfMap = Maps.newHashMap();

    private SubChestReward subChestReward;
    private int cityLevel;
    private int days;

    @Override
    public void init() {
        parseSubTasks();
        parseChestRewards();
        parseBaseImage();
    }

    private void parseSubTasks() {
        elements("tasks").forEach(e -> {
            Row row = new Row(e);
            SubTaskConf conf = new SubTaskConf(row);
            subTaskConfMap.put(conf.taskId, conf);
            subTaskTypeConfMap.put(conf.type.id(), conf.taskId);
        });
    }

    private void parseChestRewards() {
        elements("chest_reward").forEach(e -> {
            Row row = new Row(e);
            SubChestReward chestReward = new SubChestReward(row);
            this.subChestReward = chestReward;
        });
    }

    private void parseBaseImage() {
        elements("base_image").forEach(e -> {
            Row row = new Row(e);
            this.cityLevel = ConfUtil.getDataLevel(row.getInt("citylevel"));
            this.days = row.getInt("days");
        });
    }

    public Map<Integer, SubTaskConf> getSubTaskConfMap() {
        return subTaskConfMap;
    }

    public Map<Integer, Integer> getSubTaskTypeConfMap() {
        return subTaskTypeConfMap;
    }

    public SubChestReward getSubChestReward() {
        return subChestReward;
    }

    public int getCityLevel() {
        return cityLevel;
    }

    public int getDays() {
        return days;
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

    public class SubChestReward {
        int token;
        RandomElementFactory<Reward> randomReward;
        int expired;
        List<Reward> showRewards;

        public SubChestReward(Row row) {
            this.token = row.getInt("token");
            this.randomReward = new RandomElementFactory<Reward>();
            this.showRewards = Lists.newArrayList();
            List<Integer> list = GameUtility.convertStringToList(row.getCellByName("reward").getString().replaceAll(";", ","), Integer.class);
            for (int index = 0; index < list.size(); index += 4) {
                int gid = list.get(index);
                int level = ConfUtil.getDataLevel(list.get(index + 1));
                int count = list.get(index + 2);
                int prob = list.get(index + 3);
                randomReward.add(new Reward(gid, level, count), prob);
                showRewards.add(new Reward(gid, level, count));
            }
            this.expired = row.getInt("expired");
        }

        public int getToken() {
            return token;
        }

        public RandomElementFactory<Reward> getRandomReward() {
            return randomReward;
        }

        public int getExpired() {
            return expired;
        }

        public List<Reward> getShowRewards() {
            return showRewards;
        }
    }
}
