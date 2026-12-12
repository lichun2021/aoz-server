package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.NewLotteryActivityBoxConf;
import com.camelgames.doomsdayserver.configs.NewLotteryActivityPoolConf;
import com.camelgames.doomsdayserver.configs.NewLotteryActivityRankConf;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShowRatio;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import org.dom4j.Element;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class NewLotteryActivityConf extends CommonActivityConf {
    public static final int BigRewardGid = 1; // 大奖所在的行Gid
    private static final int activeDay = 7; // 7天内活跃玩家
    
    private static final String localBoardTitleId = "4";
    private static final String localBoardContentId = "5";
    private static final String crossBoardTitleId = "6";
    private static final String crossBoardContentId = "7";
    public static final String top10TitleId = "8";
    public static final String top10ContentId = "9";
    private static final String unreceiveBoxTitleId = "10";
    private static final String unreceiveBoxContentId = "11";
    private static final String probShowId = "12";
    
    private int openLevel;
    private int costGid;
    private int luckMax;
    private int luckMin;
    private int firstTime;
    private List<Integer> firstTimeGids = new ArrayList<>();
    private List<Integer> dailyFree = new ArrayList<>();
    private RandomElementFactory<NewLotteryActivityPoolConf> firstTimeRewards = new RandomElementFactory<>();
    private Map<Integer, Integer> serverGroupMap = new HashMap<>();
    private int groupId = -1;
    private static int crossSkinGid = GlobalType.itemCityEffect16.id();
    private static int crossSkinLevel = 1;
    private static int localSkinGid = GlobalType.itemMarchSkin15.id();
    private static int localSkinLevel = 1;
    private int crossBoardMin;
    private int localBoardMin;
    private int weight1Times;
    
    private List<NewLotteryActivityPoolConf> poolConf = new ArrayList<>();
    private List<NewLotteryActivityBoxConf> boxConf = new ArrayList<>();
    private Set<Integer> newTipsSet = Sets.newHashSet();
    private boolean showNewTip;
    private List<NewLotteryActivityRankConf> localRankConf = new ArrayList<>();
    private List<NewLotteryActivityRankConf> crossRankConf = new ArrayList<>();
    
    private RandomElementFactory<NewLotteryActivityPoolConf> poolRewards = new RandomElementFactory<>();
    private RandomElementFactory<NewLotteryActivityPoolConf> weight1Rewards = new RandomElementFactory<>();
    private RandomElementFactory<NewLotteryActivityPoolConf> poolRewardsWithoutBigOne = new RandomElementFactory<>();
    private RandomElementFactory<NewLotteryActivityPoolConf> weight1RewardsWithoutBigOne = new RandomElementFactory<>();

    private Map<Integer, NewLotteryBonus> bonusMap = Maps.newHashMap();
    private final List<ViewShowRatio> showRatioList = new ArrayList<>();
    
    @Override
    public void init() {
        parseBaseParams();
        parsePool();
        parseBox();
        parseLocalRankRewards();
        parseCrossRankRewards();
        parseGroup();
        parsePrize();
        parseBaseImage();
        parseRatio();
    }

    private void parseRatio() {
        DecimalFormat df = new DecimalFormat("0.0000");
        elements("ratio").forEach(e -> {
            Row row = new Row(e);
            ViewShowRatio viewShowRatio = new ViewShowRatio();
            String[] item = row.getString("item").split(",");
            viewShowRatio.reward = new Reward(Integer.parseInt(item[0]),Integer.parseInt(item[1]),Integer.parseInt(item[2]));
            viewShowRatio.ratio = df.format(Float.parseFloat(row.getString("ratio")));
            showRatioList.add(viewShowRatio);
        });
    }

    public static class NewLotteryBonus extends MessageBase {
        private int id;
        private Reward reward;
        private String res;
        private String icon;

        @MessageField(name = "id")
        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        @MessageField(name = "r")
        public Reward getReward() {
            return reward;
        }

        public void setReward(Reward reward) {
            this.reward = reward;
        }

        @MessageField(name = "res")
        public String getRes() {
            return res;
        }

        public void setRes(String res) {
            this.res = res;
        }

        @MessageField(name = "icon")
        public String getIcon() {
            return icon;
        }

        public void setIcon(String icon) {
            this.icon = icon;
        }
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

    private void parsePrize() {
        Element root = base.getXml().getRootElement().element("prize");
        if (root == null) return;
        List<Element> childElements = root.elements();
        for (int i = 0; i < childElements.size(); i++) {
            Row row = new Row(childElements.get(i));
            NewLotteryBonus bonus = new NewLotteryBonus();
            bonus.setId(row.getInt("id"));
            bonus.setReward(ConfUtil.parseRewardStr(row.getString("rewards")).get(0));
            bonus.setRes(row.getString("res"));
            bonus.setIcon(row.getString("icon"));
            bonusMap.put(bonus.getId(), bonus);
        }
    }

    private void parseBaseParams() {
        Element root = base.getXml().getRootElement().element("base");
        if (root == null) return;
        
        Row row = new Row((Element) root.elements().get(0));
        openLevel = row.getCellByName("openLevel").getInt();
        costGid = row.getCellByName("cost").getInt();
        luckMax = row.getCellByName("luckMax").getInt();
        luckMin = row.getCellByName("luckMin").getInt();
        firstTime = row.getCellByName("FirstTime").getInt();
        crossBoardMin = row.getCellByName("rank1Times").getInt(0);
        localBoardMin = row.getCellByName("rank2Times").getInt(0);
        weight1Times = row.getCellByName("weight1Times").getInt(99999);
        for (String s : row.getCellByName("FirstTimeRewards").getString().split(",")) {
            firstTimeGids.add(Integer.parseInt(s));
        }
        for (String s : row.getCellByName("dailyFree").getString().split(",")) {
            dailyFree.add(Integer.parseInt(s));
        }
    }
    
    private void parsePool() {
        Element root = base.getXml().getRootElement().element("random_item");
        if (root == null) return;
        
        poolConf = new ArrayList<>();
        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        for (int i = 0; i < childElements.size(); i++) {
            Row row = new Row(childElements.get(i));
            NewLotteryActivityPoolConf conf = new NewLotteryActivityPoolConf(row);
            poolConf.add(conf);
            int gid = conf.getGid();
            int weight = conf.getWeight();
            int weight1 = conf.getWeight1();
            
            poolRewards.add(conf, weight);
            weight1Rewards.add(conf, weight1);
            if (gid != BigRewardGid) {
                poolRewardsWithoutBigOne.add(conf, weight);
                weight1RewardsWithoutBigOne.add(conf, weight1);
            }
            if (firstTimeGids.contains(gid)) firstTimeRewards.add(conf, weight);
        }
    }
    
    private void parseBox() {
        Element root = base.getXml().getRootElement().element("times_rewards");
        if (root == null) return;
        
        boxConf = new ArrayList<>();
        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        for (Element element : childElements) {
            Row row = new Row(element);
            NewLotteryActivityBoxConf conf = new NewLotteryActivityBoxConf(row);
            boxConf.add(conf);
            if (conf.isNew()) {
                newTipsSet.add(conf.getTimes());
            }
        }
    }
    
    private void parseLocalRankRewards() {
        Element root = base.getXml().getRootElement().element("rank2_rewards");
        if (root == null) return;
        
        localRankConf = new ArrayList<>();
        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        for (Element element : childElements) {
            Row row = new Row(element);
            NewLotteryActivityRankConf conf = new NewLotteryActivityRankConf(row);
            localRankConf.add(conf);
        }
    }
    
    private void parseCrossRankRewards() {
        Element root = base.getXml().getRootElement().element("rank1_rewards");
        if (root == null) return;
        
        crossRankConf = new ArrayList<>();
        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        for (Element element : childElements) {
            Row row = new Row(element);
            NewLotteryActivityRankConf conf = new NewLotteryActivityRankConf(row);
            crossRankConf.add(conf);
        }
    }
    
    private void parseGroup() {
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
        }
    }
    
    @Override
    public ActivityExhibitionItem toExhibitonItem(long userId) {
        ActivityExhibitionItem item = 1 + CityService.instance.getCityLevel(userId) >= openLevel ? super.toExhibitonItem(userId) : null;
        if (item != null) {
            item.icons = Lists.newArrayList();
            for (NewLotteryBonus bonus : bonusMap.values()) {
                item.icons.add(bonus.getIcon());
            }
        }
        return item;
    }
    
    public int getDayIndex() { // 目前所处的天数，从0开始
        long start = base.getBeginTime() * Time.Second;
        return GameUtility.getDateDiff(start, Time.nowLong());
    }
    
    public Map<Integer, Integer> getServerGroupMap() {
        return serverGroupMap;
    }
    public int getGroupId() {
        return groupId;
    }
    
    public int getOpenLevel() {
        return openLevel;
    }
    
    public int getCostGid() {
        return costGid;
    }
    
    public int getLuckMax() {
        return luckMax;
    }
    
    public int getLuckMin() {
        return luckMin;
    }
    
    public int getFirstTime() {
        return firstTime;
    }
    
    public int getDailyFree() {
        int index = getDayIndex();
        return index >= dailyFree.size() ? 0 : dailyFree.get(index);
    }
    
    public int getDayOneFree() {
        return dailyFree.get(0);
    }
    
    public int getCrossSkinGid() {
        return crossSkinGid;
    }
    
    public int getCrossSkinLevel() {
        return crossSkinLevel;
    }
    
    public int getCrossBoardMin() {
        return crossBoardMin;
    }
    public int getLocalSkinGid() {
        return localSkinGid;
    }
    
    public int getLocalSkinLevel() {
        return localSkinLevel;
    }
    
    public int getLocalBoardMin() {
        return localBoardMin;
    }
    
    public int getWeight1Times() {
        return weight1Times;
    }
    
    public List<NewLotteryActivityPoolConf> getPoolConfs() {
        return poolConf;
    }
    
    public List<NewLotteryActivityBoxConf> getBoxConfs() {
        return boxConf;
    }
    
    public int getBoxNumber() {
        return boxConf.size();
    }
    
    public List<NewLotteryActivityRankConf> getlocalRankConfs() {
        return localRankConf;
    }
    
    public List<NewLotteryActivityRankConf> getCrossRankConfs() {
        return crossRankConf;
    }
    
    public NewLotteryActivityPoolConf getPoolReward() {
        return poolRewards.get();
    }
    
    public NewLotteryActivityPoolConf getWeight1Reward() {
        return weight1Rewards.get();
    }
    
    public NewLotteryActivityPoolConf getPoolRewardWithoutBigOne() {
        return poolRewardsWithoutBigOne.get();
    }
    
    public NewLotteryActivityPoolConf getWeight1RewardWithoutBigOne() {
        return weight1RewardsWithoutBigOne.get();
    }
    
    public NewLotteryActivityPoolConf getFirstTimeReward() {
        return firstTimeRewards.get();
    }
    
    public NewLotteryActivityPoolConf getBigReward() {
        return poolConf.get(BigRewardGid - 1);
    }
    
    public boolean isBigReward(int gid) {
        return gid == BigRewardGid;
    }
    
    public int getActiveDay() {
        return activeDay;
    }
    
    public String getBoxMailTitle(GameLanguage language) {
        return this.base.getl10nText(unreceiveBoxTitleId, language);
    }
    
    public String getBoxMailContent(GameLanguage language) {
        return this.base.getl10nText(unreceiveBoxContentId, language);
    }
    
    public String getLocalBoardMailTitle(GameLanguage language) {
        return this.base.getl10nText(localBoardTitleId, language);
    }
    
    public String getLocalBoardMailContent(GameLanguage language) {
        return this.base.getl10nText(localBoardContentId, language);
    }
    
    public String getCrossBoardMailTitle(GameLanguage language) {
        return this.base.getl10nText(crossBoardTitleId, language);
    }
    
    public String getCrossBoardMailContent(GameLanguage language) {
        return this.base.getl10nText(crossBoardContentId, language);
    }
    
    public String getTop10MailTitle(GameLanguage language) {
        return this.base.getl10nText(top10TitleId, language);
    }
    
    public String getTop10MailContent(GameLanguage language) {
        return this.base.getl10nText(top10ContentId, language);
    }
    
    public String getProbShow(GameLanguage language) {
        return this.base.getl10nText(probShowId, language);
    }
    
    public int getLocalRankSize() {
        int res = 0;
        for (NewLotteryActivityRankConf conf : localRankConf) {
            if (res < conf.getMaxRank()) {
                res = conf.getMaxRank();
            }
        }
        return res;
    }
    
    public List<Reward> getLocalRankReward(int rank) {
        for (NewLotteryActivityRankConf conf : localRankConf) {
            if (conf.inRank(rank)) return conf.getRewards();
        }
        return null;
    }
    
    public int getCrossRankSize() {
        int res = 0;
        for (NewLotteryActivityRankConf conf : crossRankConf) {
            if (res < conf.getMaxRank()) {
                res = conf.getMaxRank();
            }
        }
        return res;
    }
    
    public List<Reward> getCrossRankReward(int rank) {
        for (NewLotteryActivityRankConf conf : crossRankConf) {
            if (conf.inRank(rank)) return conf.getRewards();
        }
        return null;
    }

    public Map<Integer, NewLotteryBonus> getBonusMap() {
        return bonusMap;
    }

    public Set<Integer> getNewTipsSet() {
        return newTipsSet;
    }

    public boolean isShowNewTip() {
        return showNewTip;
    }

    public List<ViewShowRatio> getShowRatioList() {
        return showRatioList;
    }
}
