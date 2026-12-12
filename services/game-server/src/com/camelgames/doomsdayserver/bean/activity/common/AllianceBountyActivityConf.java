package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.rpc.RPCAction;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import org.dom4j.Element;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

public class AllianceBountyActivityConf extends CommonActivityConf {
    public static final int missionOnBoard = 6;
    public static final String low = "low";
    public static final String mid = "mid";
    public static final String high = "high";
    public static final String fourStar = "4";
    public static final String fiveStar = "5";
    public static final String top10TitleId = "3";
    public static final String top10ContentId = "4";
    public static final String top10LeftColumnId = "5";
    public static final String top10RightColumnId = "6";
    private static Map<Integer, String> levelMap = new HashMap<>();
    private static Map<Integer, String> taskTypeMap = new HashMap<>();
    private static int randomLoopLimit = 20;
    
    private static String mail_title_id = "allibounty_bounty";
    private static String mail_preview_content_id = "allibounty_remind8";
    private static String mail_unbox_personal_reward_content_id = "allibounty_mail1";
    private static String mail_alliance_reward_content_id = "allibounty_mail2";
    private static String mail_cross_personal_reward_content_id = "allibounty_mail3";
    private static String mail_top10_broadcast = "allibounty_mail4";
    private static String mail_left_column = "lord";
    private static String mail_right_column = "bounty";
    
    private int bountyGoldExchange;
    private int allianceMinMembers;
    private int matchServerNumber;
    private int matchAllianceNumber;
    private int crossRankLimit;
    private int crossRankMinBounty;
    private int bountyBoardRefreshInterval;
    private int dailyMissionCount;
    private int dailyMissionPay;
    private int groupId;
    private int previewMailCityLevel;
    private int previewMailActiveDay;
    private int activeUserTime;
    private int activeUserCount;
    private Map<String, AllianceBountyTaskTypeConf> taskTypeConfs;
    private Map<String, RandomElementFactory<AllianceBountyTaskConf>> taskLevelConfs;
    private Map<String, AllianceBountyTaskConf> taskIdConfs;
    private Map<String, Float> decayTaskType;
    private Map<RPCAction, Set<Integer>> decayTaskRpc;
    private List<Integer> refreshBoardCost;
    private List<Integer> purchaseTaskTimesCost;
    private List<AllianceBountyPersonalRewardConf> personalRewardConfs;
    private Map<Long, List<AllianceBountyAllianceRewardConf>> allianceRewardConfs;
    private List<AllianceBountyAllianceRewardConf> allianceRewardListConfs;
    private List<AllianceBountyUserCrossRankConf> userCrossRankConfs;
    private Map<Integer, Integer> serverGroupMap = new HashMap<>();
    private List<Integer> serverGroupIds = new ArrayList<Integer>();
    private List<Integer> refreshTimestamp = new ArrayList<Integer>();
    private List<Long> groupBounty = new ArrayList<Long>();
    private List<Reward> specialShowIcon = new ArrayList<>();
    private List<Reward> previewMailRewards = new ArrayList<>();
    
    public boolean duringPreview() {
        int now = Time.nowInt();
        return now >= base.showTimePoint() && now < base.getBeginTime();
    }
    
    public boolean duringEndview() { // 结束后入口保留一段时间，方便玩家查看排行榜
        int now = Time.nowInt();
        return now >= base.getEndTime() && now <= base.endShowTimePoint();
    }
    
    public boolean isValid() {
        return base.isValid();
    }
    
    public int getTimeToStart() {
        return base.getBeginTime() - Time.nowInt();
    }
    
    // 预告开始时间
    public int getPreviewTime() {
        return base.getBeginTime() - base.getPreviewTime();
    }
    
    @Override
    public ActivityExhibitionItem toExhibitonItem(long userId) {
        return 1 + CityService.instance.getCityLevel(userId) >= previewMailCityLevel ? super.toExhibitonItem(userId) : null;
    }
    
    @Override
    public void init() {
        parseBase();
        parseConstants();
        parseBountyTaskType();
        parseBountyTask();
        parseRefreshCost();
        parsePurchaseTaskTimesCost();
        parsePersonalRewards();
        parseAllianceRewards();
        parseCrossRankRewards();
        parseCrossRankGroup();
    }

