package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.TreeMap;

import com.google.common.collect.Range;
import com.google.common.collect.RangeMap;
import com.google.common.collect.TreeRangeMap;
import org.dom4j.Element;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.InCityWarActivityLevelRewardConf;
import com.camelgames.doomsdayserver.configs.InCityWarActivityRankConf;
import com.camelgames.doomsdayserver.configs.InCityWarActivityRewardConf;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.activity.FeedBoxActSubTaskConf;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class InCityWarActivityConf extends CommonActivityConf {

    // 补发等级奖励
    public static final String mail_title_level_reward = "101";
    public static final String mail_content_level_reward = "102";
    // TOP10
    public static final String mail_title_top10 = "201";
    public static final String mail_content_top10 = "202";

    private int userMinCityLevel;
    private int groupId;
    protected long connectEventId;
    private boolean isOpen;
    private int rankScoreLimit;
    Map<Integer, Integer> subtasks1;
    Map<Integer, Integer> subtasks2;
    Map<Integer, Integer> subtasks3;
    Map<Integer, Integer> subtasks4;
    List<InCityWarActivityRewardConf> rewardConfs = Lists.newArrayList();
    List<InCityWarActivityRankConf> rankConfs = Lists.newArrayList();
    List<InCityWarActivityLevelRewardConf> levelRewardConfs = Lists.newArrayList();
    private RangeMap<Integer, Integer> powerScoreLimitMap = TreeRangeMap.create();
    private final Map<Integer, Integer> levelScoreLimitMap = Maps.newHashMap();

    @Override
    public void init() {
        parseBaseImageSheet();
        parseMatchGroupSheet();
        parseSubtasks();
        parseRewardConf();
        parseRankConf();
        parseLevelScoreLimit();
        parseLevelReward();
        parsePowerScoreLimit();
    }

    private void parsePowerScoreLimit() {
        RangeMap<Integer, Integer> limitMap = TreeRangeMap.create();
        List<Element> powerScoreLimit = elements("power_score_limit");
        Integer preKey = 0;
        for (Element e : powerScoreLimit) {
            Row row = new Row(e);
            Integer power = row.getCellByName("level").getInt();
            Integer score = row.getCellByName("max_score").getInt();
            limitMap.put(Range.openClosed(preKey, power), score);
            preKey = power;
        }
        this.powerScoreLimitMap = limitMap;
    }

    private void parseLevelReward() {
        elements("level_reward").forEach(e -> {
            this.levelRewardConfs.add(new InCityWarActivityLevelRewardConf(new Row(e)));
        });
    }

    private void parseRankConf() {
        Element root = base.getXml().getRootElement().element("rank_reward");
        if (root == null)
            return;
        List<InCityWarActivityRankConf> confs = Lists.newArrayList();
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            InCityWarActivityRankConf conf = new InCityWarActivityRankConf(row);
            confs.add(conf);
        }
        this.rankConfs = confs;
    }

    private void parseRewardConf() {
        Element root = base.getXml().getRootElement().element("score_reward");
        if (root == null)
            return;

        List<InCityWarActivityRewardConf> confs = Lists.newArrayList();
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            InCityWarActivityRewardConf conf = new InCityWarActivityRewardConf(row);
            confs.add(conf);
        }
        if (confs.size() > 0) {
            confs.get(confs.size() - 1).setMaxLevel(Integer.MAX_VALUE);
            for (int i = confs.size() - 2; i >= 0; --i) {
                InCityWarActivityRewardConf conf = confs.get(i);
                InCityWarActivityRewardConf nextConf = confs.get(i + 1);
                Assertion.isTrue(conf.getMinLevel() <= nextConf.getMinLevel(), "InCityWarActivity conf error! score_reward level error!");
                if (conf.getMinLevel() == nextConf.getMinLevel()) {
                    conf.setMaxLevel(nextConf.getMaxLevel());
                } else {
                    conf.setMaxLevel(nextConf.getMinLevel() - 1);
                }
            }
        }
        this.rewardConfs = confs;
    }

    private void parseSubtasks() {
        subtasks1 = new TreeMap<>();
        subtasks2 = new TreeMap<>();
        subtasks3 = new TreeMap<>();
        subtasks4 = new TreeMap<>();
        Element root = base.getXml().getRootElement().element("Subtasks");
        if (root == null) {
            return;
        }

        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            String idStr = row.getCellByName("ID").getString();
            int jump = row.getCellByName("jump").getInt();

            String firstIntStr = idStr.trim().substring(0,1);
            int id = Integer.parseInt(idStr);
            if(firstIntStr.equals("1")){
                subtasks1.put(id, jump);
            }else if(firstIntStr.equals("2")){
                subtasks2.put(id, jump);
            }else if(firstIntStr.equals("3")){
                subtasks3.put(id, jump);
            }else if(firstIntStr.equals("4")){
                subtasks4.put(id, jump);
            }else{
                throw new IllegalArgumentException("No such config type");
            }

        }
    }

    private void parseBaseImageSheet() {
        Element root = base.getXml().getRootElement().element("base_image");
        Row row = new Row((Element) root.elements().get(0));
        userMinCityLevel = ConfUtil.getDataLevel(row.getCellByName("joinlevel").getInt(1));
        this.connectEventId = row.getInt("eventID", 0);
        isOpen = row.getInt("isOpen", 0) == 1;
        this.rankScoreLimit = row.getInt("RankMinScore", 0);
    }

    @Deprecated
    private void parseLevelScoreLimit() {
        Element root = base.getXml().getRootElement().element("level_score_limit");
        if (root == null) {
            LoggerService.debug("incitywar level limit - init config no level score limit conf");
            return;
        }
        List<Element> childElements = root.elements();
        for (Element element : childElements) {
            Row row = new Row(element);
            int level = ConfUtil.getDataLevel(row.getInt("level"));
            int maxScore = row.getInt("max_score");

            levelScoreLimitMap.put(level, maxScore);
        }
    }

    private void parseMatchGroupSheet() {
        Element root = base.getXml().getRootElement().element("match_group");
        if (root == null) {
            this.groupId = ConstantConfig.server_id;
        } else {
            @SuppressWarnings("unchecked")
            List<Element> childElements = root.elements();
            boolean findGroup = false;
            for (Element element : childElements) {
                Row row = new Row(element);
                int groupId = row.getInt("groupId");
                List<Integer> servers = GameUtility.splitAsIntegerList(row.getString("serverIds"), ",");
                if (servers.contains(ConstantConfig.server_id)) {
                    this.groupId = groupId;
                    findGroup = true;
                    break;
                }
            }
            if (!findGroup) {
                throw new RuntimeException(
                        "can not find incitywar activity server group! server=" + ConstantConfig.server_id + ", activityId=" + this.getBase().getId());
            }
        }
    }

    public int getUserMinCityLevel() {
        return userMinCityLevel;
    }

    public int getGroupId() {
        return groupId;
    }

    public long getConnectEventId() {
        return connectEventId;
    }

    public List<FeedBoxActSubTaskConf> getSubTask1(GameLanguage language){
        return getSubtasks(language,subtasks1);
    }

    public List<FeedBoxActSubTaskConf> getSubTask2(GameLanguage language){
        return getSubtasks(language,subtasks2);
    }

    public List<FeedBoxActSubTaskConf> getSubTask3(GameLanguage language){
        return getSubtasks(language,subtasks3);
    }

    public List<FeedBoxActSubTaskConf> getSubTask4(GameLanguage language){
        return getSubtasks(language,subtasks4);
    }

    private List<FeedBoxActSubTaskConf> getSubtasks(GameLanguage language, Map<Integer, Integer> subtasks) {
        List<FeedBoxActSubTaskConf> subTasks = new ArrayList<FeedBoxActSubTaskConf>();
        for (Entry<Integer, Integer> entry : subtasks.entrySet()) {
            FeedBoxActSubTaskConf sub = new FeedBoxActSubTaskConf();
            sub.id = entry.getKey();
            sub.jump = entry.getValue();
            sub.description = base.getl10nText(String.valueOf(sub.id), language);
            subTasks.add(sub);
        }
        return subTasks;
    }

    @Override
    public ActivityExhibitionItem toExhibitonItem(long userId) {
        return CityService.instance.getCityLevel(userId) >= userMinCityLevel ? super.toExhibitonItem(userId) : null;
    }

    public List<Reward> computeScoreReward(int score, int cityLevel) {
        List<Reward> rewards = Lists.newArrayList();
        for (InCityWarActivityRewardConf conf : this.rewardConfs) {
            if (conf.levelValid(cityLevel)) {
                Reward r = conf.computeReward(score);
                if (r.getCount() > 0) {
                    rewards.add(r);
                }
            }
        }
        return rewards;
    }

    public List<Reward> getDisplayScoreReward(int cityLevel) {
        List<Reward> rewards = Lists.newArrayList();
        for (InCityWarActivityRewardConf conf : this.rewardConfs) {
            if (conf.levelValid(cityLevel)) {
                rewards.add(conf.getDisplayReward());
            }
        }
        return rewards;
    }

    public List<Reward> getRankReward(int rank) {
        for (InCityWarActivityRankConf conf : this.rankConfs) {
            if (conf.inRank(rank)) {
                return conf.getRewards();
            }
        }
        return null;
    }

    public List<InCityWarActivityRankConf> getRankConfs() {
        return rankConfs;
    }

    public boolean isOpen() {
        return isOpen;
    }

    public int getRankScoreLimit() {
        return rankScoreLimit;
    }

    public Map<Integer, Integer> getLevelScoreLimitMap() {
        return levelScoreLimitMap;
    }

    public List<InCityWarActivityLevelRewardConf> getLevelRewardConfs() {
        return Collections.unmodifiableList(levelRewardConfs);
    }
    
    public InCityWarActivityLevelRewardConf getLevelRewardConf(int index) {
        return this.levelRewardConfs.get(index);
    }
    
    public InCityWarActivityLevelRewardConf getLevelRewardConfByLevel(int level) {
        Optional<InCityWarActivityLevelRewardConf> rewardConf = this.levelRewardConfs.stream().filter(conf -> {
            return conf.getLevel() == level;
        }).findFirst();
        return rewardConf.isPresent() ? rewardConf.get() : null;
    }

    public Integer getMaxScore(int power) {
        return this.powerScoreLimitMap.get(power);
    }
}
