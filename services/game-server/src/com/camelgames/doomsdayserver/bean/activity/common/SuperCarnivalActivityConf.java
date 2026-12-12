package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.doomsdayserver.GameEnums.ActivityStatus;
import com.camelgames.doomsdayserver.GameEnums.CarnivalWarStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.configs.Cell;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityRankReward;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityScorePoint;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityTask;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalService;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWar;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class SuperCarnivalActivityConf {

    protected ActivityBaseConf base;
    protected int returnWoundDelayInSeconds = (int) (8 * Time.Hour / 1000);
    protected Map<Integer, SuperCarnivalTaskConf> taskMap = Maps.newHashMap();
    protected List<SuperCarnivalRewardConf> userRewardConf = Lists.newArrayList(); // 排名奖励
    protected Map<Integer, Integer> attackKillMap = Maps.newHashMap();
    protected Map<Integer, Integer> defendKillMap = Maps.newHashMap();
    protected List<SuperCarnivalMatchConf> matchConf = Lists.newArrayList();
    protected boolean independent = false;

    public SuperCarnivalActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        parseSoldierScore();
        parseTaskRewards();
        parseRankConf();
        parseMatchConf();
    }

    private void parseSoldierScore() {
        Element root = base.getXml().getRootElement().element("score");
        if (root == null) {
            return;
        }
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            int level = row.getCellByName("id").getInt(0);
            if (level == 0)
                return;
            int type = row.getCellByName("type").getInt(0);
            for (int index = 1; index <= 100; index++) {
                Cell cell = row.getCellByName("lv" + index);
                if (cell != Cell.Null) {
                    if (type == 0) {
                        attackKillMap.put(ConfUtil.getDataLevel(index), cell.getInt(0));
                        defendKillMap.put(ConfUtil.getDataLevel(index), cell.getInt(0));
                    } else if (type == 1) {
                        attackKillMap.put(ConfUtil.getDataLevel(index), cell.getInt(0));
                    } else if (type == 2) {
                        defendKillMap.put(ConfUtil.getDataLevel(index), cell.getInt(0));
                    }
                }
            }
        }
    }

    private void parseTaskRewards() {
        Element root = base.getXml().getRootElement().element("task_rewards");
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            SuperCarnivalTaskConf conf = new SuperCarnivalTaskConf();
            conf.init(row);
            taskMap.put(conf.taskLevel, conf);
        }
    }

    private void parseRankConf() {
        Element root = base.getXml().getRootElement().element("rank_rewards");
        for (Element child : (List<Element>) root.elements()) {
            Row row = new Row(child);
            SuperCarnivalRewardConf conf = new SuperCarnivalRewardConf();
            conf.init(row);
            this.userRewardConf.add(conf);
        }
    }

    private void parseMatchConf() {
        Element root = base.getXml().getRootElement().element("realm_conf");
        for (Element child : (List<Element>) root.elements()) {
            Row row = new Row(child);
            SuperCarnivalMatchConf conf = new SuperCarnivalMatchConf();
            conf.init(row);
            if (conf.isValid()) {
                this.matchConf.add(conf);
            }
        }
    }

    public class SuperCarnivalRewardConf {
        protected int min;
        protected int max;
        protected List<Reward> rewards = Lists.newArrayList();

        public void init(Row row) {
            String[] inds = row.getCellByName("ind").getString().split(",");
            min = Integer.parseInt(inds[0]);
            max = Integer.parseInt(inds[1]);
            rewards = ConfUtil.parseRewardStr(row.getCellByName("reward").getString());
        }

        public int getMin() {
            return min;
        }

        public int getMax() {
            return max;
        }

        public List<Reward> getRewards() {
            return rewards;
        }

    }

    public class SuperCarnivalTaskConf {
        protected int taskLevel;
        protected int userMinLevel;
        protected int userMaxLevel;
        protected int target1;
        protected List<Reward> reward1 = Lists.newArrayList();
        protected int target2;
        protected List<Reward> reward2 = Lists.newArrayList();
        protected int target3;
        protected List<Reward> reward3 = Lists.newArrayList();
        protected int target4;
        protected List<Reward> reward4 = Lists.newArrayList();
        protected int target5;
        protected List<Reward> reward5 = Lists.newArrayList();

        public void init(Row row) {
            this.taskLevel = row.getInt("task_level");
            this.userMinLevel = ConfUtil.getDataLevel(row.getInt("user_min_level"));
            this.userMaxLevel = ConfUtil.getDataLevel(row.getInt("user_max_level"));
            this.target1 = row.getInt("target1");
            this.reward1 = ConfUtil.parseRewardStr(row.getString("reward1"));
            this.target2 = row.getInt("target2");
            this.reward2 = ConfUtil.parseRewardStr(row.getString("reward2"));
            this.target3 = row.getInt("target3");
            this.reward3 = ConfUtil.parseRewardStr(row.getString("reward3"));
            this.target4 = row.getInt("target4");
            this.reward4 = ConfUtil.parseRewardStr(row.getString("reward4"));
            this.target5 = row.getInt("target5");
            this.reward5 = ConfUtil.parseRewardStr(row.getString("reward5"));
        }

        public int getTaskLevel() {
            return taskLevel;
        }

        public int getUserMinLevel() {
            return userMinLevel;
        }

        public int getUserMaxLevel() {
            return userMaxLevel;
        }

        public int getTarget1() {
            return target1;
        }

        public List<Reward> getReward1() {
            return reward1;
        }

        public int getTarget2() {
            return target2;
        }

        public List<Reward> getReward2() {
            return reward2;
        }

        public int getTarget3() {
            return target3;
        }

        public List<Reward> getReward3() {
            return reward3;
        }

        public int getTarget4() {
            return target4;
        }

        public List<Reward> getReward4() {
            return reward4;
        }

        public int getTarget5() {
            return target5;
        }

        public List<Reward> getReward5() {
            return reward5;
        }

        public List<ActivityTask> getActivityTask() {
            List<ActivityTask> list = Lists.newArrayList();

            ActivityTask t1 = new ActivityTask();
            t1.target = this.target1;
            t1.rewards = this.reward1;
            list.add(t1);

            ActivityTask t2 = new ActivityTask();
            t2.target = this.target2;
            t2.rewards = this.reward2;
            list.add(t2);

            ActivityTask t3 = new ActivityTask();
            t3.target = this.target3;
            t3.rewards = this.reward3;
            list.add(t3);

            ActivityTask t4 = new ActivityTask();
            t4.target = this.target4;
            t4.rewards = this.reward4;
            list.add(t4);

            ActivityTask t5 = new ActivityTask();
            t5.target = this.target5;
            t5.rewards = this.reward5;
            list.add(t5);

            return list;
        }

    }

    public class SuperCarnivalMatchConf {

        protected long warTime;
        protected List<Integer> serverIds = Lists.newArrayList();
        protected boolean valid;
        protected long warDura;

        public void init(Row row) {
            this.warTime = Time.getYYYYMMDDTime(row.getCellByName("warTime").getString().trim());
            this.serverIds = GameUtility.convertStringToList(row.getCellByName("servers").getString(), Integer.class);
            valid = row.getCellByName("valid").getInt(0) == 1;
            warDura = row.getCellByName("warDura").getInt(1) * Time.Day;
        }

        public long getWarTime() {
            return warTime;
        }

        public List<Integer> getServerIds() {
            return serverIds;
        }

        public boolean isValid() {
            return valid;
        }

        public long getWarDura() {
            return warDura;
        }

    }

    public long getId() {
        return base.getId();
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

    public ActivityExhibitionItem toExhibitonItem(long userId) {
        SuperCarnivalWar war = SuperCarnivalService.instance.getCurrentWar();
        if (war == null || war.isIndependent() != independent) {
            return null;
        }
        long now = Time.nowLong();
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        if (user == null || !user.isLocalUser()) {
            return null;
        }
        if (this.base.isEnable() && this.base.getStatus() == ActivityStatus.Valid) {
            if (!StringUtils.isEmpty(this.base.getIcon()) && !StringUtils.isEmpty(this.base.getTitle(user.getLanguage())) && !StringUtils.isEmpty(this.base.getDesc(user.getLanguage()))) {
                ActivityExhibitionItem item = new ActivityExhibitionItem();
                item.background = this.base.getBackGround();
                item.icon = this.base.getIcon();
                item.id = this.base.getId();
                item.type = this.base.getType().id();
                item.title = this.base.getContent3("1", user.getLanguage());
                item.desc = this.base.getContent3("2", user.getLanguage());
                item.superCarnivalSeizeHall = war.isSeizeHall();
                if (war.getWeekStartTime() <= now && now <= war.getStartTime()) {
                    item.startTime = war.getStartTime() / Time.Second;
                    item.endTime = war.getFinishTime() / Time.Second;
                    item.superCarnivalStatus = CarnivalWarStatus.Waitting.id();
                } else if (war.getStartTime() <= now && now <= war.getFinishTime()) {
                    item.startTime = war.getStartTime() / Time.Second;
                    item.endTime = war.getFinishTime() / Time.Second;
                    item.superCarnivalStatus = CarnivalWarStatus.Fight.id();
                } else if (war.getFinishTime() <= now && now <= war.getFinishTime() + Time.Day) {
                    item.startTime = war.getFinishTime() / Time.Second;
                    item.endTime = war.getFinishTime() / Time.Second;
                    item.superCarnivalStatus = CarnivalWarStatus.Finish.id();
                } else {
                    return null;
                }
                return item;
            }
        }
        return null;
    }

    public int getReturnWoundDelayInSeconds() {
        return returnWoundDelayInSeconds;
    }

    public void setReturnWoundDelayInSeconds(int returnWoundDelayInSeconds) {
        this.returnWoundDelayInSeconds = returnWoundDelayInSeconds;
    }

    public long getScore(Map<Integer, Integer> allDeathSoldiers, boolean isAttacker) {
        long totalScore = 0;
        for (Entry<Integer, Integer> entry : allDeathSoldiers.entrySet()) {
            int gid = entry.getKey();
            int count = entry.getValue();
            WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(gid);
            if (conf != null) {
                Integer score = isAttacker ? this.attackKillMap.get(conf.getLevel()) : this.defendKillMap.get(conf.getLevel());
                if (score != null) {
                    totalScore += ((long) score) * count;
                }
            }
        }
        return totalScore;
    }

    public long getSpecialDamageScore(Map<Integer, Double> damages, boolean isAttacker) {
        double totalScore = 0;
        for (Entry<Integer, Double> entry : damages.entrySet()) {
            int gid = entry.getKey();
            double damage = entry.getValue();
            Integer score = null;
            if (GlobalType.isTitan(gid)) {
                score = isAttacker ? this.attackKillMap.get(97) : this.defendKillMap.get(97);
            } else if (GlobalType.isFighter(gid)) {
                score = isAttacker ? this.attackKillMap.get(98) : this.defendKillMap.get(98);
            }
            if (score != null) {
                totalScore += score * damage;
            }
        }
        return (long) totalScore;
    }

    public List<ActivityRankReward> toRankRewardView() {
        List<ActivityRankReward> rewards = Lists.newArrayList();
        for (SuperCarnivalRewardConf conf : this.userRewardConf) {
            ActivityRankReward view = new ActivityRankReward();
            view.startIndex = conf.getMin();
            view.endIndex = conf.getMax();
            view.rewards = conf.getRewards();
            rewards.add(view);
        }
        return rewards;
    }

    public List<ActivityScorePoint> toScorePointsView() {
        List<ActivityScorePoint> points = Lists.newArrayList();
        for (Entry<Integer, Integer> entry : this.attackKillMap.entrySet()) {
            ActivityScorePoint p = new ActivityScorePoint();
            p.level = entry.getKey();
            p.score = entry.getValue();
            p.score2 = this.defendKillMap.get(entry.getKey());
            points.add(p);
        }
        points.sort(new Comparator<ActivityScorePoint>() {
            @Override
            public int compare(ActivityScorePoint o1, ActivityScorePoint o2) {
                if (o1.level == o2.level) {
                    return 0;
                }
                return o1.level < o2.level ? -1 : 1;
            }
        });
        return points;
    }

    public SuperCarnivalTaskConf getTaskLevel(int cityLevel) {
        for (SuperCarnivalTaskConf conf : this.taskMap.values()) {
            if (conf.userMinLevel <= cityLevel && cityLevel <= conf.userMaxLevel) {
                return conf;
            }
        }
        return this.taskMap.get(GameUtility.max(this.taskMap.keySet()));
    }

    public SuperCarnivalTaskConf getTaskConf(int taskLevel) {
        return this.taskMap.get(taskLevel);
    }

    public List<SuperCarnivalMatchConf> getMatchConf() {
        return matchConf;
    }

    public int getRewardConfLimit() {
        List<Integer> list = Lists.newArrayList();
        for (SuperCarnivalRewardConf c : this.userRewardConf) {
            list.add(c.getMin());
            list.add(c.getMax());
        }
        return GameUtility.max(list);
    }

    public List<Reward> getUserRankReward(int rankIdx) {
        for (SuperCarnivalRewardConf c : this.userRewardConf) {
            if (c.getMin() <= rankIdx && rankIdx <= c.getMax()) {
                return c.getRewards();
            }
        }
        return new ArrayList<Reward>();
    }

}