    private void parseBase() {
        Element root = base.getXml().getRootElement().element("base_image");
        Element child = (Element) root.elements().get(0);
        Row row = new Row(child);
        specialShowIcon = ConfUtil.parseRewardStr(row.getString("specialshow_icon"));
        specialShowIcon = Collections.unmodifiableList(this.specialShowIcon);
    }
    
    private void parseConstants() {
        Element root = base.getXml().getRootElement().element("constants");
        if (root == null) return;
        
        Row row = new Row((Element) root.elements().get(0));
        bountyGoldExchange = row.getCellByName("bounty_gold_exchangeRate").getInt(15);
        allianceMinMembers = row.getCellByName("allianceMembersRequirement").getInt(8);
        matchServerNumber = row.getCellByName("numMatchingServers").getInt(5);
        crossRankMinBounty = row.getCellByName("globeBountyRankingRequirement").getInt(2000);
        bountyBoardRefreshInterval = row.getCellByName("task_autoRefreshInterval").getInt(7200);
        dailyMissionCount = row.getCellByName("missionAmount").getInt(6);
        dailyMissionPay = row.getCellByName("missionAmountPayment").getInt(5);
        matchAllianceNumber = row.getCellByName("matchAllianceNumber").getInt(5);
		previewMailCityLevel = row.getCellByName("previewMail_cityLevel").getInt(5);
		previewMailActiveDay = row.getCellByName("previewMail_active").getInt(7);
		if (bountyBoardRefreshInterval > 0) {
            for (int t = this.base.getBeginTime(); t <= this.base.getEndTime(); t += bountyBoardRefreshInterval) {
                refreshTimestamp.add(t);
            }
            int last = refreshTimestamp.isEmpty() ?  base.getEndTime() : refreshTimestamp.get(refreshTimestamp.size()-1);
            if (last < this.base.getEndTime()) {
                refreshTimestamp.add(last + bountyBoardRefreshInterval);
            }
        }
		previewMailRewards = ConfUtil.parseRewardStr(row.getString("previewMail_reward"));
		activeUserTime = row.getCellByName("allianceMatchRequirement1").getInt();
		activeUserCount = row.getCellByName("allianceMatchRequirement2").getInt();
	}
    
