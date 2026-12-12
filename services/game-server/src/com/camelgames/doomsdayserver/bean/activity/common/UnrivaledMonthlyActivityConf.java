package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.view.minigame.ViewUnrivaledMonthlyActivityRankReward;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import org.dom4j.Element;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class UnrivaledMonthlyActivityConf {

    protected ActivityBaseConf base;

    public static final String mail_end_reward_title = "101";
    public static final String mail_end_reward_content = "102";
    public static final String mail_top10_title = "201";
    public static final String mail_top10_content = "202";
    public static final String mail_rank_reward_title = "301";
    public static final String mail_rank_reward_content = "302";

    private int groupId = -1;
    private int joinLevel = -1;
    private int rankMinScore;
    private int freeCount;
    private int buyCount;
    private int support3Price;
    private int pickRange;
    private int moveSpeed;
    private int closeEnterTime;
    private int jump;
    private Map<Integer, Integer> buyCountGold = Maps.newHashMap();
    private List<Integer> showHero = Lists.newArrayList();
    private Map<Integer, List<Integer>> groupMap = Maps.newHashMap();
    private Map<Integer, Integer> serverGroupMap = Maps.newHashMap();
    private int maxPayRewardScore = -1;
    private Map<Integer, List<Reward>> payRewardMap = Maps.newHashMap();
    private Map<Integer, Integer> levelScoreLimit = Maps.newHashMap();
    private Set<Integer> heros = Sets.newHashSet();
    private List<RankRewardConf> rankRewardConfs = Lists.newArrayList();
    private boolean freeReward = false;
    private List<Integer> grandPrix = Lists.newArrayList();

    public UnrivaledMonthlyActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        init();
    }

    public void init() {
        parseConstant();
        parseServerGroup();
        parseLevelScoreLimit();
        parseRankReward();
        parseHeros();
        parsePayReward();
    }

    private List<Element> elements(String name) {
        Element root = base.getXml().getRootElement().element(name);
        if (root == null) {
            return Lists.newArrayList();
        }
        return root.elements();
    }

    private void parseConstant() {
        elements("base_image").forEach(e -> {
            Row row = new Row(e);
            this.joinLevel = ConfUtil.getDataLevel(row.getInt("joinlevel"));
            this.rankMinScore = row.getInt("RankMinScore");
            this.showHero = GameUtility.convertStringToList(row.getString("showHero"), Integer.class);
            this.freeCount = row.getInt("freeCount");
            this.buyCount = row.getInt("buyCount");
            this.buyCountGold = GameUtility.convertListStringToMap(row.getString("buyCountGold"));
            this.support3Price = row.getInt("support3Price");
            this.pickRange = row.getInt("pickRange");
            this.moveSpeed = row.getInt("moveSpeed");
            this.closeEnterTime = row.getInt("closeEnterTime");
            this.jump = row.getInt("Jump");
            this.grandPrix = GameUtility.convertStringToList(row.getString("grandPrix"), Integer.class);
        });
    }

    private void parseServerGroup() {
        elements("match_group").forEach(e -> {
            Row row = new Row(e);
            int groupId = row.getInt("groupId");
            for (String s : row.getString("serverIds").split(",")) {
                int serverId = Integer.parseInt(s);
                serverGroupMap.put(serverId, groupId);
                if (serverId == ConstantConfig.server_id) {
                    this.groupId = groupId;
                }
            }
            groupMap.put(groupId, GameUtility.convertStringToList(row.getCellByName("serverIds").getString(), Integer.class));
        });
    }

    private void parseLevelScoreLimit() {
        elements("level_score_limit").forEach(e -> {
            Row row = new Row(e);
            int level = row.getInt("level");
            int score = row.getInt("max_score");
            levelScoreLimit.put(level, score);
        });
    }

    private void parseRankReward() {
        elements("rank_reward").forEach(e -> {
            Row row = new Row(e);
            String indStr = row.getString("ind");
            String[] inds = indStr.split(",");
            List<Reward> rewards = ConfUtil.parseRewardStr(row.getString("reward"));
            RankRewardConf conf = new RankRewardConf(Integer.parseInt(inds[0]), Integer.parseInt(inds[1]), rewards);
            rankRewardConfs.add(conf);
        });
    }

    private void parseHeros() {
        elements("hero").forEach(e -> {
            Row row = new Row(e);
            int available = row.getInt("available");
            if (available == 1) {
                int heroGid = row.getInt("hero");
                heros.add(heroGid);
            }
        });
    }

    private void parsePayReward() {
        elements("pay_reward").forEach(e -> {
            Row row = new Row(e);
            int recharge = row.getInt("recharge");
            maxPayRewardScore = Math.max(recharge, maxPayRewardScore);
            List<Reward> rewards = ConfUtil.parseRewardStr(row.getString("reward"));
            payRewardMap.put(recharge, Collections.unmodifiableList(rewards));
            if (recharge == 0 && !rewards.isEmpty()) {
                freeReward = true;
            }
        });
    }

    public class RankRewardConf {
        int startIndex;
        int endIndex;
        List<Reward> rewards = Lists.newArrayList();

        public RankRewardConf() {

        }

        public RankRewardConf(int startInd, int endInd, List<Reward> rewards) {
            this.startIndex = startInd;
            this.endIndex = endInd;
            this.rewards = rewards;
        }

        public int getStartIndex() {
            return startIndex;
        }

        public List<Reward> getRewards() {
            return rewards;
        }

        public int getEndIndex() {
            return endIndex;
        }
    }

    public ActivityBaseConf getBase() {
        return this.base;
    }

    public int getGroupId() {
        return groupId;
    }

    public Map<Integer, Integer> getServerGroupMap() {
        return serverGroupMap;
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

    public Map<Integer, List<Reward>> getPayRewardMap() {
        return payRewardMap;
    }

    public Set<Integer> getHeros() {
        return heros;
    }

    public int getJoinLevel() {
        return joinLevel;
    }

    public int getRankMinScore() {
        return rankMinScore;
    }

    public List<Integer> getShowHero() {
        return showHero;
    }

    public int getFreeCount() {
        return freeCount;
    }

    public int getBuyCount() {
        return buyCount;
    }

    public Map<Integer, Integer> getBuyCountGold() {
        return buyCountGold;
    }

    public int getSupport3Price() {
        return support3Price;
    }

    public int getPickRange() {
        return pickRange;
    }

    public int getMoveSpeed() {
        return moveSpeed;
    }

    public int getCloseEnterTime() {
        return closeEnterTime;
    }

    public int getJump() {
        return jump;
    }

    public List<Integer> getGrandPrix() {
        return grandPrix;
    }

    public List<Reward> getRankReward(int rank) {
        List<Reward> rewards = Lists.newArrayList();
        for (RankRewardConf rankRewardConf : rankRewardConfs) {
            if (rank >= rankRewardConf.startIndex && rank <= rankRewardConf.endIndex) {
                rewards.addAll(rankRewardConf.rewards);
                break;
            }
        }
        return rewards;
    }

    public Map<Integer, Integer> getLevelScoreLimit() {
        return levelScoreLimit;
    }

    public int getMaxPayRewardScore() {
        return maxPayRewardScore;
    }

    public boolean isFreeReward() {
        return freeReward;
    }

    public int getMextPayRewardScore(int score) {
        int nextRewardScore = Integer.MAX_VALUE;
        for (Map.Entry<Integer, List<Reward>> entry : payRewardMap.entrySet()) {
            if (entry.getKey() > score && nextRewardScore > entry.getKey()) {
                nextRewardScore = entry.getKey();
            }
        }
        return nextRewardScore;
    }

    public List<ViewUnrivaledMonthlyActivityRankReward> toViewRankReward() {
        List<ViewUnrivaledMonthlyActivityRankReward> views = Lists.newArrayList();
        for (RankRewardConf rankRewardConf : rankRewardConfs) {
            ViewUnrivaledMonthlyActivityRankReward view = new ViewUnrivaledMonthlyActivityRankReward();
            view.beginIndex = rankRewardConf.getStartIndex();
            view.endIndex = rankRewardConf.getEndIndex();
            view.rewards = rankRewardConf.getRewards();
            views.add(view);
        }
        return views;
    }
}
