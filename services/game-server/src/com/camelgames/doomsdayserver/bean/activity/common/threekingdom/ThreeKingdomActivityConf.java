package com.camelgames.doomsdayserver.bean.activity.common.threekingdom;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.camelgames.doomsdayserver.GameEnums.ActivityStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityRankReward;
import com.camelgames.doomsdayserver.schedule.DeleteActivityViewEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.activity.common.threekingdom.ThreeKingdomActivityManager;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomDataManager;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomAct;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

public class ThreeKingdomActivityConf {
    protected ActivityBaseConf base;

    protected List<RankRewardConf> perRankConfList = Lists.newArrayList(); // 个人排名奖励
    private int personalRankMax;
    protected List<RankRewardConf> alliRankConfList = Lists.newArrayList(); // 联盟排名奖励
    private int alliRankMax;
    protected Map<Integer,FinalScoreRewardConf> finalsRewardConfMap = Maps.newHashMap(); // 积分赛奖励

    protected Map<Integer, PreGroup> preGroupMap = Maps.newHashMap();// 小组赛赛程
    protected int groupStageTurns; // 小组赛轮次

    protected Map<Integer, List<Integer>> serverGroupMap = Maps.newHashMap();// 联盟分组
    protected Map<Integer, Integer> serverMap = Maps.newHashMap();// 联盟分组

    protected Map<Integer, HuntTreasureConf> hunTreasureConfMap = Maps.newTreeMap();
    protected Map<Integer, HuntTreasureExchangeItemConf> huntTreasureExchangeConfMap = Maps.newTreeMap();//兑换的物品对应的原型map
    protected Map<Integer, HuntTreasureConf> sureTreasureConfMap = Maps.newTreeMap();
    protected Reward huntTreasureConsumeItem;//探索消耗物品

    protected List<ThreeKingdomScoreConf> scoreConfs = Lists.newArrayList();

    protected int joinAlliance; // 入盟时间
    protected int top60; // 王国每个服务器前3名直邀
    protected int groupSize; // 初赛分组
    protected int peopleMax; // 参与人数上限
    protected int cityLevel; // 参与城堡等级
    protected int alliSize; // 总联盟数
    protected int preTopN; // 小组赛前N名晋级
    protected int showHours; // 上线展示期
    protected int groupHours; // 小组赛每轮时长
    protected int finalsHours; // 决赛每轮时长
    protected int resultHours; // 决赛结算/结果展示
    protected Map<Integer, Integer> spyCountAndCostMap = Maps.newHashMap(); // 每个玩家可侦察次数及对应消耗gvg币的个数,1,10;2,20;3,40;4,100;5,200  //玩家侦查次数：侦查花费
    protected int huntTreasureBuyNum;//探宝购买项的购买次数

    protected int point;//单个小据点得分
    protected int extraPoint;//攻破大据点时额外得分
    protected int centerBreakPoint;//主城被攻破时扣除积分
    protected int emptyHonorPoint;//玩家翻开空据点所得个人荣耀

    public static final int CELL_COUNT = 16;
    public static final int ISLAND_COUNT = 7;

    protected Reward superReward;