    private void parseBountyTaskType() {
        Element root = base.getXml().getRootElement().element("bounty_task_type");
        if (root == null) return;

        taskTypeMap.put(GameEnums.allianceBountyTaskType.getFood.id(), "getFood");
        taskTypeMap.put(GameEnums.allianceBountyTaskType.getOil.id(), "getOil");
        taskTypeMap.put(GameEnums.allianceBountyTaskType.slayMonsters.id(), "slayMonsters");
        taskTypeMap.put(GameEnums.allianceBountyTaskType.allianceContribute.id(), "allianceContribute");
        taskTypeMap.put(GameEnums.allianceBountyTaskType.allianceHelp.id(), "allianceHelp");
        taskTypeMap.put(GameEnums.allianceBountyTaskType.getSteel.id(), "getSteel");
        taskTypeMap.put(GameEnums.allianceBountyTaskType.getMineral.id(), "getMineral");
        taskTypeMap.put(GameEnums.allianceBountyTaskType.buildingSpeedUp.id(), "buildingSpeedUp");
        taskTypeMap.put(GameEnums.allianceBountyTaskType.recruitmentSpeedUp.id(), "recruitmentSpeedUp");
        taskTypeMap.put(GameEnums.allianceBountyTaskType.researchSpeedUp.id(), "researchSpeedUp");
        taskTypeMap.put(GameEnums.allianceBountyTaskType.healingSpeedUp.id(), "healingSpeedUp");
        taskTypeMap.put(GameEnums.allianceBountyTaskType.meldMaterials.id(), "meldMaterials");
        taskTypeMap.put(GameEnums.allianceBountyTaskType.increaseVIPPoints.id(), "increaseVIPPoints");
        taskTypeMap.put(GameEnums.allianceBountyTaskType.useFleetSpeedUp.id(), "useFleetSpeedUp");
        taskTypeMap.put(GameEnums.allianceBountyTaskType.useBlueOfficerFragment.id(), "useBlueOfficerFragment");
        taskTypeMap.put(GameEnums.allianceBountyTaskType.eliteRecruit.id(), "eliteRecruit");
        taskTypeMap.put(GameEnums.allianceBountyTaskType.spendGold.id(), "spendGold");
        taskTypeMap.put(GameEnums.allianceBountyTaskType.useOfficerXP.id(), "useOfficerXP");
        taskTypeMap.put(GameEnums.allianceBountyTaskType.useOfficerSkillXPBook.id(), "useOfficerSkillXPBook");
        taskTypeMap.put(GameEnums.allianceBountyTaskType.purchasePack.id(), "purchasePack");
        taskTypeMap.put(GameEnums.allianceBountyTaskType.usePurpleOfficerFragment.id(), "usePurpleOfficerFragment");
        taskTypeMap.put(GameEnums.allianceBountyTaskType.usePowerOre.id(), "usePowerOre");
        taskTypeMap.put(GameEnums.allianceBountyTaskType.useTitanXP.id(), "useTitanXP");
        taskTypeMap.put(GameEnums.allianceBountyTaskType.useExtensionComponents.id(), "useExtensionComponents");
        taskTypeMap.put(GameEnums.allianceBountyTaskType.useTitanSkillXP.id(), "useTitanSkillXP");
        taskTypeMap.put(GameEnums.allianceBountyTaskType.useTitanEvolveMaterial.id(), "useTitanEvolveMaterial");
        taskTypeMap.put(GameEnums.allianceBountyTaskType.uesBabyIntimacyItem.id(), "uesBabyIntimacyItem");
        taskTypeMap.put(GameEnums.allianceBountyTaskType.useTitanEquipMaterial.id(), "useTitanEquipMaterial");
        taskTypeMap.put(GameEnums.allianceBountyTaskType.useTitanEquipChip.id(), "useTitanEquipChip");
        taskTypeMap.put(GameEnums.allianceBountyTaskType.useWarplaneEnergySource.id(), "useWarplaneEnergySource");
        taskTypeMap.put(GameEnums.allianceBountyTaskType.useWarplaneAlloy.id(), "useWarplaneAlloy");
        taskTypeMap.put(GameEnums.allianceBountyTaskType.useWarplaneBlueprint.id(), "useWarplaneBlueprint");
        taskTypeMap.put(GameEnums.allianceBountyTaskType.useWarplaneComponent.id(), "useWarplaneComponent");
        taskTypeMap.put(GameEnums.allianceBountyTaskType.useWarplaneDataModule.id(), "useWarplaneDataModule");
        taskTypeConfs = new HashMap<>();
        decayTaskType = new HashMap<>();
        decayTaskRpc = new HashMap<>();
        
        Set<Integer> resetHero = new HashSet<>();
        resetHero.add(GameEnums.allianceBountyTaskType.useOfficerXP.id());
        Set<Integer> forgetHeroSkill = new HashSet<>();
        forgetHeroSkill.add(GameEnums.allianceBountyTaskType.useOfficerSkillXPBook.id());
        decayTaskRpc.put(RPCAction.resetHero, resetHero);
        decayTaskRpc.put(RPCAction.forgetHeroSkill, forgetHeroSkill);
        
        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        for (int i = 0; i < childElements.size(); i++) {
            Row row = new Row(childElements.get(i));
            AllianceBountyTaskTypeConf conf = new AllianceBountyTaskTypeConf(row);
            taskTypeConfs.put(conf.getTaskTypeId().trim().toLowerCase(), conf);
            if (conf.getDecay() > 0) {
                decayTaskType.put(conf.getTaskTypeId(), conf.getDecay());
            }
        }
    }
    
