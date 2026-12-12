package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.AllianceTreasureMilestoneRewardConf;
import com.camelgames.doomsdayserver.configs.AllianceTreasurePersonalRewardConf;
import com.camelgames.doomsdayserver.configs.AllianceTreasureQuestRewardConf;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import org.dom4j.Element;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class AllianceTreasureActivityConf  extends CommonActivityConf {
    // 活动目标玩家
    private int previewCityLevel;
    private int previewActiveDays;
    // 预告邮件奖励
    private int previewRewardId;
    private List<Reward> previewRewards;
    // 奖励buff
    private int goldScoreExchangeRate;
    private int scorePrecentageBonus;
    private int hallBoostGid;
    private int flagBoostGid;
    // 寻宝任务类型
    Map<Integer, String> questTypeText;
    // 个人充值奖励
    List<AllianceTreasurePersonalRewardConf> personalRewardConfs = Lists.newArrayList();
    Set<Integer> newTipsSet = Sets.newHashSet();
    private boolean showNewTip;
    // 寻宝任务奖励
    List<AllianceTreasureQuestRewardConf> questRewardConfs = Lists.newArrayList();
    // 寻宝里程碑奖励
    List<AllianceTreasureMilestoneRewardConf> milestoneRewardConfs = Lists.newArrayList();

    @Override
    public void init() {
        parseBaseImage();
        parsePreviewReward();
        parseBoosts();
        parseQuestType();
        parsePersonalReward();
        parseQuestReward();
        parseMilestoneReward();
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
    
    private void parseBoosts() {
        Element root = base.getXml().getRootElement().element("constants");
        if (root == null) return;
        
        Row row = new Row((Element) root.elements().get(0));
        previewCityLevel = row.getCellByName("previewMail_cityLevel").getInt(5);
        previewActiveDays = row.getCellByName("previewMail_active").getInt(7);
        goldScoreExchangeRate = row.getCellByName("gold_score_exchangeRate").getInt(1); // 黄金/寻宝积分兑换比（整数）
        scorePrecentageBonus = row.getCellByName("score_percentage_bonus").getInt(10); // 联盟付费人数每增加一人获得额外寻宝积分加成（千分比的底数）
        hallBoostGid = row.getCellByName("hallBoost_gid").getInt();
        flagBoostGid = row.getCellByName("flagBoost_gid").getInt(); // 联盟旗帜加成天数
    }
    
    private void parsePreviewReward() {
        Element root = base.getXml().getRootElement().element("preview_reward");
        if (root == null) return;
        
        Row row = new Row((Element) root.elements().get(0));
        previewRewardId = row.getCellByName("previewRewardID").getInt(1);
        previewRewards = ConfUtil.parseRewardStr(row.getCellByName("previewReward").getString());
        previewRewards = Collections.unmodifiableList(previewRewards);
    }
    
    private void parseQuestType() {
        questTypeText = new TreeMap<Integer, String>();
        Element root = base.getXml().getRootElement().element("quest_type");
        if (root == null) return;
        
        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        for (Element element : childElements) {
            Row row = new Row(element);
            int typeId = row.getCellByName("questTypeID").getInt();
            String textId = row.getCellByName("text_id").getString();
            questTypeText.put(typeId, textId);
        }
    }
    
    private void parseQuestReward() {
        Element root = base.getXml().getRootElement().element("quest_reward");
        if (root == null) return;
        
        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        for (Element element : childElements) {
            Row row = new Row(element);
            AllianceTreasureQuestRewardConf conf = new AllianceTreasureQuestRewardConf(row);
            questRewardConfs.add(conf);
        }
    }
    
    private void parseMilestoneReward() {
        Element root = base.getXml().getRootElement().element("milestone_reward");
        if (root == null) return;
        
        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        for (Element element : childElements) {
            Row row = new Row(element);
            AllianceTreasureMilestoneRewardConf conf = new AllianceTreasureMilestoneRewardConf(row);
            milestoneRewardConfs.add(conf);
        }
    }
    
    private void parsePersonalReward() {
        Element root = base.getXml().getRootElement().element("personal_reward");
        if (root == null) return;
        
        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        for (Element element : childElements) {
            Row row = new Row(element);
            AllianceTreasurePersonalRewardConf conf = new AllianceTreasurePersonalRewardConf(row);
            personalRewardConfs.add(conf);
            if (conf.isNew()) {
                newTipsSet.add((int)conf.getMojo());
            }
        }
    }
    
    public int getPreviewCityLevel() {
        return previewCityLevel;
    }
    
    public int getPreviewActiveDays() {
        return previewActiveDays;
    }
    
    public int getPreviewRewardId() {
        return previewRewardId;
    }
    
    public List<Reward> getPreviewRewards() {
        return previewRewards;
    }
    
    public int getGoldScoreExchangeRate() {
        return goldScoreExchangeRate;
    }
    
    public int getScorePrecentageBonus() {
        return scorePrecentageBonus;
    }
    
    public int getHallBoostGid() {
        return hallBoostGid;
    }
    
    public int getFlagBoostGid() {
        return flagBoostGid;
    }
    
    public List<AllianceTreasurePersonalRewardConf> getAllPersonalRewards() {
        return personalRewardConfs;
    }
    
    public List<Reward> getPersonalRewards(int level) {
        for (AllianceTreasurePersonalRewardConf conf: this.personalRewardConfs) {
            if (conf.getLevel() == level) 
                return conf.getPersonalRewards();
        }
        return null;
    }
    
    public List<AllianceTreasureQuestRewardConf> getAllQuestRewards() {
        return questRewardConfs;
    }
    
    public List<Reward> getQuestRewards(int day) {
        int type = getQuestType(day);
        return questRewardConfs.get(type-1).getQuestRewards();
    }
    
    public List<AllianceTreasureMilestoneRewardConf> getAllMilstoneRewards() {
        return milestoneRewardConfs;
    }
    
    public List<Reward> getMilestoneRewards(int level) {
        for (AllianceTreasureMilestoneRewardConf conf : this.milestoneRewardConfs) {
            if (conf.getLevel() == level) 
                return conf.getMilestoneRewards();
        }
        return null;
    }
    
    public int getMilestoneRewardsLevel(long score) {
        for (int i = milestoneRewardConfs.size()-1; i >= 0; i--) { 
            if (score >= milestoneRewardConfs.get(i).getMilestoneScore()) {
                return milestoneRewardConfs.get(i).getLevel();
            }
        }
        return 0;
    }
    
    public int getQuestType(int day) {
        return day; // 活动第一天就是type=1，第二天type=2
    }
    
    public int getQuestTarget(int day) {
        int type = getQuestType(day);
        return questRewardConfs.get(type-1).getQuestPoint();
    }

    public Set<Integer> getNewTipsSet() {
        return newTipsSet;
    }

    public boolean isShowNewTip() {
        return showNewTip;
    }
}
