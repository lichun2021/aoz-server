package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUraniumWishCardTask;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Range;
import com.google.common.collect.RangeMap;
import com.google.common.collect.TreeRangeMap;

import java.util.List;
import java.util.Map;

public class UraniumWishCardActivityConf extends CommonActivityConf {

    private static final String idx_base_image = "base_image";
    private static final String idx_wishing = "wishing";
    private static final String idx_task = "tasks";
    private static final String idx_wish_count_weight = "wish_count_weight";

    private int broadcastMojoVal;
    private int broadcastUserCount;
    private int shareLimit;
    private int cityLvLimit;
    // 购买支付项以后获得的铀矿(写这里是为了好改动)
    private Reward payRewards;
    private int actDayLen;
    // 每天送许愿次数
    private int dailyTimes;
    private int basicCount;
    private int basicTaskCount;
    private int basicFreeCount;
    private Map<Integer, TaskConf> taskConfMap;
    private RangeMap<Integer, RandomElementFactory<Integer>> randomCountMap;

    @Override
    public ActivityExhibitionItem toExhibitonItem(long userId) {
        ActivityExhibitionItem item = null;
        if (isLevelValid(userId)) {
            item = super.toExhibitonItem(userId);
            // UserUraniumWishCard userCard = UraniumWishCardActivityService.instance.getUserUraniumWishCard(userId, id());
            // if (userCard != null && !userCard.isMail() && userCard.getEndTime() > 0L) {
            //     item = super.toExhibitonItem(userId);
            //     item.endTime = (int) (userCard.getEndTime() / Time.Second);
            // } else if (isDayValid()) {
            //     if (userCard != null && userCard.getEndTime() < Time.nowLong()) {
            //         // 退单用户不展示活动
            //     } else {
            //         item = super.toExhibitonItem(userId);
            //         item.endTime = (int) (endTime() / Time.Second);
            //     }
            // }
        }
        return item;
    }

    @Override
    public void init() {
        parseConf();
        parseWishConf();
        parseTaskConf();
        parseWeightConf();
    }

    private void parseWeightConf() {
        List<Integer> counts = Lists.newArrayList();
        List<String> weights = Lists.newArrayList();
        elements(idx_wish_count_weight).forEach(e -> {
            Row row = new Row(e);
            counts.add(row.getInt("count"));
            weights.add(row.getString("weight"));
        });
        RangeMap<Integer, RandomElementFactory<Integer>> rcwMap = TreeRangeMap.create();
        int left = 0;
        int right = 0;
        for (int idx = 0; idx < weights.size(); idx++) {
            String[] arr = weights.get(idx).split(";");
            RandomElementFactory<Integer> weight = new RandomElementFactory<>();
            for (String w : arr) {
                String[] val = w.split(",");
                weight.add(Integer.valueOf(val[0]), Integer.valueOf(val[1]));
            }
            right = left + 1;
            if (right >= weights.size()) {
                rcwMap.put(Range.atLeast(counts.get(left)), weight);
            } else {
                rcwMap.put(Range.closedOpen(counts.get(left), counts.get(right)), weight);
                left = right;
            }
        }
        this.randomCountMap = rcwMap;
    }

    private void parseTaskConf() {
        Map<Integer, TaskConf> taskConfMap = Maps.newHashMap();
        elements(idx_task).forEach(e -> {
            TaskConf taskConf = new TaskConf(new Row(e));
            taskConfMap.put(taskConf.getId(), taskConf);
        });
        this.taskConfMap = taskConfMap;
    }

    private void parseWishConf() {
        elements(idx_wishing).forEach(e -> {
            Row row = new Row(e);
            this.dailyTimes = row.getInt("daily_times");
            this.basicCount = row.getInt("count");
            this.basicTaskCount = row.getInt("task_count");
        });
    }

    private void parseConf() {
        elements(idx_base_image).forEach(e -> {
            Row row = new Row(e);
            this.broadcastMojoVal = row.getInt("broadcastMojoVal");
            this.broadcastUserCount = row.getInt("broadcastUserCount");
            this.shareLimit = row.getInt("shareLimit");
            this.cityLvLimit = row.getInt("cityLevel");
            this.payRewards = new Reward(GlobalType.itemMagicCrystal, row.getInt("pay_rewards"));
            this.actDayLen = row.getInt("act_day");
            this.basicFreeCount = row.getInt("free_count");
        });
    }

    public boolean isLevelValid(long id) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(id);
        return user.getCityLevel() + 1 >= cityLvLimit;
    }

    // 活动剩余天数是否满足
    public boolean isDayValid() {
        // return getBase().getEndTime() * Time.Second - Time.startOfDay(Time.nowLong()) > getActDayLen() * Time.Day;
        return true;
    }

    public int getCurrentDay() {
        return (int) (Time.getDaysToNow((int) (Time.startOfDay(this.base.getBeginTime() * Time.Second) / Time.Second)) + 1);
    }

    public int getBroadcastMojoVal() {
        return broadcastMojoVal;
    }

    public int getBroadcastUserCount() {
        return broadcastUserCount;
    }

    public int getShareLimit() {
        return shareLimit;
    }

    public int getCityLvLimit() {
        return cityLvLimit;
    }

    public Reward getPayRewards() {
        return payRewards;
    }

    public int getActDayLen() {
        return actDayLen;
    }

    // 停止购买许愿卡的时间
    public long endTime() {
        return this.getBase().getEndTime() * Time.Second - this.getActDayLen() * Time.Day;
    }

    // 可以购买许愿卡的时间
    public boolean isTimeValid(long now) {
        return this.getBase().getBeginTime() * Time.Second <= now && now < this.endTime();
    }

    public int getDailyTimes() {
        return dailyTimes;
    }

    public int getBasicCount() {
        return basicCount;
    }

    public int getBasicTaskCount() {
        return basicTaskCount;
    }

    public int getBasicFreeCount() {
        return basicFreeCount;
    }

    public RandomElementFactory<Integer> getRandomCount(int count) {
        return randomCountMap.get(count);
    }

    public Map<Integer, TaskConf> getTaskConfMap() {
        return taskConfMap;
    }

    public TaskConf getTaskConf(int taskId) {
        return taskConfMap.get(taskId);
    }

    public static class TaskConf {
        private final int id;
        private final int type;
        // 任务目标值
        private final int target;
        private final int jumpId;
        // 奖励的许愿次数
        private final int rewardTimes;

        public ViewUraniumWishCardTask toView(ActivityBaseConf base, GameEnums.GameLanguage lan) {
            ViewUraniumWishCardTask view = new ViewUraniumWishCardTask();
            view.id = id;
            view.type = type;
            view.desc = base.getl10nText(String.valueOf(type), lan);
            view.target = target;
            view.jumpId = jumpId;
            view.rewardTimes = rewardTimes;
            return view;
        }

        public TaskConf(Row row) {
            this.id = row.getInt("taskId");
            this.type = row.getInt("type");
            this.target = row.getInt("requirement");
            this.jumpId = row.getInt("JumpID");
            this.rewardTimes = row.getInt("rewardTimes");
        }

        public int getId() {
            return id;
        }

        public int getType() {
            return type;
        }

        public int getTarget() {
            return target;
        }

        public int getJumpId() {
            return jumpId;
        }

        public int getRewardTimes() {
            return rewardTimes;
        }

        @Override
        public String toString() {
            return "TaskConf{" +
                    "id=" + id +
                    ", type=" + type +
                    ", target=" + target +
                    ", jumpId=" + jumpId +
                    ", rewardTimes=" + rewardTimes +
                    '}';
        }
    }
}