    private void parseBountyTask() {
        Element root = base.getXml().getRootElement().element("bounty_task");
        if (root == null) return;
        
        levelMap.put(1, low);
        levelMap.put(2, low);
        levelMap.put(3, mid);
        levelMap.put(4, high);
        levelMap.put(5, high);
        taskLevelConfs = new HashMap<>();
        taskIdConfs = new HashMap<>();
        taskLevelConfs.put(low, new RandomElementFactory<>());
        taskLevelConfs.put(mid, new RandomElementFactory<>());
        taskLevelConfs.put(high, new RandomElementFactory<>());
        taskLevelConfs.put(fourStar, new RandomElementFactory<>());
        taskLevelConfs.put(fiveStar, new RandomElementFactory<>());
        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        for (int i = 0; i < childElements.size(); i++) {
            Row row = new Row(childElements.get(i));
            AllianceBountyTaskConf conf = new AllianceBountyTaskConf(row);
            String level = levelMap.get(conf.getStar());
            RandomElementFactory<AllianceBountyTaskConf> randomFactory = taskLevelConfs.get(level);
            if (conf.getWeight() > 0) {
                randomFactory.add(conf, conf.getWeight());
            }
            taskLevelConfs.put(level, randomFactory);
            taskIdConfs.put(conf.getTaskId(), conf);
            if (conf.getWeight() > 0 && conf.getStar() == Integer.valueOf(fourStar)) {
                RandomElementFactory<AllianceBountyTaskConf> randomFour = taskLevelConfs.get(fourStar);
                randomFour.add(conf, conf.getWeight());
                taskLevelConfs.put(fourStar, randomFour);
            }
            else if (conf.getWeight() > 0 && conf.getStar() == Integer.valueOf(fiveStar)) {
                RandomElementFactory<AllianceBountyTaskConf> randomFive = taskLevelConfs.get(fiveStar);
                randomFive.add(conf, conf.getWeight());
                taskLevelConfs.put(fiveStar, randomFive);
            }
        }
        randomLoopLimit = Math.max(randomLoopLimit, taskIdConfs.size());
    }
    
    private void parseRefreshCost() {
        Element root = base.getXml().getRootElement().element("refresh_task");
        if (root == null) return;
        
        refreshBoardCost = new ArrayList<>();
        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        for (int i = 0; i < childElements.size(); i++) {
            Row row = new Row(childElements.get(i));
            int cost = row.getCellByName("refreshPrice").getInt();
            refreshBoardCost.add(cost);
        }
    }
    
    private void parsePurchaseTaskTimesCost() {
        Element root = base.getXml().getRootElement().element("purchase_task");
        if (root == null) return;
        
        purchaseTaskTimesCost = new ArrayList<>();
        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        for (int i = 0; i < childElements.size(); i++) {
            Row row = new Row(childElements.get(i));
            int cost = row.getCellByName("refreshPrice").getInt();
            purchaseTaskTimesCost.add(cost);
        }
    }
    
    private void parsePersonalRewards() {
        Element root = base.getXml().getRootElement().element("bounty_personalReward");
        if (root == null) return;
        
        personalRewardConfs = new ArrayList<>();
        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        for (int i = 0; i < childElements.size(); i++) {
            Row row = new Row(childElements.get(i));
            AllianceBountyPersonalRewardConf conf = new AllianceBountyPersonalRewardConf(row);
            personalRewardConfs.add(conf);
        }
    }
    
    private void parseAllianceRewards() {
        Element root = base.getXml().getRootElement().element("bounty_allianceRankingReward");
        if (root == null) return;
        
        allianceRewardConfs = new HashMap<>();
        allianceRewardListConfs = new ArrayList<>();
        
        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        for (int i = 0; i < childElements.size(); i++) {
            Row row = new Row(childElements.get(i));
            AllianceBountyAllianceRewardConf conf = new AllianceBountyAllianceRewardConf(row);
            allianceRewardListConfs.add(conf);
            if (allianceRewardConfs.containsKey(conf.getGroupBounty())) {
                List<AllianceBountyAllianceRewardConf> confs = allianceRewardConfs.get(conf.getGroupBounty());
                confs.add(conf);
            } else {
                List<AllianceBountyAllianceRewardConf> confs = new ArrayList<>();
                confs.add(conf);
                allianceRewardConfs.put(conf.getGroupBounty(), confs);
            }
        }
        allianceRewardListConfs.sort(new Comparator<AllianceBountyAllianceRewardConf>() {
            @Override
            public int compare(AllianceBountyAllianceRewardConf c1, AllianceBountyAllianceRewardConf c2) {
                if (c1.getGroupBounty() < c2.getGroupBounty()) {
                    return -1;
                }
                else if (c1.getGroupBounty() > c2.getGroupBounty()) {
                    return 1;
                }
                else {
                    if (c1.getRank() < c2.getRank()) {
                        return -1;
                    }
                    else return 1;
                }
            }
        });
        for (AllianceBountyAllianceRewardConf c : allianceRewardListConfs) {
            if (groupBounty.isEmpty() || c.getGroupBounty() != groupBounty.get(groupBounty.size()-1)) {
                groupBounty.add(c.getGroupBounty());
            }
        }
    }
    
