package com.camelgames.doomsdayserver.configs.fifthanniversary;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityRankReward;
import com.camelgames.doomsdayserver.messagepack.messages.view.fifthAnniversary.ViewGiveFlowerRankReward;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import org.dom4j.Element;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class FifthAnniversaryGiveFlowerConf extends CommonActivityConf {

    private int groupId = -1;
    private Map<Integer, List<Integer>> groupMap = Maps.newHashMap();
    private Map<Integer, Integer> serverGroupMap = Maps.newHashMap();
    private List<RankRewardConf> personalFlowerRankRewards = Lists.newArrayList();
    private List<RankRewardConf> personalGiveFlowerRankRewards = Lists.newArrayList();
    private List<SubRewardConf> mileStoneRewards = Lists.newArrayList();
    private Set<Integer> newTipsSet = Sets.newHashSet();
    private Map<Integer, GiftConf> giftConfMap = Maps.newHashMap();
    private Map<Integer, CharmRewardConf> charmRewardConfMap = Maps.newHashMap();
    private Set<Integer> charmNewTipsSet = Sets.newHashSet();
    private boolean showNewTip;
    private int personalRankMax = -1;
    private int personalGiveRankMax = -1;
    private int rankLimit = 200; // 排行榜显示上限

    private int needCityLevel; // 参加主城限制
    private int chatCost; // 送花频道cost黄金
    private int shareGlobal; // 世界分享cost黄金
    private int shareActivity; // 活动分享cost黄金
    private int chatCD;
    private int sendPoint; // 上榜最低积分
    private int receivePoint; // 上榜最低积分
    private int maxMileStoneLevel = 0;
    private int chatTrigger; // 送花开关
    private int iconTrigger; // 主界面icon开关

    private int bigmapTrigger; // 大地图开关

    private int effectTrigger;
    private int loveLimit;

    public static final String mail_give_flower_title = "101";
    public static final String mail_give_flower_content = "102";
    public static final String mail_flower_title = "201";
    public static final String mail_flower_content = "202";
    public static final String mail_top10_flower_title = "301";
    public static final String mail_top10_flower_content = "302";
    public static final String mail_flower_end_reward_title = "401";
    public static final String mail_flower_end_reward_content = "402";

    @Override
    public void init() {
        parseBaseImage();
        parseConstant();
        parseRewards();
        parseGroups();
        parseTasks();
        parseGift();
        parseCharmRewards();
    }

    private void parseBaseImage() {
        Element root = base.getXml().getRootElement().element("base_image");
        if (root == null) return;
        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        for (Element element : childElements) {
            Row row = new Row(element);
            showNewTip = row.getInt("new", 0) == 1;
        }
    }

    private void parseConstant() {
        elements("constant").forEach(e -> {
            Row row = new Row(e);
            this.needCityLevel = ConfUtil.getDataLevel(row.getInt("cityLevel"));
            this.chatCost = row.getInt("chatcostgold");
            this.chatCD = row.getInt("chatCD");
            this.sendPoint = row.getInt("sendpoint");
            this.receivePoint = row.getInt("getpoint");
            this.chatTrigger = row.getInt("chattriger");
            this.iconTrigger = row.getInt("icontriger");
            this.bigmapTrigger = row.getInt("bigmaptriger");
            this.effectTrigger = row.getInt("effectTriger");
            this.shareGlobal = row.getInt("shareglobal");
            this.shareActivity = row.getInt("shareactive");
            this.loveLimit = row.getInt("LOVElimit");
        });
    }

    private void parseRewards() {
        elements("rank_rewards").forEach(e -> {
            Row row = new Row(e);
            int type = row.getInt("send_or_get");
            if (type == 2) {
                String indStr = row.getString("stageId");
                String[] inds = indStr.split(";");
                List<Reward> rewards = ConfUtil.parseRewardStr(row.getString("rewards"));
                RankRewardConf conf = new RankRewardConf(Integer.parseInt(inds[0]), Integer.parseInt(inds.length > 1 ? inds[1] : inds[0]), rewards);
                personalFlowerRankRewards.add(conf);
                if (conf.getEndIndex() >= this.personalRankMax) {
                    this.personalRankMax = conf.getEndIndex();
                }
            } else if (type == 1) {
                String indStr = row.getString("stageId");
                String[] inds = indStr.split(";");
                List<Reward> rewards = ConfUtil.parseRewardStr(row.getString("rewards"));
                RankRewardConf conf = new RankRewardConf(Integer.parseInt(inds[0]), Integer.parseInt(inds.length > 1 ? inds[1] : inds[0]), rewards);
                personalGiveFlowerRankRewards.add(conf);
                if (conf.getEndIndex() >= this.personalGiveRankMax) {
                    this.personalGiveRankMax = conf.getEndIndex();
                }
            }
        });
    }

    private void parseGroups() {
        elements("servergroup").forEach(e -> {
            Row row = new Row(e);
            int groupId = row.getInt("groupId");
            for (String s : row.getString("server").split(",")) {
                int serverId = Integer.parseInt(s);
                serverGroupMap.put(serverId, groupId);
                if (serverId == ConstantConfig.server_id) {
                    this.groupId = groupId;
                }
            }
            groupMap.put(groupId, GameUtility.convertStringToList(row.getCellByName("server").getString(), Integer.class));
        });
    }

    private void parseTasks() {
        elements("milestone_rewards").forEach(e -> {
            Row row = new Row(e);
            SubRewardConf taskConf = new SubRewardConf(row);
            mileStoneRewards.add(taskConf);
            if (maxMileStoneLevel < taskConf.getLevel()) {
                maxMileStoneLevel = taskConf.getLevel();
            }
            if (taskConf.isNew()) {
                newTipsSet.add(taskConf.getLevel());
            }
        });
        mileStoneRewards.sort((Comparator.comparingInt(SubRewardConf::getLevel)));
    }

    private void parseGift() {
        elements("gift").forEach(e -> {
            Row row = new Row(e);
            GiftConf conf = new GiftConf(row);
            giftConfMap.put(conf.getGroupId(), conf);
        });
    }

    private void parseCharmRewards() {
        elements("charm_rewards").forEach(e -> {
            Row row = new Row(e);
            CharmRewardConf conf = new CharmRewardConf(row);
            charmRewardConfMap.put(conf.getLevel(), conf);
            if (conf.isNew()) {
                charmNewTipsSet.add(conf.getLevel());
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

        public final ActivityRankReward toMessage() {
            ActivityRankReward message = new ActivityRankReward();
            message.startIndex = startIndex;
            message.endIndex = endIndex;
            message.rewards = rewards;
            return message;
        }

        public boolean isCurrentReward(int rank) {
            if (rank >= startIndex && rank <= endIndex) {
                return true;
            }
            return false;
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

    public class SubRewardConf {
        int level;
        int buyNum;
        List<Reward> levelRewards = Lists.newArrayList();
        boolean isNew;
        List<Reward> shineRewards = Lists.newArrayList();

        public SubRewardConf(Row row) {
            this.level = row.getInt("level");
            this.buyNum = row.getInt("buy_num");
            if (row.getString("milestone_rewards") != null) {
                this.levelRewards = ConfUtil.parseRewardStr(row.getString("milestone_rewards"));
            }
            this.isNew = row.getInt("new", 0) == 1;
            if (row.getString("shine") != null) {
                this.shineRewards = ConfUtil.parseRewardStr(row.getString("shine"));
            }
        }

        public int getLevel() {
            return level;
        }

        public int getDataLevel() {
            return ConfUtil.getDataLevel(level);
        }

        public int getBuyNum() {
            return buyNum;
        }

        public List<Reward> getLevelRewards() {
            return levelRewards;
        }

        public boolean isNew() {
            return isNew;
        }

        public List<Reward> getShineRewards() {
            return shineRewards;
        }
    }

    public class GiftConf {
        int groupId;
        String iconName;
        int cost;
        int costItemGid;
        int charm;
        int notice;

        public GiftConf(Row row) {
            this.groupId = row.getInt("groupId");
            this.iconName = row.getString("iconname");
            this.cost = row.getInt("cost");
            this.costItemGid = row.getInt("costitemGid");
            this.charm = row.getInt("charm");
            this.notice = row.getInt("notice");
        }

        public int getGroupId() {
            return groupId;
        }

        public String getIconName() {
            return iconName;
        }

        public int getCostItemGid() {
            return costItemGid;
        }

        public int getCost() {
            return cost;
        }

        public int getCharm() {
            return charm;
        }

        public int getNotice() {
            return notice;
        }

    }

    public class CharmRewardConf {
        int level;
        int charmNum;
        List<Reward> charmRewards = Lists.newArrayList();
        boolean isNew;

        public CharmRewardConf(Row row) {
            this.level = row.getInt("level");
            this.charmNum = row.getInt("charm_num");
            if (row.getString("milestone_rewards") != null) {
                this.charmRewards = ConfUtil.parseRewardStr(row.getString("milestone_rewards"));
            }
            this.isNew = row.getInt("new", 0) == 1;
        }

        public int getLevel() {
            return level;
        }

        public int getCharmNum() {
            return charmNum;
        }

        public List<Reward> getCharmRewards() {
            return charmRewards;
        }

        public boolean isNew() {
            return isNew;
        }
    }

    public List<Reward> getFlowerRankReward(int rank) {
        List<Reward> rewards = Lists.newArrayList();
        for (RankRewardConf personalFlowerRankReward : personalFlowerRankRewards) {
            if (rank >= personalFlowerRankReward.startIndex && rank <= personalFlowerRankReward.endIndex) {
                rewards.addAll(personalFlowerRankReward.rewards);
                break;
            }
        }
        return rewards;
    }

    public List<Reward> getGiveFlowerRankReward(int rank) {
        List<Reward> rewards = Lists.newArrayList();
        for (RankRewardConf personalFlowerRankReward : personalGiveFlowerRankRewards) {
            if (rank >= personalFlowerRankReward.startIndex && rank <= personalFlowerRankReward.endIndex) {
                rewards.addAll(personalFlowerRankReward.rewards);
                break;
            }
        }
        return rewards;
    }

    public int getGroupId() {
        return groupId;
    }

    public int getPersonalRankMax() {
        return personalRankMax;
    }

    public int getRankLimit() {
        return rankLimit;
    }

    public int toScore(int effectId, int count) {
        int score = 0;
        if (giftConfMap.containsKey(effectId)) {
            score += giftConfMap.get(effectId).getCharm() * count;
        }
        return score;
    }

    public GiftConf getGiftConf(int effectId) {
        return giftConfMap.get(effectId);
    }

    public List<GiftConf> getGiftConfs() {
        return giftConfMap.values().stream().collect(Collectors.toList());
    }

    public List<SubRewardConf> getMileStoneRewards() {
        return mileStoneRewards;
    }

    public List<Integer> getGroupServers(int groupId) {
        return groupMap.get(groupId);
    }

    public boolean isSameGroup(int serverA, int serverB) {
        return serverGroupMap.containsKey(serverA) ? serverGroupMap.get(serverA).equals(serverGroupMap.get(serverB)) : false;
    }

    public Map<Integer, Integer> getServerGroup() {
        return serverGroupMap;
    }

    public int getServerGroupId(int serverId) {
        return serverGroupMap.getOrDefault(serverId, -1);
    }

    public boolean isActValid() {
        return base.getBeginTime() < Time.nowInt() && Time.nowInt() < base.getEndTime();
    }

    public int getNeedCityLevel() {
        return needCityLevel;
    }

    public int getChatCost() {
        return chatCost;
    }

    public int getShareGlobal() {
        return shareGlobal;
    }

    public int getShareActivity() {
        return shareActivity;
    }

    public int getChatCD() {
        return chatCD;
    }

    public int getSendPoint() {
        return sendPoint;
    }

    public int getReceivePoint() {
        return receivePoint;
    }

    public int getChatTrigger() {
        return chatTrigger;
    }

    public int getIconTrigger() {
        return iconTrigger;
    }

    public int getBigmapTrigger() {
        return bigmapTrigger;
    }

    public int getEffectTrigger() {
        return effectTrigger;
    }

    public int getLoveLimit() {
        return loveLimit;
    }

    public int getLoveScoreLimit() {
        int loveCharm = 0;
        for (GiftConf giftConf : giftConfMap.values()) {
            if (giftConf.getCostItemGid() == GlobalType.fifthAnniversaryLove.id()) {
                loveCharm = giftConf.getCharm();
                break;
            }
        }
        return loveCharm * getLoveLimit();
    }

    public boolean isLoveEffectId(int effectId) {
        GiftConf conf = giftConfMap.get(effectId);
        if (conf != null) {
            return conf.getCostItemGid() == GlobalType.fifthAnniversaryLove.id();
        }
        return false;
    }

    public Set<Integer> getNewTipsSet() {
        return newTipsSet;
    }

    public Set<Integer> getCharmNewTipsSet() {
        return charmNewTipsSet;
    }

    public boolean isShowNewTip() {
        return showNewTip;
    }

    public Map<Integer, CharmRewardConf> getCharmRewardConfMap() {
        return charmRewardConfMap;
    }

    public int getNextRewardLevel(int currentLevel) {
        for (SubRewardConf mileStoneReward : mileStoneRewards) {
            if (mileStoneReward.getLevel() > currentLevel && !mileStoneReward.getLevelRewards().isEmpty()) {
                return mileStoneReward.getLevel();
            }
        }
        return maxMileStoneLevel;
    }

    public int getMaxMileStoneLevel() {
        return ConfUtil.getDataLevel(maxMileStoneLevel);
    }

    public List<ViewGiveFlowerRankReward> toShowReward() {
        List<ViewGiveFlowerRankReward> rewards = Lists.newArrayList();
        for (RankRewardConf personalFlowerRankReward : personalFlowerRankRewards) {
            ViewGiveFlowerRankReward reward = new ViewGiveFlowerRankReward();
            reward.startIndex = personalFlowerRankReward.getStartIndex();
            reward.endIndex = personalFlowerRankReward.getEndIndex();
            reward.rewardList = personalFlowerRankReward.getRewards();
            rewards.add(reward);
        }
        return rewards;
    }

    public List<ViewGiveFlowerRankReward> toGiveShowReward() {
        List<ViewGiveFlowerRankReward> rewards = Lists.newArrayList();
        for (RankRewardConf personalFlowerRankReward : personalGiveFlowerRankRewards) {
            ViewGiveFlowerRankReward reward = new ViewGiveFlowerRankReward();
            reward.startIndex = personalFlowerRankReward.getStartIndex();
            reward.endIndex = personalFlowerRankReward.getEndIndex();
            reward.rewardList = personalFlowerRankReward.getRewards();
            rewards.add(reward);
        }
        return rewards;
    }
}
