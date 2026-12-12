package com.camelgames.doomsdayserver.configs.fourthanniversary;

import com.camelgames.doomsdayserver.GameEnums.FourthAnniversaryBpTask;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserFourthAnniversaryBpAct;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFourthAnniversaryBpReward;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFourthAnniversaryBpTask;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Range;
import com.google.common.collect.RangeMap;
import com.google.common.collect.TreeRangeMap;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class FourthAnniversaryBpConf extends CommonActivityConf {

    // 文本描述
    private static final String idx_text = "text";
    // 背景图等通用配置
    private static final String idx_base_image = "base_image";
    // 奖励任务表
    private static final String idx_task = "daily_task";
    // 奖励积分表
    private static final String idx_task_score = "daily_task_score";
    private List<TaskConf> taskConfList = Lists.newArrayList();
    // key:level
    private Map<Integer, ScoreRewardConf> scoreRewardMap = Maps.newHashMap();
    private RangeMap<Integer, Integer> scoreInternalMap = TreeRangeMap.create();
    private List<Reward> showReward;
    private List<Integer> showRewardGidOrder;

    @Override
    public void init() {
        parseConf();
        parseTask();
        parseScoreReward();
    }

    private void parseScoreReward() {
        Map<Integer, ScoreRewardConf> srMap = Maps.newTreeMap();
        elements(idx_task_score).forEach(e -> {
            ScoreRewardConf s = new ScoreRewardConf(new Row(e));
            srMap.put(s.getLevel(), s);
        });
        this.scoreRewardMap = srMap;
        List<Reward> showRewardList = scoreRewardMap.entrySet().stream().flatMap(conf -> {
            List<Reward> allReward = Lists.newArrayList();
            //allReward.addAll(conf.getValue().freeReward);
            allReward.addAll(conf.getValue().paidReward);
            return allReward.stream();
        }).collect(Collectors.toList());
        showRewardList = RewardUtil.combine(showRewardList);
        TreeMap<Integer, List<Reward>> showRewards = Maps.newTreeMap();
        showRewardList.forEach(r -> {
            int index = showRewardGidOrder.indexOf(r.getId());
            if (index < 0) {
                index = r.getId();
            }
            showRewards.computeIfAbsent(index, v -> Lists.newArrayList()).add(r);
        });
        List<Reward> showReward = Lists.newArrayList();
        for (Map.Entry<Integer, List<Reward>> r : showRewards.entrySet()) {
            List<Reward> rewards = r.getValue();
            if (rewards.size() > 1) {
                rewards = r.getValue().stream().sorted(Comparator.comparingInt(Reward::getLevel).reversed()).collect(Collectors.toList());
            }
            showReward.addAll(rewards);
        }
        this.showReward = showReward;
        RangeMap<Integer, Integer> siMap = TreeRangeMap.create();
        int preScore = 0;
        // 初始等级为0
        int preLevel = 0;
        for (ScoreRewardConf conf : srMap.values()) {
            siMap.put(Range.closedOpen(preScore, conf.score), preLevel);
            preLevel = conf.level;
            preScore = conf.score;
        }
        siMap.put(Range.atLeast(preScore), preLevel);
        this.scoreInternalMap = siMap;
    }

    private void parseTask() {
        List<TaskConf> taskConfList = Lists.newArrayList();
        elements(idx_task).forEach(e -> {
            taskConfList.add(new TaskConf(new Row(e)));
        });
        this.taskConfList = taskConfList.stream().sorted(Comparator.comparing(t -> t.getOrder())).collect(Collectors.toList());
    }

    private void parseConf() {
        //elements(idx_text).forEach(e -> {
        //    // 文本
        //});
        elements(idx_base_image).forEach(e -> {
            Row row = new Row(e);
            this.showRewardGidOrder = GameUtility.convertStringToList(row.getCellByName("show_reward_gid_order").getString(), Integer.TYPE);
        });
    }

    public List<TaskConf> getTasks() {
        return taskConfList;
    }

    public TaskConf getTask(final FourthAnniversaryBpTask taskId) {
        Optional<TaskConf> taskConf = getTasks().stream().filter(t -> t.getId() == taskId.id()).findFirst();
        if (taskConf.isPresent()) {
            return taskConf.get();
        }
        return null;
    }

    public Map<Integer, ScoreRewardConf> getScoreRewardMap() {
        return scoreRewardMap;
    }

    public ScoreRewardConf getScoreRewardConf(int level) {
        return scoreRewardMap.get(level);
    }

    public boolean isValidLevel(int level) {
        return scoreRewardMap.containsKey(level);
    }
    public List<Reward> getLayerReward(int level, boolean isSenior) {
        return isSenior ? scoreRewardMap.get(level).paidReward : scoreRewardMap.get(level).freeReward;
    }

    public Integer getBpLevel(int score) {
        return scoreInternalMap.get(score);
    }

    public Integer getBpExp(int score) {
        Range<Integer> scoreInternal = scoreInternalMap.getEntry(score).getKey();
        if (scoreInternal.hasUpperBound()) {
            return score - scoreInternal.lowerEndpoint();
        }
        // bp积分到了满级的情况
        Range<Integer> preLevel = preLevel(score);
        return preLevel.upperEndpoint() - preLevel.lowerEndpoint();
    }

    public Integer getBpMaxExp(int score) {
        Range<Integer> scoreInternal = scoreInternalMap.getEntry(score).getKey();
        if (scoreInternal.hasUpperBound()) {
            return scoreInternal.upperEndpoint() - scoreInternal.lowerEndpoint();
        }
        // bp积分到了满级的情况
        Range<Integer> preLevel = preLevel(score);
        return preLevel.upperEndpoint() - preLevel.lowerEndpoint();
    }

    /**
     * 积分值为score时所对应的等级的前一级，如果当前等级是0级，则返回0级对应的范围
     */
    private Range<Integer> preLevel(int score) {
        return (Range<Integer>) scoreInternalMap.asMapOfRanges().keySet().toArray()[Math.max(getBpLevel(score) - 1, 0)];
    }

    public List<Reward> getShowReward() {
        return showReward;
    }

    public static class TaskConf {
        private int order;
        private int id;
        // 每次完成任务的目标值
        private int target;
        // 任务可完成的次数
        private int achieveCount;
        // 每次完成任务奖励的积分
        private int score;
        private int jumpType;
        private int jump;

        public TaskConf(Row row) {
            order = row.getCellByName("orderId").getInt();
            id = row.getCellByName("mission").getInt();
            target = row.getCellByName("target").getInt();
            achieveCount = row.getCellByName("achieve_count").getInt();
            score = row.getCellByName("score").getInt();
            jumpType = row.getCellByName("jumpType").getInt();
            jump = row.getCellByName("jump").getInt();
        }

        public ViewFourthAnniversaryBpTask toView() {
            ViewFourthAnniversaryBpTask view = new ViewFourthAnniversaryBpTask();
            view.order = order;
            view.id = id;
            view.target = target;
            view.achieveCount = achieveCount;
            view.score = score;
            view.jumpType = jumpType;
            view.jump = jump;
            return view;
        }

        public int getOrder() {
            return order;
        }

        public int getId() {
            return id;
        }

        public int getTarget() {
            return target;
        }

        public int getAchieveCount() {
            return achieveCount;
        }

        public int getScore() {
            return score;
        }

        public int getJumpType() {
            return jumpType;
        }

        public int getJump() {
            return jump;
        }
    }

    public static class ScoreRewardConf {
        private int id;
        private int level;
        private int special;
        private int score;
        private List<Reward> freeReward;
        private List<Reward> paidReward;

        public ScoreRewardConf(Row row) {
            id = row.getCellByName("id").getInt();
            level = row.getCellByName("lv").getInt();
            special = row.getCellByName("special").getInt();
            score = row.getCellByName("score").getInt();
            freeReward = ConfUtil.parseRewardStr(row.getCellByName("freeReward").getString());
            paidReward = ConfUtil.parseRewardStr(row.getCellByName("paidReward").getString());
        }

        public ViewFourthAnniversaryBpReward toView() {
            ViewFourthAnniversaryBpReward view = new ViewFourthAnniversaryBpReward();
            view.level = level;
            view.special = special;
            view.freeRewardList = freeReward;
            view.paidRewardList = paidReward;
            return view;
        }

        public ViewFourthAnniversaryBpReward toView(int bpLevel, UserFourthAnniversaryBpAct userAct) {
            ViewFourthAnniversaryBpReward view = toView();
            if (bpLevel >= this.level) {
                view.freeRewardState = 1;
                if (userAct != null && userAct.isUnlockSenior()) {
                    view.paidRewardState = 1;
                }
            }
            if (userAct != null) {
                view.freeRewardState = userAct.hasLayer(view.level) ? 2 : view.freeRewardState;
                if (userAct.isUnlockSenior()) {
                    view.paidRewardState = userAct.hasLayerSenior(view.level) ? 2 : view.paidRewardState;
                }
            }
            return view;
        }

        public int getId() {
            return id;
        }

        public int getLevel() {
            return level;
        }

        public int getSpecial() {
            return special;
        }

        public int getScore() {
            return score;
        }

        public List<Reward> getFreeReward() {
            return freeReward;
        }

        public List<Reward> getPaidReward() {
            return paidReward;
        }
    }

}