    private void parseCrossRankRewards() {
        Element root = base.getXml().getRootElement().element("bounty_globeRanking");
        if (root == null) return;
        
        userCrossRankConfs = new ArrayList<>();
        crossRankLimit = 0;
        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        for (int i = 0; i < childElements.size(); i++) {
            Row row = new Row(childElements.get(i));
            AllianceBountyUserCrossRankConf conf = new AllianceBountyUserCrossRankConf(row);
            userCrossRankConfs.add(conf);
            crossRankLimit = conf.getMaxRank() > crossRankLimit ? conf.getMaxRank() : crossRankLimit;
        }
    }
    
    private void parseCrossRankGroup() {
        Element root = base.getXml().getRootElement().element("match_groups");
        if (root == null) return;
        
        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        for (Element element : childElements) {
            Row row = new Row(element);
            int groupId = row.getCellByName("group").getInt();
            for (String s : row.getCellByName("server").getString().split(",")) {
                int serverId = Integer.parseInt(s);
                serverGroupMap.put(serverId, groupId);
                if (serverId == ConstantConfig.server_id) {
                    this.groupId = groupId;
                }
            }
            serverGroupIds.add(groupId);
        }
        serverGroupIds.sort(Comparator.naturalOrder());
    }
    
    public int missionNumberOnBoard() {
        return missionOnBoard;
    }
    
    public int getBountyGoldExchange() {
        return bountyGoldExchange;
    }
    
    public int getAllianceMinMembers() {
        return allianceMinMembers;
    }
    
    public int getMatchServerNumber() {
        return matchServerNumber;
    }
    
    public int getMatchAllianceNumber() {
        return matchAllianceNumber;
    }
    
    public int getCrossRankMinBounty() {
        return crossRankMinBounty;
    }
    
    public int getBountyBoardRefreshInterval() {
        return bountyBoardRefreshInterval > 0 ? bountyBoardRefreshInterval : 60;
    }
    
    public int getDailyMissionCount() {
        return dailyMissionCount;
    }
    
    public int getDailyMissionPay() {
        return dailyMissionPay;
    }
    
    public int getGroupId() {
        return groupId;
    }
    
    public int getActiveUserTime() {
        return activeUserTime;
    }
    
    public int getActiveUserCount() {
        return activeUserCount;
    }
    
    public Map<String, AllianceBountyTaskTypeConf> getTaskTypeConfs() {
        return taskTypeConfs;
    }
    
    public String getTaskDescByTypeId(String taskTypeId, GameLanguage language) {
        String key = taskTypeId.trim().toLowerCase();
        if (!taskTypeConfs.containsKey(key)) {
            return "";
        }
        String descId = taskTypeConfs.get(key).getTaskTextId();
        return base.getl10nText(descId, language);
    }
    
    public String getTaskDetailByTypeId(String taskTypeId, GameLanguage language) {
        String key = taskTypeId.trim().toLowerCase();
        if (!taskTypeConfs.containsKey(key)) {
            return "";
        }
        String detailId = taskTypeConfs.get(key).getTaskDetailId();
        return base.getl10nText(detailId, language);
    }
    
    public String getTaskPicByTypeId(String taskTypeId) {
        String key = taskTypeId.trim().toLowerCase();
        if (!taskTypeConfs.containsKey(key)) {
            return "";
        }
        return taskTypeConfs.get(key).getTaskPicId();
    }
    
    public List<AllianceBountyUserCrossRankConf> getUserCrossRankConfs() {
        return userCrossRankConfs;
    }
    
    public AllianceBountyUserCrossRankConf getUserCrossRankConf(int rank) {
        for (AllianceBountyUserCrossRankConf conf : userCrossRankConfs) {
            if (conf.inRank(rank)) {
                return conf;
            }
        }
        return null;
    }
    
    public List<AllianceBountyPersonalRewardConf> getPersonalRewardConfs() {
        return personalRewardConfs;
    }
    
    public AllianceBountyPersonalRewardConf getPersonalRewardConf(int level) {
        if (level <= 0 || level > personalRewardConfs.size()) {
            return null;
        }
        return personalRewardConfs.get(level-1);
    }
    
