package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.cycle.ActivityRankRewardConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserSlaughterCarnivalActivity;
import com.camelgames.doomsdayserver.configs.Cell;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityRankReward;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityScorePoint;
import com.camelgames.doomsdayserver.service.SlaughterCarnivalActivityService;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

public class SlaughterCarnivalActivityConf {

    protected ActivityBaseConf base;
    protected int previewDays = 3;
    protected Map<Integer, Integer> soldierLevelScores;
    protected int returnWoundDelayInSeconds = (int) (8 * Time.Hour / 1000);
    /**
     * key: taskLevel
     */
    protected Map<Integer, LevelRewardConf> levelRewardConfMap;
    protected List<ActivityRankRewardConf> rankConfList; //排名奖励

    public static final String scoreMailTitle = "4";
    public static final String scoreMailContent = "5";
    public static final String rankMailTitle = "6";
    public static final String rankMailContent = "7";

    public static final String broadcast_title = "9";
    public static final String broadcast_content = "8";

    public static final String return_soldier_title = "10";
    public static final String return_soldier_content = "11";

    public SlaughterCarnivalActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        parseBase();
        parseSoldierScore();
        parseTaskRewards();
        parseRankConf();
        if (this.base.getEndviewTime() < returnWoundDelayInSeconds) {
            this.base.setEndviewTime(returnWoundDelayInSeconds);
        }
        this.base.setPreviewTime((int) (previewDays * Time.Day / 1000));
    }

    private void parseBase() {
        Element root = base.getXml().getRootElement().element("base_image");
        Row row = new Row((Element) root.elements().get(0));
        this.previewDays = row.getInt("showDays");
    }

    private void parseSoldierScore() {
        Element root = base.getXml().getRootElement().element("score");
        Row row = new Row((Element) root.elements().get(0));
        soldierLevelScores = new TreeMap<Integer, Integer>();
        for (int index = 1; index < 100; index++) {
            Cell cell = row.getCellByName("lv" + index);
            if (cell != Cell.Null) {
                soldierLevelScores.put(ConfUtil.getDataLevel(index), cell.getInt(0));
            }
        }
    }

    private void parseTaskRewards() {
        Element root = base.getXml().getRootElement().element("task_rewards");
        List<Element> childElements = root.elements();
        levelRewardConfMap = new TreeMap<Integer, SlaughterCarnivalActivityConf.LevelRewardConf>();
        for (Element child : childElements) {
            Row row = new Row(child);
            LevelRewardConf conf = new LevelRewardConf();
            conf.stageConfs = Lists.newArrayList();
            conf.taskLevel = row.getInt("task_level");
            conf.userMinLevel = ConfUtil.getDataLevel(row.getInt("user_min_level"));
            conf.userMaxLevel = ConfUtil.getDataLevel(row.getInt("user_max_level"));
            for (int index = 1; index <= 5; index++) {
                Cell cell = row.getCellByName("target" + index);
                if (cell == Cell.Null) {
                    break;
                } else if (StringUtils.isEmpty(cell.getString(null))) {
                    break;
                }
                StageRewardConf stageConf = new StageRewardConf();
                stageConf.target = row.getInt("target" + index);
                stageConf.rewards = ConfUtil.parseRewardStr(row.getString("reward" + index));
                conf.stageConfs.add(stageConf);
            }
            levelRewardConfMap.put(conf.taskLevel, conf);
        }
    }

    private void parseRankConf() {
        Element root = base.getXml().getRootElement().element("rank_rewards");
        this.rankConfList = Lists.newArrayList();
        for (Element child : (List<Element>) root.elements()) {
            Row row = new Row(child);
            String indStr = row.getCellByName("ind").getString();
            String[] inds = indStr.split(",");

            List<Reward> reward = ConfUtil.parseRewardStr(row.getCellByName("reward").getString());
            ActivityRankRewardConf rconf = new ActivityRankRewardConf(Integer.parseInt(inds[0]), Integer.parseInt(inds[1]), reward);
            this.rankConfList.add(rconf);
        }
    }

    public class StageRewardConf {
        public int target;
        public List<Reward> rewards;
    }

    public class LevelRewardConf {
        protected int taskLevel;
        protected int userMinLevel;
        protected int userMaxLevel;
        protected List<StageRewardConf> stageConfs;

        public int getTaskLevel() {
            return taskLevel;
        }

        public int getUserMinLevel() {
            return userMinLevel;
        }

        public int getUserMaxLevel() {
            return userMaxLevel;
        }

        public int getStageCount() {
            return stageConfs.size();
        }

        public StageRewardConf getStageRewardConf(int index) {
            return stageConfs.get(index);
        }
    }

    public long getId() {
        return base.getId();
    }

    public boolean isValid() {
        return this.getBase().isValid();
    }

    public boolean isFinished() {
        return Time.nowInt() > this.base.getEndTime();
    }

    public boolean isStarted() {
        return Time.nowInt() > this.base.getBeginTime();
    }

    public ActivityBaseConf getBase() {
        return base;
    }

    public ActivityExhibitionItem toExhibitonItem(UserInfo user) {
        return null;
        //        int cityLevel = CityService.instance.getCityLevel(user.getId());
        //        return cityLevel >= this.openCityLevel ? this.base.toExhibitonItem(user.getLanguage()) : null;
    }

    public int getReturnWoundDelayInSeconds() {
        return returnWoundDelayInSeconds;
    }

    public void setReturnWoundDelayInSeconds(int returnWoundDelayInSeconds) {
        this.returnWoundDelayInSeconds = returnWoundDelayInSeconds;
    }

    public long getSpecialDamageScore(Map<Integer, Double> map) {
        double totalScore = 0;
        if (map == null || map.size() == 0) {
            return (long) totalScore;
        }
        for (Entry<Integer, Double> entry : map.entrySet()) {
            int gid = entry.getKey();
            double damage = entry.getValue();
            Integer score = null;
            if (GlobalType.isTitan(gid)) {
                score = this.soldierLevelScores.get(97); // 配置中是98，通过ConfUtil解析后-1
            } else if (GlobalType.isFighter(gid)) {
                score = this.soldierLevelScores.get(98);
            }
            if (score != null) {
                totalScore += score * damage;
            }
        }
        return (long) totalScore;
    }

    public long getScore(Map<Integer, Integer> allDeathSoldiers) {
        long totalScore = 0;
        for (Entry<Integer, Integer> entry : allDeathSoldiers.entrySet()) {
            int gid = entry.getKey();
            int count = entry.getValue();
            WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(gid);
            if (conf != null) {
                Integer score = this.soldierLevelScores.get(conf.getLevel());
                if (score != null) {
                    totalScore += ((long) score) * count;
                }
            }
        }
        return totalScore;
    }

    public int getViewBeginTime() {
        return this.base.showTimePoint();
    }

    public int getViewEndTime() {
        return this.base.endShowTimePoint();
    }

    //原来的逻辑，现在不需要了
    @Deprecated
    public boolean isViewValid(long userId) {
        if (this.base.isVisible()) {
            int timeNow = Time.nowInt();
            if (timeNow >= getViewBeginTime()) {
                if (timeNow < this.base.getEndTime()) {
                    return true;
                } else if (timeNow > this.getViewEndTime()) {
                    return false;
                } else { //[活动结束时间, 自动返兵时间]是否显示取决于玩家是否有伤兵
                    UserSlaughterCarnivalActivity userSlaughter = SlaughterCarnivalActivityService.instance.findUserSlaughterInfo(userId, this.getId());
                    return userSlaughter.hasSoldier();
                }
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    public List<ActivityRankReward> toRankRewardView() {
        List<ActivityRankReward> rewards = Lists.newArrayList();
        for (ActivityRankRewardConf conf : this.rankConfList) {
            rewards.add(conf.toMessage());
        }
        return rewards;
    }

    public List<ActivityScorePoint> toScorePointsView() {
        List<ActivityScorePoint> points = Lists.newArrayList();
        for (Entry<Integer, Integer> entry : soldierLevelScores.entrySet()) {
            ActivityScorePoint p = new ActivityScorePoint();
            p.level = entry.getKey();
            p.score = entry.getValue();
            points.add(p);
        }
        return points;
    }

    public int getTaskLevel(int cityLevel) {
        int maxTaskLevel = 0; //如果配置不合理，那么按照最高的taskLevel计算
        for (LevelRewardConf conf : this.levelRewardConfMap.values()) {
            if (cityLevel >= conf.userMinLevel && cityLevel <= conf.userMaxLevel) {
                return conf.taskLevel;
            } else if (conf.taskLevel > maxTaskLevel) {
                maxTaskLevel = conf.taskLevel;
            }
        }
        return maxTaskLevel;
    }

    public LevelRewardConf getTaskRewardConf(int taskLevel) {
        return this.levelRewardConfMap.get(taskLevel);
    }

    public List<ActivityRankRewardConf> getRankConfList() {
        return rankConfList;
    }

}
