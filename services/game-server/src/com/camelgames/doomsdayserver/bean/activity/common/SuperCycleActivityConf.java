package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.doomsdayserver.GameEnums.ActivityStatus;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityScorePoint;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewActivityRankRewards;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService.SuperCycleGroup;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService.SuperCycleReward;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService.SuperCycleType;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleTime;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleWar;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Multimap;
import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class SuperCycleActivityConf {

    protected ActivityBaseConf base;

    protected Multimap<Integer, SuperCycleRuleConf> ruleConfs = ArrayListMultimap.create();
    protected Multimap<Integer, List<Integer>> ruleOrderConfs = ArrayListMultimap.create();
    protected Multimap<Integer, SuperCycleTaskConf> taskConfs = ArrayListMultimap.create();
    protected Multimap<Integer, SuperCycleScoreConf> scoreConfs = ArrayListMultimap.create();
    protected Multimap<Integer, SuperCycleRewardConf> stageRewardConfs = ArrayListMultimap.create();
    protected Multimap<Integer, SuperCycleRewardConf> userRewardConfs = ArrayListMultimap.create();
    protected Multimap<Integer, SuperCycleRewardConf> alliRewardConfs = ArrayListMultimap.create();
    protected Multimap<Integer, SuperCycleRewardConf> realmRewardConfs = ArrayListMultimap.create();
    protected List<SuperCycleMatchConf> matchConfs = Lists.newArrayList();

    public SuperCycleActivityConf(ActivityBaseConf baseConf) {
        this(baseConf,false);
    }

    public static SuperCycleActivityConf fromWarSnapshot(ActivityBaseConf base) {
        return new SuperCycleActivityConf(base,true);
    }

    private SuperCycleActivityConf(ActivityBaseConf baseConf,boolean historical) {
        this.base = baseConf;
        for (String node : new String[]{"text","base_image","rule","rule_order","task","point","stage_reward",
                "user_reward","alli_reward","realm_reward","match"}) {
            Element section=baseConf.getXml().getRootElement().element(node);
            if (section==null || (!"match".equals(node) && section.element("item")==null))
                throw new IllegalArgumentException("Missing cycle section "+node);
        }
        loadRuleConf();
        loadRuleOrderConf();
        loadTaskConf();
        loadPointConf();
        loadStageRewardConf();
        loadUserRewardConf();
        loadAlliRewardConf();
        loadRealmRewardConf();
        loadMatchConf();
        validateSchedule(historical);
    }

    private void validateSchedule(boolean historical) {
        int ceiling=0;
        if (base.getId() == 9100029L && !matchConfs.isEmpty()) {
            throw new IllegalArgumentException("Legacy seed contains fixed matches");
        }
        for (SuperCycleScoreConf point : scoreConfs.values()) {
            if (point.getCount() <= 0) throw new IllegalArgumentException("Invalid score divisor");
        }
        java.util.Set<Integer> groups = new java.util.HashSet<>(java.util.Arrays.asList(200,300,400));
        if (!ruleOrderConfs.keySet().equals(groups) || !taskConfs.keySet().equals(groups)
                || !ruleConfs.keySet().equals(groups) || !scoreConfs.keySet().equals(groups))
            throw new IllegalArgumentException("Missing or unknown cycle group");
        for (int group : ruleOrderConfs.keySet()) {
            java.util.Set<Integer> allowed = new java.util.HashSet<>(java.util.Arrays.asList(1,2,4,5,group==400 ? 6 : 3));
            if (taskConfs.get(group).stream().anyMatch(t -> !allowed.contains(t.getTaskId()))
                    || ruleConfs.get(group).stream().anyMatch(t -> !allowed.contains(t.getTaskId()))
                    || scoreConfs.get(group).stream().anyMatch(t -> !allowed.contains(t.getTaskId())))
                throw new IllegalArgumentException("Unexpected cycle task");
            for (List<Integer> order : ruleOrderConfs.get(group)) {
                if (order.size()!=allowed.size() || !order.containsAll(allowed))
                    throw new IllegalArgumentException("Incomplete cycle order");
                int days = 0;
                java.util.Set<Integer> seen = new java.util.HashSet<>();
                for (int task : order) {
                    if (!seen.add(task)) throw new IllegalArgumentException("Duplicate cycle stage");
                    int duration = 0;
                    for (SuperCycleRuleConf rule : ruleConfs.get(group)) {
                        if (rule.getTaskId() == task) {
                            if (duration != 0 || rule.getTime() <= 0) throw new IllegalArgumentException("Invalid cycle rule");
                            duration = rule.getTime();
                        }
                    }
                    days += duration;
                    if (duration == 0 || scoreConfs.get(group).stream().noneMatch(p -> p.getTaskId() == task)) {
                        throw new IllegalArgumentException("Missing cycle rule or points");
                    }
                    List<SuperCycleTaskConf> ranges = Lists.newArrayList();
                    for (SuperCycleTaskConf row : taskConfs.get(group)) {
                        if (row.getTaskId() == task) ranges.add(row);
                    }
                    ranges.sort(java.util.Comparator.comparingInt(SuperCycleTaskConf::getUserMinLevel));
                    int next = 0;
                    for (SuperCycleTaskConf row : ranges) {
                        if (row.getUserMinLevel() != next || row.getUserMaxLevel() < next) {
                            throw new IllegalArgumentException("Invalid cycle level range");
                        }
                        next = row.getUserMaxLevel() + 1;
                    }
                    if (ceiling==0) ceiling=next;
                    if (next!=ceiling || (next!=41 && !(historical && next==40)))
                        throw new IllegalArgumentException("Incomplete cycle level coverage");
                }
                if (days != 7) throw new IllegalArgumentException("Invalid cycle duration");
            }
        }
    }

    private void loadRuleConf() {
        Element root = base.getXml().getRootElement().element("rule");
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            SuperCycleRuleConf conf = new SuperCycleRuleConf();
            conf.init(row);
            this.ruleConfs.put(conf.getGroupId(), conf);
        }
    }

    private void loadRuleOrderConf() {
        Element root = base.getXml().getRootElement().element("rule_order");
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            int groupId = row.getCellByName("group_id").getInt();
            List<Integer> taskOrders = GameUtility.convertStringToList(row.getString("task_order"), Integer.class);
            this.ruleOrderConfs.put(groupId, taskOrders);
        }
    }

    public boolean hasValidStageRewards() {
        return taskConfs.values().stream().allMatch(SuperCycleTaskConf::hasValidRewards);
    }

    private void loadTaskConf() {
        Element root = base.getXml().getRootElement().element("task");
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            int groupId = row.getCellByName("group_id").getInt();
            SuperCycleTaskConf conf = new SuperCycleTaskConf();
            conf.init(row);
            this.taskConfs.put(groupId, conf);
        }
    }

    private void loadPointConf() {
        Element root = base.getXml().getRootElement().element("point");
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            int groupId = row.getCellByName("group_id").getInt();
            SuperCycleScoreConf conf = new SuperCycleScoreConf();
            conf.init(row);
            this.scoreConfs.put(groupId, conf);
        }
    }

    private void loadStageRewardConf() {
        Element root = base.getXml().getRootElement().element("stage_reward");
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            SuperCycleRewardConf conf = new SuperCycleRewardConf();
            conf.init(row);
            this.stageRewardConfs.put(conf.getGroupId(), conf);
        }
    }

    private void loadUserRewardConf() {
        Element root = base.getXml().getRootElement().element("user_reward");
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            SuperCycleRewardConf conf = new SuperCycleRewardConf();
            conf.init(row);
            this.userRewardConfs.put(conf.getGroupId(), conf);
        }
    }

    private void loadAlliRewardConf() {
        Element root = base.getXml().getRootElement().element("alli_reward");
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            SuperCycleRewardConf conf = new SuperCycleRewardConf();
            conf.init(row);
            this.alliRewardConfs.put(conf.getGroupId(), conf);
        }
    }

    private void loadRealmRewardConf() {
        Element root = base.getXml().getRootElement().element("realm_reward");
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            SuperCycleRewardConf conf = new SuperCycleRewardConf();
            conf.init(row);
            this.realmRewardConfs.put(conf.getGroupId(), conf);
        }
    }

    private void loadMatchConf() {
        Element root = base.getXml().getRootElement().element("match");
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            SuperCycleMatchConf conf = new SuperCycleMatchConf();
            conf.init(row);
            this.matchConfs.add(conf);
        }
    }

    public long getId() {
        return this.base.getId();
    }

    public boolean isFinished() {
        return Time.nowInt() > this.base.getEndTime();
    }

    public boolean isStarted() {
        return Time.nowInt() > this.base.getBeginTime();
    }

    public ActivityBaseConf getBase() {
        return this.base;
    }

    public List<SuperCycleMatchConf> getMatchConfs() {
        return matchConfs;
    }

    public static class SuperCycleRuleConf {

        private int groupId;
        private int taskId;
        private int time;

        public void init(Row row) {
            groupId = row.getCellByName("group_id").getInt();
            taskId = row.getCellByName("task_id").getInt();
            time = row.getCellByName("time").getInt();
        }

        public int getGroupId() {
            return groupId;
        }

        public int getTaskId() {
            return taskId;
        }

        public int getTime() {
            return time;
        }

    }

    public static class SuperCycleTaskConf {

        private int taskId;
        private int userMinLevel;
        private int userMaxLevel;
        private int target1;
        private List<Reward> reward1 = Lists.newArrayList();
        private int target2;
        private List<Reward> reward2 = Lists.newArrayList();
        private int target3;
        private List<Reward> reward3 = Lists.newArrayList();
        private int target4;
        private List<Reward> reward4 = Lists.newArrayList();
        private int target5;
        private List<Reward> reward5 = Lists.newArrayList();

        public void init(Row row) {
            taskId = row.getCellByName("id").getInt();
            userMinLevel = ConfUtil.getDataLevel(row.getCellByName("user_min_level").getInt());
            userMaxLevel = ConfUtil.getDataLevel(row.getCellByName("user_max_level").getInt());
            target1 = readTier(row, 1, reward1);
            target2 = readTier(row, 2, reward2);
            target3 = readTier(row, 3, reward3);
            target4 = readTier(row, 4, reward4);
            target5 = readTier(row, 5, reward5);
            if (target4 == 0 && target5 != 0) throw new IllegalArgumentException("Missing cycle tier 4");
        }

        private static int number(String raw, int minimum) {
            String value = raw.trim();
            if (!value.matches("[0-9]+")) throw new IllegalArgumentException("Invalid cycle reward integer");
            int parsed = Integer.parseInt(value);
            if (parsed < minimum) throw new IllegalArgumentException("Invalid cycle reward range");
            return parsed;
        }

        // ConfUtil.parseRewardStr skips malformed entries. A milestone must pay the entire list.
        private static int readTier(Row row, int tier, List<Reward> out) {
            List<Element> targets = row.root.elements("target" + tier);
            List<Element> rewards = row.root.elements("reward" + tier);
            if (tier > 3 && targets.isEmpty() && rewards.isEmpty()) return 0;
            if (targets.size() != 1 || rewards.size() != 1 || !targets.get(0).elements().isEmpty()
                    || !rewards.get(0).elements().isEmpty()) {
                throw new IllegalArgumentException("Invalid cycle reward pair " + tier);
            }
            int target = number(targets.get(0).getText(), 1);
            for (String item : rewards.get(0).getText().split(";", -1)) {
                String[] parts = item.split(",", -1);
                if (parts.length != 3) throw new IllegalArgumentException("Invalid cycle reward triple");
                out.add(new Reward(number(parts[0], 1), ConfUtil.getDataLevel(number(parts[1], 0)), number(parts[2], 1)));
            }
            return target;
        }

        private static boolean payable(int target, List<Reward> items) {
            if (items == null) return false;
            if (target == 0) return items.isEmpty();
            return target > 0 && !items.isEmpty() && items.stream().allMatch(r -> r != null && r.getId() > 0 && r.getCount() > 0);
        }

        public boolean hasValidRewards() {
            return payable(target1, reward1) && payable(target2, reward2) && payable(target3, reward3)
                    && payable(target4, reward4) && payable(target5, reward5);
        }

        public int getTaskId() {
            return taskId;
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

    }

    public static class SuperCycleScoreConf {

        private int taskId;
        private int count;
        private int level;
        private int gid;
        private int score;
        private int score2;

        public void init(Row row) {
            taskId = row.getCellByName("task_id").getInt();
            count = row.getCellByName("count").getInt();
            level = row.getCellByName("level").getInt();
            gid = row.getCellByName("gid").getInt(0);
            score = row.getCellByName("score").getInt();
            score2 = row.getCellByName("score2").getInt(0);
        }

        public int getTaskId() {
            return taskId;
        }

        public int getCount() {
            return count;
        }

        public int getLevel() {
            return level;
        }

        public int getGid() {
            return gid;
        }

        public int getScore() {
            return score;
        }

        public int getScore2() {
            return score2;
        }

        public final ActivityScorePoint toMessage() {
            ActivityScorePoint message = new ActivityScorePoint();
            if (taskId == SuperCycleType.farm_score.id()) {
                message.gid = this.gid;
                message.count = this.count;
                message.score = this.score;
            } else if (taskId == SuperCycleType.carnival1_score.id()) {
                message.level = this.level - 1;
                message.count = this.count;
                message.score = this.score;
                message.score2 = this.score2;
            } else {
                message.level = this.level;
                message.count = this.count;
                message.score = this.score;
            }
            return message;
        }

    }

    public static class SuperCycleRewardConf {

        private int groupId;
        private int taskId;
        private int min;
        private int max;
        private List<Reward> reward = Lists.newArrayList();

        public void init(Row row) {
            groupId = row.getCellByName("group_id").getInt();
            taskId = row.getCellByName("task_id").getInt(0);
            String[] inds = row.getCellByName("ind").getString().split(",");
            min = Integer.parseInt(inds[0]);
            max = Integer.parseInt(inds[1]);
            reward = ConfUtil.parseRewardStr(row.getCellByName("reward").getString());
        }

        public int getGroupId() {
            return groupId;
        }

        public int getTaskId() {
            return taskId;
        }

        public int getMin() {
            return min;
        }

        public int getMax() {
            return max;
        }

        public List<Reward> getReward() {
            return reward;
        }

        public ViewActivityRankRewards toView() {
            ViewActivityRankRewards view = new ViewActivityRankRewards();
            view.startRank = min;
            view.endRank = max;
            view.rewards = reward;
            return view;
        }

        public boolean inRank(int rankIdx) {
            return this.min <= rankIdx && rankIdx <= this.max;
        }

    }

    public static class SuperCycleMatchConf {

        private long weekStartTime;
        private List<Integer> serverIds = Lists.newArrayList();
        private int type = 0; // 0:时空+跨服大循环 1:仅时空, 3是激战大循环,4是带争夺主殿玩法的激战大循环

        public void init(Row row) {
            this.weekStartTime = Time.getYYYYMMDDTime(row.getCellByName("weekStartTime").getString().trim());
            this.serverIds = GameUtility.convertStringToList(row.getCellByName("serverIds").getString().trim(), Integer.class);
            this.type = row.getCellByName("type").getInt(0);
        }

        public long getWeekStartTime() {
            return weekStartTime;
        }

        public List<Integer> getServerIds() {
            return serverIds;
        }

        public int getType() {
            return type;
        }

    }

    public long getSpecialDamageScore(SuperCycleWar war, SuperCycleType targetType, Map<Integer, Double> map, boolean carnivalDef) {
        double score = 0;
        if (map.size() == 0) {
            return (long) score;
        }
        int groupId = SuperCycleGroup.getGroup(war).id();
        if (targetType != SuperCycleType.kill_score && targetType != SuperCycleType.carnival1_score) {
            return (long) score;
        }
        for (Entry<Integer, Double> ent : map.entrySet()) {
            int gid = ent.getKey();
            double damage = ent.getValue();
            for (SuperCycleScoreConf point : this.scoreConfs.get(groupId)) {
                if (point.getTaskId() != targetType.id()) {
                    continue;
                }
                if ((GlobalType.isTitan(gid) && point.getLevel() == 98) || (GlobalType.isFighter(gid) && point.getLevel() == 99)) {
                    score += damage / point.getCount() * (carnivalDef ? point.getScore2() : point.getScore());
                }
            }
        }
        return (long) score;
    }

    public long getScore(SuperCycleWar war, SuperCycleType targetType, Map<Integer, Long> map, boolean carnivalDef) {
        int groupId = SuperCycleGroup.getGroup(war).id();
        long score = 0;
        for (Entry<Integer, Long> ent : map.entrySet()) {
            for (SuperCycleScoreConf point : this.scoreConfs.get(groupId)) {
                if (point.getTaskId() != targetType.id()) {
                    continue;
                }
                if (targetType == SuperCycleType.power_score) {
                    score = score + ent.getValue() / point.getCount() * point.getScore();
                } else if (targetType == SuperCycleType.farm_score) {
                    if (point.getGid() == ent.getKey()) {
                        score = score + ent.getValue() / point.getCount() * point.getScore();
                    }
                } else if (targetType == SuperCycleType.kill_score) {
                    WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(ent.getKey());
                    if (conf != null && conf.getLevel() + 1 == point.getLevel()) {
                        score = score + ent.getValue() / point.getCount() * point.getScore();
                    }
                } else if (targetType == SuperCycleType.recruit_score) {
                    WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(ent.getKey());
                    if (conf != null && conf.getLevel() + 1 == point.getLevel()) {
                        score = score + ent.getValue() * conf.getPopulation() / point.getCount() * point.getScore();
                    }
                } else if (targetType == SuperCycleType.npc_score) {
                    if (point.getLevel() == ent.getKey() + 1) {
                        score += point.getScore() * ent.getValue();
                    }
                } else if (targetType == SuperCycleType.carnival1_score) {
                    WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(ent.getKey());
                    if (conf != null && conf.getLevel() + 1 == point.getLevel()) {
                        score = score + ent.getValue() / point.getCount() * (carnivalDef ? point.getScore2() : point.getScore());
                    }
                }
            }
        }
        return score;
    }

    public ActivityExhibitionItem toExhibitionItemEndView(long userId, SuperCycleWar preWar, long startTime, long endTime) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        if (user == null || !user.isLocalUser()) {
            return null;
        }
        if (this.base.isEnable() && this.base.getStatus() == ActivityStatus.Valid) {
            if (!StringUtils.isEmpty(this.base.getIcon()) && !StringUtils.isEmpty(this.base.getTitle(user.getLanguage()))
                    && !StringUtils.isEmpty(this.base.getDesc(user.getLanguage()))) {
                ActivityExhibitionItem item = new ActivityExhibitionItem();
                item.background = this.base.getBackGround();
                item.icon = this.base.getIcon();
                item.id = this.base.getId();
                item.type = this.base.getType().id();
                item.superCycle = SuperCycleService.instance.getSuperCycleState(preWar);

                item.title = this.getEndViewTitle(user.getLanguage());
                item.desc = this.getEndViewDesc(user.getLanguage());
                item.startTime = (startTime / Time.Second);
                item.endTime = endTime / Time.Second;
                SuperCycleGroup group = SuperCycleGroup.getGroup(preWar);
                SuperCycleType superCycleType = group == SuperCycleGroup.CarnivalWar ? SuperCycleType.carnival1_score : SuperCycleType.kill_score;
                item.superCycleScorePointsType = superCycleType.id();
                item.superCycleEndView = true;
                return item;
            }
        }
        return null;
    }

    public ActivityExhibitionItem toExhibitonItem(long userId) {
        SuperCycleService service=SuperCycleService.instance;
        SuperCycleWar now=service.getCurrentWar(), next=service.getNextWar();
        SuperCycleActivityConf selected=com.camelgames.doomsdayserver.service.activity.common.SuperCycleActivityManager
                .instance.displayConfig(now,next);
        return selected!=null && selected.getId()==getId() ? selected.toExhibitonItem(userId,now,next) : null;
    }

    public ActivityExhibitionItem toExhibitonItem(long userId,SuperCycleWar curWar,SuperCycleWar nextWar) {
        SuperCycleWar shown=curWar!=null ? curWar : nextWar;
        if (shown==null || shown.periodConfig()!=this) return null;
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        if (user == null || !user.isLocalUser()) {
            return null;
        }
        LoggerService.debug("SuperCycleSpecial debug 5");
        if (this.base.isEnable() && this.base.getStatus() == ActivityStatus.Valid) {
            if (!StringUtils.isEmpty(this.base.getIcon()) && !StringUtils.isEmpty(this.base.getTitle(user.getLanguage())) && !StringUtils.isEmpty(this.base.getDesc(user.getLanguage()))) {
                ActivityExhibitionItem item = new ActivityExhibitionItem();
                item.background = this.base.getBackGround();
                item.icon = this.base.getIcon();
                item.id = this.base.getId();
                item.type = this.base.getType().id();
                if (curWar == null) {
                    SuperCycleGroup groupType = SuperCycleGroup.getGroup(nextWar);
                    item.title = getActTitle(groupType, user.getLanguage());
                    item.desc = getActTitleVice(groupType, user.getLanguage());
                    item.startTime = nextWar.getWeekStartTime() / Time.Second;
                    item.endTime = (nextWar.getWeekStartTime() + Time.Week) / Time.Second;
                    item.superCycleScorePointsType = 0;
                }
                // 本周有大循环
                if (curWar != null) {
                    SuperCycleGroup groupType = SuperCycleGroup.getGroup(curWar);
                    item.title = getStageText(groupType, user.getLanguage()) + curWar.getStageStr() + getStageTitle(groupType, curWar.getCurType(), user.getLanguage());
                    item.desc = getStageTitleVice(groupType, curWar.getCurType(), user.getLanguage());
                    item.startTime = curWar.getCurStageInterval()[0] / Time.Second;
                    item.endTime = curWar.getCurStageInterval()[1] / Time.Second;
                    SuperCycleType superCycleType = curWar.getCurType();
                    if (superCycleType != null) {
                        item.superCycleScorePointsType = superCycleType.id();
                    }
                }
                item.superCycle = SuperCycleService.instance.getSuperCycleState(shown);
                return item;
            }
        }
        return null;
    }

    public String getActTitle(SuperCycleGroup groupType, GameLanguage lan) {
        String title = "";
        if (groupType == SuperCycleGroup.NormalWar) {
            title = "201";
        } else if (groupType == SuperCycleGroup.SpaceWar) {
            title = "301";
        } else if (groupType == SuperCycleGroup.CarnivalWar) {
            title = "401";
        }
        return this.getBase().getContent3(title, lan);
    }

    public String getActTitleVice(SuperCycleGroup groupType, GameLanguage lan) {
        String title = "";
        if (groupType == SuperCycleGroup.NormalWar) {
            title = "202";
        } else if (groupType == SuperCycleGroup.SpaceWar) {
            title = "302";
        } else if (groupType == SuperCycleGroup.CarnivalWar) {
            title = "402";
        }
        return this.getBase().getContent3(title, lan);
    }

    public String getActDesc(SuperCycleGroup groupType, GameLanguage lan) {
        String title = "";
        if (groupType == SuperCycleGroup.NormalWar) {
            title = "223";
        } else if (groupType == SuperCycleGroup.SpaceWar) {
            title = "323";
        } else if (groupType == SuperCycleGroup.CarnivalWar) {
            title = "423";
        }
        return this.getBase().getContent3(title, lan);
    }

    public String getStageText(SuperCycleGroup groupType, GameLanguage lan) {
        String title = "";
        if (groupType == SuperCycleGroup.NormalWar) {
            title = "213";
        } else if (groupType == SuperCycleGroup.SpaceWar) {
            title = "313";
        } else if (groupType == SuperCycleGroup.CarnivalWar) {
            title = "413";
        }
        return this.getBase().getContent3(title, lan);
    }

    public String getStageTitle(SuperCycleGroup groupType, SuperCycleType type, GameLanguage lan) {
        String title = "";
        switch (type) {
        case power_score:
            if (groupType == SuperCycleGroup.NormalWar) {
                title = "203";
            } else if (groupType == SuperCycleGroup.SpaceWar) {
                title = "303";
            } else if (groupType == SuperCycleGroup.CarnivalWar) {
                title = "403";
            }
            break;
        case recruit_score:
            if (groupType == SuperCycleGroup.NormalWar) {
                title = "205";
            } else if (groupType == SuperCycleGroup.SpaceWar) {
                title = "305";
            } else if (groupType == SuperCycleGroup.CarnivalWar) {
                title = "405";
            }
            break;
        case farm_score:
            if (groupType == SuperCycleGroup.NormalWar) {
                title = "209";
            } else if (groupType == SuperCycleGroup.SpaceWar) {
                title = "309";
            } else if (groupType == SuperCycleGroup.CarnivalWar) {
                title = "409";
            }
            break;
        case npc_score:
            if (groupType == SuperCycleGroup.NormalWar) {
                title = "211";
            } else if (groupType == SuperCycleGroup.SpaceWar) {
                title = "311";
            } else if (groupType == SuperCycleGroup.CarnivalWar) {
                title = "411";
            }
            break;
        case kill_score:
            if (groupType == SuperCycleGroup.NormalWar) {
                title = "207";
            } else if (groupType == SuperCycleGroup.SpaceWar) {
                title = "307";
            } else if (groupType == SuperCycleGroup.CarnivalWar) {
                title = "407";
            }
            break;
        case carnival1_score:
            title = "430";
            break;
        default:
            break;
        }
        return this.getBase().getContent3(title, lan);
    }

    public String getStageTitleVice(SuperCycleGroup groupType, SuperCycleType type, GameLanguage lan) {
        String title = "";
        switch (type) {
        case power_score:
            if (groupType == SuperCycleGroup.NormalWar) {
                title = "204";
            } else if (groupType == SuperCycleGroup.SpaceWar) {
                title = "304";
            } else if (groupType == SuperCycleGroup.CarnivalWar) {
                title = "404";
            }
            break;
        case recruit_score:
            if (groupType == SuperCycleGroup.NormalWar) {
                title = "206";
            } else if (groupType == SuperCycleGroup.SpaceWar) {
                title = "306";
            } else if (groupType == SuperCycleGroup.CarnivalWar) {
                title = "406";
            }
            break;
        case farm_score:
            if (groupType == SuperCycleGroup.NormalWar) {
                title = "210";
            } else if (groupType == SuperCycleGroup.SpaceWar) {
                title = "310";
            } else if (groupType == SuperCycleGroup.CarnivalWar) {
                title = "410";
            }
            break;
        case npc_score:
            if (groupType == SuperCycleGroup.NormalWar) {
                title = "212";
            } else if (groupType == SuperCycleGroup.SpaceWar) {
                title = "312";
            } else if (groupType == SuperCycleGroup.CarnivalWar) {
                title = "412";
            }
            break;
        case kill_score:
            if (groupType == SuperCycleGroup.NormalWar) {
                title = "208";
            } else if (groupType == SuperCycleGroup.SpaceWar) {
                title = "308";
            } else if (groupType == SuperCycleGroup.CarnivalWar) {
                title = "408";
            }
            break;
        case carnival1_score:
            title = "431";
            break;
        default:
            break;
        }
        return this.getBase().getContent3(title, lan);
    }

    public String getStageRewardMailContent(SuperCycleGroup groupType, SuperCycleType type, GameLanguage lan, long score) {
        String title = "";
        if (groupType == SuperCycleGroup.NormalWar) {
            title = "215";
        } else if (groupType == SuperCycleGroup.SpaceWar) {
            title = "315";
        } else if (groupType == SuperCycleGroup.CarnivalWar) {
            title = "415";
        }
        return MessageFormat.format(this.getBase().getContent3(title, lan), getStageTitle(groupType, type, lan), score);
    }

    public String getRankRewardMailTitle(SuperCycleGroup groupType, GameLanguage lan) {
        String title = "";
        if (groupType == SuperCycleGroup.NormalWar) {
            title = "216";
        } else if (groupType == SuperCycleGroup.SpaceWar) {
            title = "316";
        } else if (groupType == SuperCycleGroup.CarnivalWar) {
            title = "416";
        }
        return this.getBase().getContent3(title, lan);
    }

    public String getRankRewardMailContent(SuperCycleGroup groupType, SuperCycleType type, GameLanguage lan, int rank) {
        String title = "";
        if (groupType == SuperCycleGroup.NormalWar) {
            title = "217";
        } else if (groupType == SuperCycleGroup.SpaceWar) {
            title = "317";
        } else if (groupType == SuperCycleGroup.CarnivalWar) {
            title = "417";
        }
        return MessageFormat.format(this.getBase().getContent3(title, lan), getStageTitle(groupType, type, lan), rank);
    }

    public String getTopTitle(SuperCycleGroup groupType, GameLanguage lan) {
        String title = "";
        if (groupType == SuperCycleGroup.NormalWar) {
            title = "221";
        } else if (groupType == SuperCycleGroup.SpaceWar) {
            title = "321";
        } else if (groupType == SuperCycleGroup.CarnivalWar) {
            title = "421";
        }
        return this.getBase().getContent3(title, lan);
    }

    public String getStageTop10Content(SuperCycleGroup groupType, GameLanguage lan) {
        String title = "";
        if (groupType == SuperCycleGroup.NormalWar) {
            title = "219";
        } else if (groupType == SuperCycleGroup.SpaceWar) {
            title = "319";
        } else if (groupType == SuperCycleGroup.CarnivalWar) {
            title = "419";
        }
        return this.getBase().getContent3(title, lan);
    }

    public String getLastStageTop10Content(SuperCycleGroup groupType, GameLanguage lan) {
        String title = "";
        if (groupType == SuperCycleGroup.NormalWar) {
            title = "220";
        } else if (groupType == SuperCycleGroup.SpaceWar) {
            title = "320";
        } else if (groupType == SuperCycleGroup.CarnivalWar) {
            title = "420";
        }
        return this.getBase().getContent3(title, lan);
    }

    public String getTotalTop10Content(SuperCycleGroup groupType, GameLanguage lan) {
        String title = "";
        if (groupType == SuperCycleGroup.NormalWar) {
            title = "222";
        } else if (groupType == SuperCycleGroup.SpaceWar) {
            title = "322";
        } else if (groupType == SuperCycleGroup.CarnivalWar) {
            title = "422";
        }
        return this.getBase().getContent3(title, lan);
    }

    public String getTotalRewardMailContent(SuperCycleGroup groupType, GameLanguage lan, int rank) {
        String title = "";
        if (groupType == SuperCycleGroup.NormalWar) {
            title = "218";
        } else if (groupType == SuperCycleGroup.SpaceWar) {
            title = "318";
        } else if (groupType == SuperCycleGroup.CarnivalWar) {
            title = "418";
        }
        return MessageFormat.format(this.getBase().getContent3(title, lan), rank);
    }

    public String getEndViewTitle(GameLanguage lan) {
        return this.getBase().getContent3("330", lan);
    }

    public String getEndViewDesc(GameLanguage lan) {
        return this.getBase().getContent3("331", lan);
    }


    public String getTextById(String textId, GameLanguage lan) {
        return this.getBase().getContent3(textId, lan);
    }

    public List<String> getTopAlliContent(SuperCycleGroup groupType) {
        if (groupType == SuperCycleGroup.NormalWar) {

        } else if (groupType == SuperCycleGroup.SpaceWar) {
            return Lists.newArrayList("324", "325");
        } else if (groupType == SuperCycleGroup.CarnivalWar) {
            return Lists.newArrayList("424", "425");
        }
        return new ArrayList<String>();
    }

    public List<String> getTopRealmContent(SuperCycleGroup groupType) {
        if (groupType == SuperCycleGroup.NormalWar) {

        } else if (groupType == SuperCycleGroup.SpaceWar) {
            return Lists.newArrayList("326", "327", "328", "329");
        } else if (groupType == SuperCycleGroup.CarnivalWar) {
            return Lists.newArrayList("426", "427", "428", "429");
        }
        return new ArrayList<String>();
    }

    public SuperCycleTaskConf getTaskConf(SuperCycleWar war, SuperCycleType type, long userId) {
        int groupId = SuperCycleGroup.getGroup(war).id();
        int cityLvl = CityService.instance.getCityLevel(userId);
        for (SuperCycleTaskConf conf : this.taskConfs.get(groupId)) {
            if (conf.getTaskId() == type.id() && conf.getUserMinLevel() <= cityLvl && cityLvl <= conf.getUserMaxLevel()) {
                return conf;
            }
        }
        return null;
    }

    public List<ActivityScorePoint> getPoints(SuperCycleWar war, SuperCycleType type) {
        int groupId = SuperCycleGroup.getGroup(war).id();
        List<ActivityScorePoint> list = Lists.newArrayList();
        Collection<SuperCycleScoreConf> co = this.scoreConfs.get(groupId);
        for (SuperCycleScoreConf c : co) {
            if (c.getTaskId() == type.id()) {
                list.add(c.toMessage());
            }
        }
        return list;
    }

    public LinkedHashMap<Integer, Integer> getRuleOrder(SuperCycleGroup groupType) {
        List<List<Integer>> list = Lists.newArrayList();
        for (List<Integer> l : ruleOrderConfs.get(groupType.id())) {
            list.add(l);
        }
        RandomElementFactory<Integer> fac = new RandomElementFactory<Integer>();
        for (int i = 0; i < list.size(); i++) {
            fac.add(i, 1000);
        }
        List<Integer> taskIds = list.get(fac.get());

        LinkedHashMap<Integer, Integer> map = new LinkedHashMap<Integer, Integer>();
        for (int taskId : taskIds) {
            Collection<SuperCycleRuleConf> ruleConfs = this.ruleConfs.get(groupType.id());
            for (SuperCycleRuleConf rule : ruleConfs) {
                if (rule.getTaskId() == taskId) {
                    map.put(taskId, rule.getTime());
                }
            }
        }
        return map;
    }

    public int getRewardConfLimit(SuperCycleGroup group, SuperCycleReward rewardType, SuperCycleType cycleType) {
        List<Integer> ret = Lists.newArrayList();
        List<SuperCycleRewardConf> confs = this.getRewardConfList(group, rewardType, cycleType);
        for (SuperCycleRewardConf c : confs) {
            ret.add(c.getMin());
            ret.add(c.getMax());
        }
        return ret.isEmpty() ? 100 : GameUtility.max(ret);
    }

    public List<SuperCycleRewardConf> getRewardConfList(SuperCycleGroup groupType, SuperCycleReward rewardType, SuperCycleType cycleType) {
        switch (rewardType) {
        case Stage:
            List<SuperCycleRewardConf> list = Lists.newArrayList();
            for (SuperCycleRewardConf conf : this.stageRewardConfs.get(groupType.id())) {
                if (conf.getTaskId() == cycleType.id()) {
                    list.add(conf);
                }
            }
            return list;
        case User:
            return Lists.newArrayList(this.userRewardConfs.get(groupType.id()));
        case Alli:
            return Lists.newArrayList(this.alliRewardConfs.get(groupType.id()));
        case Realm:
            return Lists.newArrayList(this.realmRewardConfs.get(groupType.id()));
        }
        return new ArrayList<SuperCycleRewardConf>();
    }

    public List<Reward> getRewardRankList(SuperCycleGroup groupType, SuperCycleReward rewardType, int rankIdx, SuperCycleType cycleType) {
        List<SuperCycleRewardConf> list = this.getRewardConfList(groupType, rewardType, cycleType);
        for (SuperCycleRewardConf conf : list) {
            if (conf.inRank(rankIdx)) {
                return conf.getReward();
            }
        }
        return new ArrayList<Reward>();
    }

}