    public Map<Long, List<AllianceBountyAllianceRewardConf>> getAllianceRewardConfs() {
        return allianceRewardConfs;
    }
    
    public List<AllianceBountyAllianceRewardConf> getAllianceRewardListConfs() {
        return allianceRewardListConfs;
    }
    
    public int getAllianceRewardLevel(long totalScore) {
        if (groupBounty.isEmpty() || totalScore < groupBounty.get(0)) {
            return 0;
        }
        if (totalScore >= groupBounty.get(groupBounty.size()-1)) {
            return groupBounty.size();
        }
        for (int i = 0; i < groupBounty.size()-1; i++) {
            if (totalScore >= groupBounty.get(i) && totalScore < groupBounty.get(i+1)) {
                return i+1;
            }
        }
        return 0;
    }
    
    public AllianceBountyAllianceRewardConf getAllianceRewardConf(long bounty, int rank) {
        List<Long> keys = new ArrayList<>(allianceRewardConfs.keySet());
        keys.sort(Comparator.naturalOrder());
        long b = 0l;
        for (int i = 0; i < keys.size(); i++) {
            if (bounty >= keys.get(i)) {
                b = keys.get(i);
            } else {
                break;
            }
        }
        if (allianceRewardConfs.containsKey(b)) {
            List<AllianceBountyAllianceRewardConf> groupReward = allianceRewardConfs.get(b);
            for (AllianceBountyAllianceRewardConf conf : groupReward) {
                if (conf.getRank() == rank + 1) {
                    return conf;
                }
            }
        }
        return null;
    }
    
    public Map<String, RandomElementFactory<AllianceBountyTaskConf>> getTaskLevelConfs() {
        return taskLevelConfs;
    }
    
    public Map<String, AllianceBountyTaskConf> getTaskIdConfs() {
        return taskIdConfs;
    }
    
    public AllianceBountyTaskConf getTaskConf(String taskId) {
        if (StringUtil.isNullOrTrimEmpty(taskId) || !taskIdConfs.containsKey(taskId)) {
            return null;
        }
        return taskIdConfs.get(taskId);
    }
    
    public String getTaskLevel(int taskStar) {
        if (!levelMap.containsKey(taskStar)) {
            return null;
        }
        return levelMap.get(taskStar);
    }
    
    public int getMissionBoardNextRefreshTimestamp(int now) {
        if (now < base.getBeginTime() || now > base.getEndTime()) {
            return now + getBountyBoardRefreshInterval();
        }
        for (int i = 0; i < refreshTimestamp.size()-1; i++) {
            if (refreshTimestamp.get(i) < now &&
                    refreshTimestamp.get(i+1) >= now) {
                return refreshTimestamp.get(i+1);
            }
        }
        return now + getBountyBoardRefreshInterval();
    }
    
    public int getTaskRequirement(String taskId) {
        if (StringUtil.isNullOrTrimEmpty(taskId) || !taskIdConfs.containsKey(taskId)) {
            return 0;
        }
        return taskIdConfs.get(taskId).getRequirement();
    }
    
    public int getTaskBounty(String taskId) {
        if (StringUtil.isNullOrTrimEmpty(taskId) || !taskIdConfs.containsKey(taskId)) {
            return 0;
        }
        return taskIdConfs.get(taskId).getBounty();
    }
    
    public Map<Integer, Integer> getServerGroupMap() {
        return serverGroupMap;
    }
    
    public List<Integer> getServerGroupIds() {
        return serverGroupIds;
    }
    
    public int getLastGroupId() {
        return serverGroupIds.get(serverGroupIds.size() - 1);
    }
    
    public int getPreviewMailCityLevel() {
        return previewMailCityLevel;
    }
    
    public int getPreviewMailActiveDay() {
        return previewMailActiveDay;
    }
    
    public int getCrossRankLimit() {
        return crossRankLimit;
    }
    
    public List<Reward> getSpecialShowIcon() {
        return specialShowIcon;
    }
    
    public List<Reward> getPreviewMailRewards() {
        return previewMailRewards;
    }
    
