package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserCollectHeroAct;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCollectHeroAction;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCollectHeroActionReward;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCollectHeroRecord;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.CollectHeroActivityService;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class CollectHeroActivityConf extends CommonActivityConf {

    // 活动开启等级
    private int cityLvLimit = 3;
    // 活动持续7天
    private int durationDay = 7;
    private int serverDay = 30;
    private Map<Integer, HeroGroupConf> heroGroupMap;
    private Map<Integer, TaskConf> taskMap;
    private int groupMaxProgress;
    private int actionMaxProgress;
    private List<Reward> collectReward;
    private List<Reward> taskReward;

    public int getCityLvLimit() {
        return cityLvLimit;
    }

    public boolean isValidLevel(int userCityLevel) {
        return userCityLevel + 1 >= cityLvLimit;
    }

    public int getDurationDay() {
        return durationDay;
    }

    public int getServerDay() {
        return serverDay;
    }

    public Map<Integer, HeroGroupConf> getHeroGroupMap() {
        return heroGroupMap;
    }

    public HeroGroupConf getHeroGroupConf(int groupId) {
        return heroGroupMap.get(groupId);
    }

    public Map<Integer, TaskConf> getTaskMap() {
        return taskMap;
    }

    public TaskConf getTaskConf(int taskId) {
        return taskMap.get(taskId);
    }

    public TaskConf getTaskConfByHeroGid(int heroGid) {
        Optional<TaskConf> taskConfOpt = taskMap.values().stream().filter(conf -> {
            return conf.getGidList().contains(heroGid);
        }).findAny();
        return taskConfOpt.isPresent() ? taskConfOpt.get() : null;
    }

    public List<Reward> getCollectReward() {
        return collectReward;
    }

    public List<Reward> getTaskReward() {
        return taskReward;
    }

    public String rewardDesc(UserInfo user, String name) {
        return this.getBase().getl10nText(name, user.getLanguage());
    }

    @Override
    public void init() {
        parseBase();
        parseHero();
        parseTask();
    }

    private void parseBase() {
        elements("base_image").forEach( e -> {
            Row row = new Row(e);
            this.collectReward = ConfUtil.parseRewardStr(row.getString("collect_reward"));
            this.taskReward = ConfUtil.parseRewardStr(row.getString("task_reward"));
            this.durationDay = row.getInt("duration_day", 7);
            this.serverDay = row.getInt("server_day", 30);
        });
    }

    private void parseHero() {
        Map<Integer, HeroGroupConf> confMap = Maps.newHashMap();
        Set<Integer> heroGid = Sets.newHashSet();
        elements("group1").forEach( e -> {
            HeroGroupConf conf = new HeroGroupConf(new Row(e));
            confMap.put(conf.getId(), conf);
            heroGid.addAll(conf.getGidList());
        });
        this.groupMaxProgress = heroGid.size();
        this.heroGroupMap = confMap;
    }

    private void parseTask() {
        Map<Integer, TaskConf> confMap = Maps.newHashMap();
        elements("group2").forEach( e -> {
            TaskConf conf = new TaskConf(new Row(e));
            confMap.put(conf.getId(), conf);
        });
        elements("group2_score").forEach( e -> {
            Row row = new Row(e);
            Integer groupId = row.getInt("group");
            TaskConf taskConf = confMap.get(groupId);
            taskConf.initReward(row);
        });
        int sum = 0;
        for (TaskConf conf : confMap.values()) {
            sum += Collections.max(conf.rewards.keySet());
        }
        this.actionMaxProgress = sum;
        this.taskMap = confMap;
    }

    public boolean isViewValid(long id) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(id);
        return isValidLevel(user.getCityLevel());
    }

    public void updateActivityView(UserInfo user, int endTime) {
        if (isViewValid(user.getId())) {
            ActivityExhibitionItem item = toExhibitonItem(user.getId());
            if (item != null) {
                item.endTime = endTime;
                CommonResponse.addUpdateView(user.getId(), item);
            }
        }
    }

    @Override
    public ActivityExhibitionItem toExhibitonItem(long userId) {
        if (isViewValid(userId)) {
            UserCollectHeroAct userAct = CollectHeroActivityService.instance.getUserCollectHeroAct(userId);
            if (userAct != null) {
                ActivityExhibitionItem item = super.toExhibitonItem(userId);
                item.endTime = userAct.getEndTime();
                return item;
            }
        }
        return null;
    }

    public int recordMax() {
        return groupMaxProgress;
    }

    public int actionMax() {
        return actionMaxProgress;
    }

    public static class HeroGroupConf {
        private int id;
        private List<Integer> gidList;
        private List<Reward> rewards;
        private int jump;

        public HeroGroupConf(Row row) {
            this.id = row.getInt("id");
            this.gidList = GameUtility.convertStringToList(row.getString("gid"), Integer.TYPE);
            this.rewards = ConfUtil.parseRewardStr(row.getString("reward"));
//            this.jump = row.getInt("");
        }

        public ViewCollectHeroRecord toView(UserInfo user, CollectHeroActivityConf actConf) {
            ViewCollectHeroRecord view = new ViewCollectHeroRecord();
            view.id = id;
            view.allGid = gidList;
            view.rewards = rewards;
            view.title = actConf.base.getl10nText(String.format("%s_t", id), user.getLanguage());
            view.desc = actConf.base.getl10nText(String.format("%s_d", id), user.getLanguage());
            return view;
        }

        public int getId() {
            return id;
        }

        public List<Integer> getGidList() {
            return gidList;
        }

        public List<Reward> getRewards() {
            return rewards;
        }

        public int getJump() {
            return jump;
        }
    }

    public static class TaskConf {
        private int id;
        private List<Integer> gidList;
        private Map<Integer, List<Reward>> rewards = Maps.newHashMap();
        private int star;

        public TaskConf(Row row) {
            this.id = row.getInt("id");
            this.gidList = GameUtility.convertStringToList(row.getString("gid"), Integer.TYPE);
            this.star = row.getInt("star", 2);
        }

        public void initReward(Row row) {
            Integer score = row.getInt("score");
            List<Reward> r = ConfUtil.parseRewardStr(row.getString("reward"));
            rewards.put(score, r);
        }

        public ViewCollectHeroAction toView(UserInfo user, CollectHeroActivityConf actConf) {
            ViewCollectHeroAction view = new ViewCollectHeroAction();
            view.id = id;
            view.heroGidConf = gidList;
            List<ViewCollectHeroActionReward> rewardList = Lists.newArrayList();
            rewards.forEach( (c, r) -> {
                ViewCollectHeroActionReward reward = new ViewCollectHeroActionReward();
                reward.count = c;
                reward.rewards = r;
                rewardList.add(reward);
            });
            view.rewards = rewardList;
            view.starConf = star;
            view.title = actConf.base.getl10nText(String.format("%s_t", id), user.getLanguage());
            view.desc = actConf.base.getl10nText(String.format("%s_d", id), user.getLanguage());
            return view;
        }

        public int getId() {
            return id;
        }

        public List<Integer> getGidList() {
            return gidList;
        }

        public List<Reward> getReward(int count) {
            return this.rewards.get(count);
        }

        public boolean achieveCount(int count) {
            return this.rewards.containsKey(count);
        }

        public Set<Integer> allCount() {
            return this.rewards.keySet();
        }

        public int getStar() {
            return star;
        }
    }
}