    public ThreeKingdomActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        this.initConstantMap();
        this.initPointConf();
        this.parsePersonalRankConf();
        this.parseAllianceRankConf();
        this.parsePreGroupConf();
        this.parseFinalsRewardConf();
        this.parseServerGroupConf();
        this.parseHuntTreasureConf();
        this.parseHuntTreasureExchangeConf();
        this.parseHuntTreasureConsumeItemConf();
        this.parseScoreConf();
    }
    
    public static class ThreeKingdomScoreConf {
        protected int point;
        protected List<Reward> rewards = Lists.newArrayList();
        
        public int getPoint() {
            return point;
        }
        
        public List<Reward> getRewards() {
            return rewards;
        }
        
        public ThreeKingdomScoreConf() {
        }
        
        public ThreeKingdomScoreConf(int point) {
            this.point = point;
        }
    }
    
    public static class HuntTreasureConf {
        protected int cellId;
        protected Reward reward;
        protected int wetight;
        protected int notGetLimit;
        protected int sureGetLimit;
        protected int superReward;

        public int getCellId() {
            return cellId;
        }

        public void setCellId(int cellId) {
            this.cellId = cellId;
        }

        public Reward getReward() {
            return reward;
        }

        public void setReward(Reward reward) {
            this.reward = reward;
        }

        public int getWetight() {
            return wetight;
        }

        public void setWetight(int wetight) {
            this.wetight = wetight;
        }

        public int getNotGetLimit() {
            return notGetLimit;
        }

        public void setNotGetLimit(int notGetLimit) {
            this.notGetLimit = notGetLimit;
        }

        public int getSureGetLimit() {
            return sureGetLimit;
        }

        public void setSureGetLimit(int sureGetLimit) {
            this.sureGetLimit = sureGetLimit;
        }

        public int getSuperReward() {
            return superReward;
        }

        public void setSuperReward(int superReward) {
            this.superReward = superReward;
        }
    }
    
    public static class HuntTreasureExchangeItemConf {
        protected int number;//序号
        protected int exchangeItemId;//兑换使用道具Id
        protected int exchangeNumber;//兑换使用单价
        protected int exchangeLimit;//兑换限制
        protected int exchangeGet;//一次兑换对应的物品个数

        public int getNumber() {
            return number;
        }

        public void setNumber(int number) {
            this.number = number;
        }

        public int getExchangeItemId() {
            return exchangeItemId;
        }

        public void setExchangeItemId(int item) {
            this.exchangeItemId = item;
        }

        public int getExchangeNumber() {
            return exchangeNumber;
        }

        public void setExchangeNumber(int exchangeNumber) {
            this.exchangeNumber = exchangeNumber;
        }

        public int getExchangeLimit() {
            return exchangeLimit;
        }

        public void setExchangeLimit(int exchangeLimit) {
            this.exchangeLimit = exchangeLimit;
        }

        public int getExchangeGet() {
            return exchangeGet;
        }

        public void setExchangeGet(int exchangeGet) {
            this.exchangeGet = exchangeGet;
        }
    }
    
    private void parseHuntTreasureConf() {
        Element root = base.getXml().getRootElement().element("hunt_treasure");
        if (root == null) {
            return;
        }
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            HuntTreasureConf item = new HuntTreasureConf();
            item.cellId = row.getCellByName("cell_id").getInt();
            List<Reward> rwds = ConfUtil.parseRewardStr(row.getCellByName("rewards").getString());
            item.reward = rwds.get(0);
            item.wetight = row.getCellByName("weight").getInt();
            item.notGetLimit = row.getCellByName("not_get").getInt(0);
            item.sureGetLimit = row.getCellByName("sure_get").getInt(0);
            item.superReward = row.getCellByName("super_reward").getInt(0);

            if(item.sureGetLimit >0){
                sureTreasureConfMap.put(item.sureGetLimit , item);
            }

            if(item.superReward == 1){
                superReward = item.reward;
            }

            hunTreasureConfMap.put(item.cellId, item);
        }
    }
    
    private void parseHuntTreasureConsumeItemConf() {
        Element root = base.getXml().getRootElement().element("hunt_treasure_consume");
        if (root == null) {
            return;
        }
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            List<Reward> rwds = ConfUtil.parseRewardStr(row.getCellByName("explore_cost").getString());
            huntTreasureConsumeItem = rwds.get(0);

            huntTreasureBuyNum = row.getCellByName("huntTreasureBuyNum").getInt(1);
            break;
        }
    }


    private void parseHuntTreasureExchangeConf() {
        Element root = base.getXml().getRootElement().element("hunt_treasure_exchange");
        if (root == null) {
            return;
        }
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            HuntTreasureExchangeItemConf item = new HuntTreasureExchangeItemConf();
            item.number = row.getCellByName("number").getInt();
            item.exchangeItemId = row.getCellByName("exchange_item").getInt();
            item.exchangeNumber = row.getCellByName("exchange_number").getInt();
            item.exchangeLimit = row.getCellByName("exchange_limit").getInt();
            item.exchangeGet = row.getCellByName("exchange_get").getInt();

            huntTreasureExchangeConfMap.put(item.getNumber(), item);
        }
    }
    
    private void parseScoreConf() {
        Element root = base.getXml().getRootElement().element("phase_reward");
        if (root == null) {
            return;
        }
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            ThreeKingdomScoreConf item = new ThreeKingdomScoreConf();
            item.point = row.getCellByName("phase_reward_points").getInt();
            item.rewards = ConfUtil.parseRewardStr(row.getCellByName("phase_reward").getString());
            scoreConfs.add(item);
        }
        scoreConfs.sort(new Comparator<ThreeKingdomScoreConf>() {
            @Override
            public int compare(ThreeKingdomScoreConf o1, ThreeKingdomScoreConf o2) {
                return o1.point - o2.point;
            }
        });
    }

    private void initConstantMap() {
        Element root = base.getXml().getRootElement().element("constant");
        if (root == null) {
            return;
        }
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            String s = row.getCellByName("top_60").getString();
            if (Strings.isNullOrEmpty(s) || s.equals("0"))
                return;
            top60 = row.getCellByName("top_60").getInt(4);
            groupSize = row.getCellByName("groupSize").getInt(8);
            joinAlliance = (int) (row.getCellByName("joinAlliance").getInt(4) * Time.Day / 1000);
            peopleMax = row.getCellByName("peopleMax").getInt(60);
            cityLevel = ConfUtil.getDataLevel(row.getCellByName("cityLevel").getInt(25));
            alliSize = row.getCellByName("alliSize").getInt(200);
            String spyCounrCostStr = row.getCellByName("countCost").getString("");
            String[] strs = spyCounrCostStr.split(";");
            for (String scc : strs) {
                String[] sArr = scc.split(",");
                if (sArr.length != 2) {
                    continue;
                }
                spyCountAndCostMap.put(Integer.parseInt(sArr[0]),Integer.parseInt(sArr[1]));
            }

            showHours = (int) (row.getCellByName("showHours").getInt() * Time.Hour);
            groupHours = (int) (row.getCellByName("groupHours").getInt() * Time.Hour);
            finalsHours = (int) (row.getCellByName("finalsHours").getInt() * Time.Hour);
            resultHours = (int) (row.getCellByName("resultHours").getInt() * Time.Hour);
            preTopN = row.getCellByName("preTopN").getInt(4);

        }

    }

    private void parseServerGroupConf() {
        Element root = base.getXml().getRootElement().element("server_group");
        if (root == null) {
            return;
        }
        for (Element child : (List<Element>) root.elements()) {
            Row row = new Row(child);
            int index = row.getCellByName("index").getInt(0);
            List<Integer> servers = GameUtility.convertStringToList(row.getCellByName("servers").getString(),
                    Integer.class);
            serverGroupMap.put(index, servers);

            for (int serverId : servers) {
                serverMap.put(serverId, index);
            }
        }
    }

    private void initPointConf() {
        Element root = base.getXml().getRootElement().element("point_conf");
        if (root == null) {
            return;
        }
        List<Element> childElements = root.elements();
        //实际只有一行配置数据
        childElements.forEach(e->{
            Row row = new Row(e);
            point = row.getCellByName("point").getInt(10);
            extraPoint = row.getCellByName("extra_point").getInt(100);
            centerBreakPoint = row.getCellByName("center_break").getInt(200);
            emptyHonorPoint = row.getCellByName("empty_honor").getInt(20);
        });
        
    }

    private void parsePersonalRankConf() {
        Element root = base.getXml().getRootElement().element("personal_reward");
        for (Element child : (List<Element>) root.elements()) {
            Row row = new Row(child);
            String indStr = row.getCellByName("ind").getString();
            String[] inds = indStr.split(",");

            List<Reward> reward = ConfUtil.parseRewardStr(row.getCellByName("reward").getString());
            RankRewardConf rconf = new RankRewardConf(Integer.parseInt(inds[0]), Integer.parseInt(inds[1]), reward);
            this.perRankConfList.add(rconf);
            if (rconf.getEndIndex() >= this.personalRankMax) {
                this.personalRankMax = rconf.getEndIndex();
            }
        }
    }

    private void parseAllianceRankConf() {
        Element root = base.getXml().getRootElement().element("alliance_reward");
        for (Element child : (List<Element>) root.elements()) {
            Row row = new Row(child);
            String indStr = row.getCellByName("ind").getString();
            String[] inds = indStr.split(",");

            List<Reward> reward = ConfUtil.parseRewardStr(row.getCellByName("reward").getString());
            List<Reward> masterReward = ConfUtil.parseRewardStr(row.getCellByName("masterReward").getString());
            List<Reward> rewardOther = ConfUtil.parseRewardStr(row.getCellByName("rewardother").getString());
            int alliancePopularity = row.getCellByName("alliance_popularity").getInt(0);
            RankRewardConf rconf = new RankRewardConf(Integer.parseInt(inds[0]), Integer.parseInt(inds[1]), reward,
                    masterReward, rewardOther,alliancePopularity);
            this.alliRankConfList.add(rconf);
            if (rconf.getEndIndex() >= this.alliRankMax) {
                this.alliRankMax = rconf.getEndIndex();
            }
        }
    }

    private void parseFinalsRewardConf() {
        Element root = base.getXml().getRootElement().element("finals_reward");
        for (Element child : (List<Element>) root.elements()) {
            Row row = new Row(child);
            int score = row.getCellByName("score").getInt();

            List<Reward> rewards = ConfUtil.parseRewardStr(row.getCellByName("reward").getString());
            List<Reward> masterRewards = ConfUtil.parseRewardStr(row.getCellByName("masterReward").getString());
            List<Reward> otherRewards = ConfUtil.parseRewardStr(row.getCellByName("rewardother").getString());
            int honorBuildingGid = row.getCellByName("honor_buildingreward").getInt();
            int alliancePopularity = row.getCellByName("alliance_popularity").getInt(0);
            FinalScoreRewardConf rconf = new FinalScoreRewardConf(score, rewards, masterRewards, otherRewards, honorBuildingGid,alliancePopularity);
            this.finalsRewardConfMap.put(score, rconf);
        }
    }

    private void parsePreGroupConf() {
        Element root = base.getXml().getRootElement().element("pre_group");

        Map<Integer, PreGroup> map = Maps.newHashMap();
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            PreGroup conf = new PreGroup();
            conf.init(new Row(child));
            map.put(conf.getIndex(), conf);
        }
        groupStageTurns = map.size();
        this.preGroupMap = map;
    }

    public static class ThreeKingdomPointConf {

        protected int index;
        protected int point;

        public void init(Row row) {
            this.index = row.getCellByName("index").getInt(0);
            this.point = row.getCellByName("point").getInt(0);
        }

        public int getIndex() {
            return index;
        }

        public int getPoint() {
            return point;
        }
    }

    public static class RankRewardConf {
        int startIndex;
        int endIndex;
        List<Reward> rewards = Lists.newArrayList();
        List<Reward> masterReward = Lists.newArrayList();
        List<Reward> rewardOther = Lists.newArrayList();
        int honorBuildingreward = -1;
        int alliancePopularity;

        public RankRewardConf() {

        }

        public RankRewardConf(int startInd, int endInd, List<Reward> rewards) {
            this.startIndex = startInd;
            this.endIndex = endInd;
            this.rewards = rewards;
        }

        public RankRewardConf(int startInd, int endInd, List<Reward> rewards, List<Reward> masterReward,
                List<Reward> rewardOther,int alliancePopularity) {
            this.startIndex = startInd;
            this.endIndex = endInd;
            this.rewards = rewards;
            this.masterReward = masterReward;
            this.rewardOther = rewardOther;
            this.alliancePopularity = alliancePopularity;
        }
        
        public RankRewardConf(int startInd, int endInd, List<Reward> rewards, List<Reward> masterReward, List<Reward> rewardOther, int honourBuildingGid,int alliancePopularity) {
            this.startIndex = startInd;
            this.endIndex = endInd;
            this.rewards = rewards;
            this.masterReward = masterReward;
            this.rewardOther = rewardOther;
            this.honorBuildingreward = honourBuildingGid;
            this.alliancePopularity = alliancePopularity;
        }

        public final ActivityRankReward toMessage() {
            ActivityRankReward message = new ActivityRankReward();
            message.startIndex = startIndex;
            message.endIndex = endIndex;
            message.rewards = rewards;
            message.otherRewards = masterReward;
            if (this.honorBuildingreward > 0) {
                message.honourBuildingReward = honorBuildingreward;
            }
            if(this.alliancePopularity > 0) {
            	message.alliancePopularity = alliancePopularity;
            }
            return message;
        }

        public boolean isCurrentReward(int rank) {
            if (rank >= startIndex && rank <= endIndex) {
                return true;
            }
            return false;
        }

        public List<Reward> getMasterReward() {
            return masterReward;
        }

        public List<Reward> getRewardOther() {
            return rewardOther;
        }

        public List<Reward> getRewardsWithoutJoinBattle() {
            return rewardOther;
        }

        public List<Reward> getRewards() {
            return rewards;
        }

        public int getEndIndex() {
            return endIndex;
        }

        public int getHonourBuildingGid() {
            return honorBuildingreward;
        }
        
        public int getAlliancePopularity() {
			return alliancePopularity;
		}
        
    }

    public static class FinalScoreRewardConf {
        int score;
        List<Reward> rewards = Lists.newArrayList();
        List<Reward> masterReward = Lists.newArrayList();
        List<Reward> rewardOther = Lists.newArrayList();
        int honorBuildingGid = -1;
        
        int alliancePopularity;

        public FinalScoreRewardConf() {

        }

        public FinalScoreRewardConf(int score, List<Reward> rewards, List<Reward> masterReward,List<Reward> rewardOther, int honourBuildingGid,int alliancePopularity) {
            this.score = score;
            this.rewards = rewards;
            this.masterReward = masterReward;
            this.rewardOther = rewardOther;
            this.honorBuildingGid = honourBuildingGid;
            this.alliancePopularity = alliancePopularity;
        }

        public final ActivityRankReward toMessage() {
            ActivityRankReward message = new ActivityRankReward();
            message.startIndex = score;
            message.endIndex = score;
            message.rewards = rewards;
            message.otherRewards = masterReward;
            if (this.honorBuildingGid > 0) {
                message.honourBuildingReward = honorBuildingGid;
            }
            if(this.alliancePopularity > 0) {
            	message.alliancePopularity = alliancePopularity;
            }
            return message;
        }


        public List<Reward> getMasterReward() {
            return masterReward;
        }

        public List<Reward> getRewards() {
            return rewards;
        }

        public List<Reward> getRewardOther(){
            return rewardOther;
        }

        public int getHonourBuildingGid() {
            return honorBuildingGid;
        }
        
        public int getAlliancePopularity() {
			return alliancePopularity;
		}
    }

    public static class PreGroup {

        protected int index;
        protected List<Integer> pre = Lists.newArrayList();

        public void init(Row row) {
            this.index = row.getCellByName("index").getInt();
            for (int i = 1; i <= 3; i++) {
                String preStr = row.getCellByName("count" + i).getString();
                if (Strings.isNullOrEmpty(preStr)) {
                    break;
                }
                List<Integer> list = GameUtility.convertStringToList(preStr, Integer.class);
                pre.addAll(list);
            }
        }

        public int getIndex() {
            return index;
        }

        public List<Integer> getPre() {
            return pre;
        }
    }

    public ActivityExhibitionItem toExhibitonItem(long userId) {
        WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
        if (wu == null || !wu.isLocalUser() || !wu.hasAlliance()) {
            return null;
        }
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getActById(this.getId());
        if (act == null || !act.isActValid()) {
            return null;
        }
        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        if (conf == null) {
            return null;
        }
        if (this.base.isEnable() && this.base.getStatus() == ActivityStatus.Valid) {
            if (!StringUtils.isEmpty(this.base.getIcon()) && !StringUtils.isEmpty(this.base.getTitle(wu.getLanguage()))
                    && !StringUtils.isEmpty(this.base.getDesc(wu.getLanguage()))) {
                String desc = this.base.getDesc(wu.getLanguage());
                String title = this.base.getTitle(wu.getLanguage());
                ActivityExhibitionItem item = new ActivityExhibitionItem();
                item.background = this.base.getBackGround();
                item.icon = this.base.getIcon();
                item.id = this.base.getId();
                item.startTime = act.getStartTime() / Time.Second;
                item.endTime = act.getEndTime() / Time.Second;
                item.desc = desc;
                item.title = title;
                item.type = this.base.getType().id();
                item.threeKingdomStatus = act.getActStatus().id();
                item.banner = this.base.getBanner();
                item.actEndTime = act.getEndviewTime() / Time.Second;
                ScheduleEventManager.instance.submit(new DeleteActivityViewEvent(userId, act.getActId(), act.getEndviewTime()));
                return item;
            }
        }
        return null;
    }

    public long getId() {
        return this.base.getId();
    }

    public ActivityBaseConf getBase() {
        return this.base;
    }

    public int getBeginTime() {
        return this.base.getBeginTime();
    }

    public int getEndTime() {
        return this.base.getEndTime();
    }
    
    public Map<Integer, List<Integer>> getServerGroupMap() {
        return serverGroupMap;
    }

    public Map<Integer, Integer> getServerMap() {
        return serverMap;
    }

    public int getJoinAlliance() {
        return joinAlliance;
    }

    public int getGroupSize() {
        return groupSize;
    }

    public int getPeopleMax() {
        return peopleMax;
    }

    public int getCityLevel() {
        return cityLevel;
    }

    public int getShowHours() {
        return showHours;
    }

    public int getGroupHours() {
        return groupHours;
    }

    public int getFinalsHours() {
        return finalsHours;
    }

    public int getResultHours() {
        return resultHours;
    }

    public int getPreTopN() {
        return preTopN;
    }

    public Map<Integer, HuntTreasureConf> getHunTreasureConfMap() {
        return hunTreasureConfMap;
    }


    public int getTop60() {
        return top60;
    }

    public int getPoint() {
        return point;
    }

    public int getExtraPoint() {
        return extraPoint;
    }

    public int getCenterBreakPoint() {
        return centerBreakPoint;
    }

    public int getEmptyHonorPoint() {
        return emptyHonorPoint;
    }

    public Map<Integer, PreGroup> getPreGroupMap() {
        return preGroupMap;
    }

    public int getAlliSize() {
        return alliSize;
    }

    public int getSpyCount() {
        return spyCountAndCostMap.size();
    }
    
    public int getGroupStageTurns() {
        return groupStageTurns;
    }
    
    public List<ActivityRankReward> getPerRankRewars() {
        List<ActivityRankReward> retList = new ArrayList<ActivityRankReward>();
        for (RankRewardConf rConf : perRankConfList) {
            ActivityRankReward views = rConf.toMessage();
            retList.add(views);
        }
        return retList;
    }

    public List<ActivityRankReward> getAlliRankRewars() {
        List<ActivityRankReward> retList = new ArrayList<ActivityRankReward>();
        for (RankRewardConf rConf : alliRankConfList) {
            ActivityRankReward views  = rConf.toMessage();
            retList.add(views);
        }
        return retList;
    }
    
    public List<ActivityRankReward> getFinalsRewardMessage() {
        List<ActivityRankReward> retList = new ArrayList<ActivityRankReward>();
        for (FinalScoreRewardConf rConf : finalsRewardConfMap.values()) {
            ActivityRankReward views = rConf.toMessage();
            retList.add(views);
        }
        return retList;
    }

    public List<RankRewardConf> getPerRankConfList() {
        return perRankConfList;
    }

    public List<RankRewardConf> getAlliRankConfList() {
        return alliRankConfList;
    }
    
    public Map<Integer, FinalScoreRewardConf> getFinalsRewardConfMap() {
        return finalsRewardConfMap;
    }
    
    public Map<Integer, HuntTreasureConf> getHuntTreasureConfMap() {
        return hunTreasureConfMap;
    }

    public Set<Integer> getAllHurtTreasureCellIds(){
        return hunTreasureConfMap.keySet();
    }
    
    public Map<Integer, HuntTreasureExchangeItemConf> getHuntTreasureExchangeConfMap() {
        return huntTreasureExchangeConfMap;
    }

    public Reward getHuntTreasureConsumeItem() {
        return huntTreasureConsumeItem;
    }

    public int getPersonalRankMax() {
        return personalRankMax;
    }

    public int getAlliRankMax() {
        return alliRankMax;
    }

    public List<ThreeKingdomScoreConf> getScoreConfs() {
        return scoreConfs;
    }

    public int getHuntTreasureBuyNum() {
        return huntTreasureBuyNum;
    }

    public Map<Integer, HuntTreasureConf> getSureTreasureConfMap() {
        return sureTreasureConfMap;
    }

    public int getSpyNeed(int spyNum) {
        return spyCountAndCostMap.getOrDefault(spyNum, 200);
    }

    public Reward getSuperReward(){
        return superReward;
    }
}