    public List<String> initMissionBoardIds(Map<String, RandomElementFactory<AllianceBountyTaskConf>> customLevelConfs) {
        List<String> res = new ArrayList<>();
        Map<String, RandomElementFactory<AllianceBountyTaskConf>> tmpLevelConfs = customLevelConfs == null ? taskLevelConfs : customLevelConfs;
        String lowTaskId = tmpLevelConfs.get(low).get().getTaskId();
        String midTaskId1 = tmpLevelConfs.get(mid).get().getTaskId();
        String midTaskId2 = tmpLevelConfs.get(mid).get().getTaskId();
        String highTaskId1 = tmpLevelConfs.get(high).get().getTaskId();
        String highTaskId2 = tmpLevelConfs.get(fourStar).get().getTaskId();
        String highTaskId3 = tmpLevelConfs.get(fiveStar).get().getTaskId();
        int loopCount = 0;
        while (midTaskId1.compareTo(midTaskId2) == 0 && loopCount < randomLoopLimit) {
            midTaskId2 = tmpLevelConfs.get(mid).get().getTaskId();
            loopCount++;
        }
        loopCount = 0;
        while (highTaskId1.compareTo(highTaskId2) == 0 && loopCount < randomLoopLimit) {
            highTaskId2 = tmpLevelConfs.get(fourStar).get().getTaskId();
            loopCount++;
        }
        loopCount = 0;
        while (highTaskId3.compareTo(highTaskId1) == 0 && loopCount < randomLoopLimit) {
            highTaskId3 = tmpLevelConfs.get(fiveStar).get().getTaskId();
            loopCount++;
        }
        res.add(lowTaskId);
        res.add(midTaskId1);
        res.add(midTaskId2);
        res.add(highTaskId1);
        res.add(highTaskId2);
        res.add(highTaskId3);
        return res;
    }
    
    public List<String> refreshMissionBoardIds(Map<Integer, Map<String, Integer>> decayMap) { // taskTypeId -> count
        if (decayMap == null || decayMap.isEmpty()) {
            return initMissionBoardIds(null);
        }
        Map<String, RandomElementFactory<AllianceBountyTaskConf>> customLevelConfs = getCustomLevelConfs(decayMap); 
        return initMissionBoardIds(customLevelConfs);
    }
    
    public AllianceBountyTaskConf refreshOneMission(List<String> missionIds, String level, Map<Integer, Map<String, Integer>> decayMap) {
        Map<String, RandomElementFactory<AllianceBountyTaskConf>> tmpLevelConfs = getCustomLevelConfs(decayMap);
        AllianceBountyTaskConf newTaskConf = tmpLevelConfs.get(level).get();
        int loopCount = 0;
        while (missionIds.contains(newTaskConf.getTaskId()) && loopCount < randomLoopLimit) {
            newTaskConf = tmpLevelConfs.get(level).get();
            loopCount++;
        }
        return newTaskConf;
    }
    
    public Map<String, RandomElementFactory<AllianceBountyTaskConf>> getCustomLevelConfs(Map<Integer, Map<String, Integer>> decayMap) {
        if (decayMap == null || decayMap.isEmpty()) {
            return taskLevelConfs;
        }
        Map<String, Integer> decay = decayMap.containsKey(GameEnums.AllianceBountyTaskDecayType.decay.id()) ? decayMap.get(GameEnums.AllianceBountyTaskDecayType.decay.id()) : null;
        Map<String, Integer> remove = decayMap.containsKey(GameEnums.AllianceBountyTaskDecayType.remove.id()) ? decayMap.get(GameEnums.AllianceBountyTaskDecayType.remove.id()) : null;
        Map<String, RandomElementFactory<AllianceBountyTaskConf>> customLevelConfs = new HashMap<>(); // level, conf
        customLevelConfs.put(low, new RandomElementFactory<>());
        customLevelConfs.put(mid, new RandomElementFactory<>());
        customLevelConfs.put(high, new RandomElementFactory<>());
        customLevelConfs.put(fourStar, new RandomElementFactory<>());
        customLevelConfs.put(fiveStar, new RandomElementFactory<>());
        for (AllianceBountyTaskConf taskConf : taskIdConfs.values()) {
            String level = levelMap.get(taskConf.getStar());
            RandomElementFactory<AllianceBountyTaskConf> randomFactory = customLevelConfs.get(level);
            if (taskConf.getWeight() > 0) {
                int weight = taskConf.getWeight();
                if (remove != null && remove.containsKey(taskConf.getTaskId())) {
                    continue;
                }
                if (decay != null && decay.containsKey(taskConf.getTaskTypeId()) && decayTaskType.containsKey(taskConf.getTaskTypeId())) {
                    float decayNum = decayTaskType.get(taskConf.getTaskTypeId());
                    int count = decay.get(taskConf.getTaskTypeId());
                    double tmp = weight * Math.pow(decayNum, count);
                    weight = (int)Math.round(tmp);
                    randomFactory.add(taskConf, weight);
                }
                else {
                    randomFactory.add(taskConf, weight);
                }
                if (taskConf.getStar() == Integer.valueOf(fourStar)) {
                    RandomElementFactory<AllianceBountyTaskConf> randomFour = customLevelConfs.get(fourStar);
                    randomFour.add(taskConf, weight);
                    customLevelConfs.put(fourStar, randomFour);
                }
                else if (taskConf.getStar() == Integer.valueOf(fiveStar)) {
                    RandomElementFactory<AllianceBountyTaskConf> randomFive = customLevelConfs.get(fiveStar);
                    randomFive.add(taskConf, weight);
                    customLevelConfs.put(fiveStar, randomFive);
                }
            }
            customLevelConfs.put(level, randomFactory);
        }
        return customLevelConfs;
    }
    
    public List<Integer> initPersonalRewardStatus() {
        List<Integer> res = new ArrayList<>();
        for (int i = 0; i < personalRewardConfs.size(); i++) {
            res.add(GameEnums.RewardStatus.locked.id());
        }
        return res;
    }
    
    public String getTaskTypeById(int taskTypeId) {
        if (!taskTypeMap.containsKey(taskTypeId)) {
            return null;
        }
        return taskTypeMap.get(taskTypeId);
    }
    
    public int getTaskIdByType(String taskType) {
        for (Entry<Integer, String> entry : taskTypeMap.entrySet()) {
            if (entry.getValue().equals(taskType)) {
                return entry.getKey();
            }
        }
        return GameEnums.allianceBountyTaskType.notFound.id();
    }
    
    public int getRefreshBoardCost(int count) {
        if (count >= refreshBoardCost.size()) {
            return refreshBoardCost.get(refreshBoardCost.size()-1);
        }
        else if (count == 0) {
            return 0;
        }
        return refreshBoardCost.get(count-1);
    }
    
    public int getBuyMissionCost(int count) {
        if (count >= purchaseTaskTimesCost.size()) {
            return purchaseTaskTimesCost.get(purchaseTaskTimesCost.size()-1);
        }
        else if (count == 0) {
            return 0;
        }
        return purchaseTaskTimesCost.get(count-1);
    }
    
    public int getPersonalRewardsLevel(int bounty) {
        int size = personalRewardConfs.size();
        if (size == 0 || bounty < personalRewardConfs.get(0).getBounty()) {
            return 0;
        }
        if (bounty >= personalRewardConfs.get(size-1).getBounty()) {
            return personalRewardConfs.get(size-1).getLevel();
        }
        for (int i = 0; i < size-1; i++) {
            if (bounty >= personalRewardConfs.get(i).getBounty() && bounty < personalRewardConfs.get(i+1).getBounty()) {
                return personalRewardConfs.get(i).getLevel();
            }
        }
        return 0;
    }
    
    public Set<String> getDecayTaskTypes(RPCAction rpc) {
        Set<String> result = new HashSet<>();
        if (!decayTaskRpc.containsKey(rpc)) {
            return result;
        }
        Set<Integer> ids = decayTaskRpc.get(rpc);
        for (int id : ids) {
            result.add(taskTypeMap.get(id));
        }
        return result;
    }
    
    public String getMailTitleTextId() {
        return mail_title_id;
    }
    
    public String getMailPreviewContentTextId() {
        return mail_preview_content_id;
    }
    
    public String getMailUnboxContentTextId() {
        return mail_unbox_personal_reward_content_id;
    }
    
    public String getMailAllianceContentTextId() {
        return mail_alliance_reward_content_id;
    }
    
    public String getMailCrossContentTextId() {
        return mail_cross_personal_reward_content_id;
    }
    
    public String getMailTop10Broadcast() {
        return mail_top10_broadcast;
    }
    
    public String getMailLeftColumn() {
        return mail_left_column;
    }
    
    public String getMailRightColumn() {
        return mail_right_column;
    }
}
