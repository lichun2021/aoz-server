package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.doomsdayserver.GameEnums.ActivityStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.grouppurchasing.GroupPurchasingDataManager;
import com.camelgames.doomsdayserver.grouppurchasing.GroupPurchasingService;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingAct;
import com.camelgames.doomsdayserver.grouppurchasing.bean.gamedb.GroupPurchasingUserScore;
import com.camelgames.doomsdayserver.grouppurchasing.view.ViewGroupPurchasingInfo;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityRankReward;
import com.camelgames.doomsdayserver.schedule.DeleteActivityViewEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.activity.common.GroupPurchasingActivityManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.MathUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class GroupPurchasingActivityConf extends CommonActivityConf {
    
    private List<PersonalRewardConf> personalRewards = Lists.newArrayList();
    private Set<Integer> newTipsSet = Sets.newHashSet();
    private boolean showNewTip;
    private List<MileStone> allianceMileStone = Lists.newArrayList();
    private List<MileStone> serverMileStone = Lists.newArrayList();
    private int personalRewardScoreMax = 0;
    private int allianceMileStoneScoreMax = 0;
    private int serverMileStoneScoreMax = 0;
    private List<RankRewardConf> personalRankRewards = Lists.newArrayList();
    private int personalRankMax;
    private List<RankRewardConf> allianceRankRewards = Lists.newArrayList();
    private int allianceRankMax;
    private List<RankRewardConf> serverRankRewards = Lists.newArrayList();
    private int serverRankMax;
    private Map<Integer, List<Integer>> groupMap = new HashMap<>();
    private Map<Integer, Integer> serverGroupMap = new HashMap<>();
    private int groupId = -1;
    
    private int exchangeRate = 10;
    private Map<Integer, Integer> lotteryCount = Maps.newHashMap();
    private Map<Integer, List<Reward>> lotteryRewards = Maps.newHashMap();
    private int allianceEffectGid;
    private long allianceEffectDuration;
    private int firstAllianceEffectGid;
    private long firstAllianceEffectDuration;
    private int serverEffectGid;
    private long serverEffectDuration;
    private int firstServerEffectGid;
    private long firstServerEffectDuration;
    private int joinCityLevel;
    private Set<Integer> newAllianceItem;
    private Set<Integer> newServerItem;
    
    @Override
    public void init() {
        parsePersonalRewards();
        parseAllianceMileStone();
        parseServerMileStone();
        parsePersonalRankRewards();
        parseAllianceRankRewards();
        parseServerRankRewards();
        parseGroup();
        parseConstants();
        parseBaseImage();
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
    
    private void parseConstants() {
        Element root = base.getXml().getRootElement().element("constants");
        if (root == null) return;
        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        for (Element element : childElements) {
            Row row = new Row(element);
            exchangeRate = row.getCellByName("gold_score_exchangeRate").getInt(10);
            String winnersquantity = row.getCellByName("winnersquantity").getString();
            List<Integer> wqLst = GameUtility.convertStringToList(winnersquantity.replace(";", ","), Integer.class);
            for (int i = 0; i < wqLst.size(); i += 2) {
                lotteryCount.put(wqLst.get(i), wqLst.get(i + 1));
            }
            String Rewardcontent = row.getCellByName("Rewardcontent").getString();
            String[] rewardStr = Rewardcontent.split(";");
            for (int i = 0; i < rewardStr.length; i++) {
                List<Reward> rewards = Lists.newArrayList();
                String[] rewardArr = rewardStr[i].split(",");
                for (int j = 0; j < rewardArr.length; j += 3) {
                    Integer rewardGid = MathUtils.parseInt(rewardArr[j]);
                    int rewardLevel = ConfUtil.getDataLevel(MathUtils.parseInt(rewardArr[j + 1]));
                    Integer rewardCount = MathUtils.parseInt(rewardArr[j + 2]);
                    rewards.add(new Reward(rewardGid, rewardLevel, rewardCount));
                }
                lotteryRewards.put(i + 1, rewards);
            }
            String[] allianceBoost = row.getCellByName("allianceBoost_gid").getString().split(",");
            allianceEffectGid = Integer.valueOf(allianceBoost[0]);
            allianceEffectDuration = Integer.valueOf(allianceBoost[1]) * Time.DailyTime * Time.Second;
            String[] firstallianceBoost = row.getCellByName("firstallianceBoost_gid").getString().split(",");
            firstAllianceEffectGid = Integer.valueOf(firstallianceBoost[0]);
            firstAllianceEffectDuration = Integer.valueOf(firstallianceBoost[1]) * Time.DailyTime * Time.Second;
            String[] serverBoost = row.getCellByName("serverBoost_gid").getString().split(",");
            serverEffectGid = Integer.valueOf(serverBoost[0]);
            serverEffectDuration = Integer.valueOf(serverBoost[1]) * Time.DailyTime * Time.Second;
            String[] firstserverBoost = row.getCellByName("firstserverBoost_gid").getString().split(",");
            firstServerEffectGid = Integer.valueOf(firstserverBoost[0]);
            firstServerEffectDuration = Integer.valueOf(firstserverBoost[1]) * Time.DailyTime * Time.Second;
            joinCityLevel = ConfUtil.getDataLevel(row.getCellByName("join_cityLevel").getInt(9));
            newAllianceItem =GameUtility.convertStringToSet(row.getString("new_alliance", ""), Integer.TYPE);
            newServerItem = GameUtility.convertStringToSet(row.getString("new_server", ""), Integer.TYPE);
        }
    }
    
    private void parseGroup() {
        Element root = base.getXml().getRootElement().element("group");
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
            groupMap.put(groupId, GameUtility.convertStringToList(row.getCellByName("server").getString(), Integer.class));
        }
    }
    
    private void parseServerRankRewards() {
        Element root = base.getXml().getRootElement().element("server_rankingReward");
        if (root == null) return;
        for (Element child : (List<Element>) root.elements()) {
            Row row = new Row(child);
            String indStr = row.getCellByName("serverRankingInd").getString();
            String[] inds = indStr.split(",");
            List<Reward> rewards = ConfUtil.parseRewardStr(row.getCellByName("serverRankingReward").getString());
            RankRewardConf conf = new RankRewardConf(Integer.parseInt(inds[0]), Integer.parseInt(inds[1]), rewards);
            serverRankRewards.add(conf);
            if (conf.getEndIndex() >= this.serverRankMax) {
                this.serverRankMax = conf.getEndIndex();
            }
        }
    }
    
    private void parseAllianceRankRewards() {
        Element root = base.getXml().getRootElement().element("alliance_rankingReward");
        if (root == null) return;
        for (Element child : (List<Element>) root.elements()) {
            Row row = new Row(child);
            String indStr = row.getCellByName("allianceRankingInd").getString();
            String[] inds = indStr.split(",");
            List<Reward> rewards = ConfUtil.parseRewardStr(row.getCellByName("allianceRankingReward").getString());
            RankRewardConf conf = new RankRewardConf(Integer.parseInt(inds[0]), Integer.parseInt(inds[1]), rewards);
            allianceRankRewards.add(conf);
            if (conf.getEndIndex() >= this.allianceRankMax) {
                this.allianceRankMax = conf.getEndIndex();
            }
        }
    }
    
    private void parsePersonalRankRewards() {
        Element root = base.getXml().getRootElement().element("personal_rankingReward");
        if (root == null) return;
        for (Element child : (List<Element>) root.elements()) {
            Row row = new Row(child);
            String indStr = row.getCellByName("personalRankingInd").getString();
            String[] inds = indStr.split(",");
            List<Reward> rewards = ConfUtil.parseRewardStr(row.getCellByName("personalRankingReward").getString());
            RankRewardConf conf = new RankRewardConf(Integer.parseInt(inds[0]), Integer.parseInt(inds[1]), rewards);
            personalRankRewards.add(conf);
            if (conf.getEndIndex() >= this.personalRankMax) {
                this.personalRankMax = conf.getEndIndex();
            }
        }
    }
    
    private void parseServerMileStone() {
        Element root = base.getXml().getRootElement().element("server_reward");
        if (root == null) return;
        for (Element child : (List<Element>) root.elements()) {
            Row row = new Row(child);
            int id = row.getCellByName("serverMilestoneID").getInt();
            int score = row.getCellByName("serverMilestoneScore").getInt();
            double price = row.getCellByName("serverPrice").getDouble();
            int off = row.getCellByName("serverPriceoff").getInt();
            int discount = row.getCellByName("discount").getInt();
            MileStone conf = new MileStone(id, score, price, off, discount);
            serverMileStone.add(conf);
            serverMileStoneScoreMax = Math.max(serverMileStoneScoreMax, score);
        }
    }
    
    private void parseAllianceMileStone() {
        Element root = base.getXml().getRootElement().element("alliance_reward");
        if (root == null) return;
        for (Element child : (List<Element>) root.elements()) {
            Row row = new Row(child);
            int id = row.getCellByName("allianceMilestoneID").getInt();
            int score = row.getCellByName("allianceMilestoneScore").getInt();
            double price = row.getCellByName("alliancePrice").getDouble();
            int off = row.getCellByName("alliancePriceoff").getInt();
            int discount = row.getCellByName("discount").getInt();
            MileStone conf = new MileStone(id, score, price, off, discount);
            allianceMileStone.add(conf);
            allianceMileStoneScoreMax = Math.max(allianceMileStoneScoreMax, score);
        }
    }
    
    private void parsePersonalRewards() {
        Element root = base.getXml().getRootElement().element("personal_reward");
        if (root == null) return;
        
        for (Element child : (List<Element>) root.elements()) {
            Row row = new Row(child);
            int mojo = row.getCellByName("mojo").getInt();
            List<Reward> rewards = ConfUtil.parseRewardStr(row.getCellByName("personalReward").getString());
            boolean isNew = row.getInt("new", 0) == 1;
            String raffletickets = row.getCellByName("raffletickets").getString();
            PersonalRewardConf conf;
            if (StringUtils.isNotEmpty(raffletickets)) {
                String[] strArr = raffletickets.split(",");
                if (strArr.length != 3) {
                    continue;
                }
                Integer rewardGid = MathUtils.parseInt(strArr[0]);
                int rewardLevel = ConfUtil.getDataLevel(MathUtils.parseInt(strArr[1]));
                Integer rewardCount = MathUtils.parseInt(strArr[2]);
                Reward ticket = new Reward(rewardGid, rewardLevel, rewardCount);
                conf = new PersonalRewardConf(mojo, rewards, ticket, isNew);
            } else {
                conf = new PersonalRewardConf(mojo, rewards, isNew);
            }
            personalRewards.add(conf);
            if (conf.isNew()) {
                newTipsSet.add(conf.getMojo());
            }
            personalRewardScoreMax = Math.max(personalRewardScoreMax, mojo);
        }
    }
    
    
    public class PersonalRewardConf {
        int mojo;
        List<Reward> rewards = Lists.newArrayList();
        Reward ticket;
        boolean isNew;
        
        public PersonalRewardConf() {
        }
        
        public PersonalRewardConf(int mojo, List<Reward> rewards, boolean isNew) {
            this.mojo = mojo;
            this.rewards = rewards;
            this.isNew = isNew;
        }
        
        public PersonalRewardConf(int mojo, List<Reward> rewards, Reward ticket, boolean isNew) {
            this.mojo = mojo;
            this.rewards = rewards;
            this.ticket = ticket;
            this.isNew = isNew;
        }

        public int getMojo() {
            return mojo;
        }

        public List<Reward> getRewards() {
            return rewards;
        }

        public Reward getTicket() {
            return ticket;
        }

        public boolean isNew() {
            return isNew;
        }

        @Override
        public String toString() {
            String ret = "mojo:"+mojo+" rewards:"+rewards.toString();
            if (ticket != null) {
                ret += " ticket:"+ticket.toString();
            }
            return ret;
        }
    }
    
    public class MileStone {
        int id;
        int score;
        double price;
        int off;
        int discount;
        
        public MileStone() {
        }
        
        public MileStone(int id, int score, double price, int off, int discount) {
            this.id = id;
            this.score = score;
            this.price = price;
            this.off = off;
            this.discount = discount;
        }

        public int getId() {
            return id;
        }

        public int getScore() {
            return score;
        }

        public double getPrice() {
            return price;
        }
        
        public int getOff() {
            return off;
        }
        
        public int getDiscount() {
            return discount;
        }
        
        public ViewGroupPurchasingInfo toView() {
            ViewGroupPurchasingInfo view = new ViewGroupPurchasingInfo();
            view.score = score;
            view.price = price;
            view.off = off;
            view.discount = discount;
            return view;
        }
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

        public List<Reward> getRewards() {
            return rewards;
        }

        public int getEndIndex() {
            return endIndex;
        }
    }
    
    public List<PersonalRewardConf> getPersonalRewards() {
        return personalRewards;
    }

    public List<MileStone> getAllianceMileStone() {
        return allianceMileStone;
    }
    
    public int getAllianceMileStoneStage(int score) {
        if (score >= allianceMileStoneScoreMax) {
            return allianceMileStone.size();
        }
        int stage = 1;
        for (int i = 0; i < allianceMileStone.size(); i++) {
            MileStone ms = allianceMileStone.get(i);
            if (score >= ms.getScore()) {
                stage = ms.getId();
            } else {
                break;
            }
        }
        return stage;
    }
    
    public int getServerMileStoneStage(int score) {
        if (score >= serverMileStoneScoreMax) {
            return serverMileStone.size();
        }
        int stage = 1;
        for (int i = 0; i < serverMileStone.size(); i++) {
            MileStone ms = serverMileStone.get(i);
            if (score >= ms.getScore()) {
                stage = ms.getId();
            } else {
                break;
            }
        }
        return stage;
    }

    public List<MileStone> getServerMileStone() {
        return serverMileStone;
    }

    public int getPersonalRewardScoreMax() {
        return personalRewardScoreMax;
    }

    public int getAllianceMileStoneScoreMax() {
        return allianceMileStoneScoreMax;
    }

    public int getServerMileStoneScoreMax() {
        return serverMileStoneScoreMax;
    }

    public List<RankRewardConf> getPersonalRankRewards() {
        return personalRankRewards;
    }

    public List<RankRewardConf> getAllianceRankRewards() {
        return allianceRankRewards;
    }

    public List<RankRewardConf> getServerRankRewards() {
        return serverRankRewards;
    }

    public Map<Integer, Integer> getServerGroupMap() {
        return serverGroupMap;
    }
    
    public Map<Integer, List<Integer>> getGroupMap() {
        return groupMap;
    }

    public int getGroupId() {
        return groupId;
    }

    public int getExchangeRate() {
        return exchangeRate;
    }

    public Map<Integer, Integer> getLotteryCount() {
        return lotteryCount;
    }

    public Map<Integer, List<Reward>> getLotteryRewards() {
        return lotteryRewards;
    }

    public int getAllianceEffectGid() {
        return allianceEffectGid;
    }

    public long getAllianceEffectDuration() {
        return allianceEffectDuration;
    }

    public int getFirstAllianceEffectGid() {
        return firstAllianceEffectGid;
    }

    public long getFirstAllianceEffectDuration() {
        return firstAllianceEffectDuration;
    }

    public int getServerEffectGid() {
        return serverEffectGid;
    }

    public long getServerEffectDuration() {
        return serverEffectDuration;
    }

    public int getFirstServerEffectGid() {
        return firstServerEffectGid;
    }

    public long getFirstServerEffectDuration() {
        return firstServerEffectDuration;
    }

    public int getJoinCityLevel() {
        return joinCityLevel;
    }

    public Set<Integer> getNewAllianceItem() {
        return newAllianceItem;
    }

    public Set<Integer> getNewServerItem() {
        return newServerItem;
    }

    public int getPersonalRankMax() {
        return personalRankMax;
    }

    public int getAllianceRankMax() {
        return allianceRankMax;
    }

    public int getServerRankMax() {
        return serverRankMax;
    }

    public Set<Integer> getNewTipsSet() {
        return newTipsSet;
    }

    public boolean isShowNewTip() {
        return showNewTip;
    }

    public ActivityExhibitionItem toExhibitonItem(long userId) {
        WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
        if (wu.getCityLevel() < getJoinCityLevel()) {
            return null;
        }
        GroupPurchasingAct act = GroupPurchasingDataManager.instance.getActById(this.getBase().getId());
        if (act == null || !act.isActValid()) {
            return null;
        }
        GroupPurchasingActivityConf conf = GroupPurchasingActivityManager.instance.getActById(act.getActId());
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
                item.banner = this.base.getBanner();
                if (act.isInPurchasing()) {
                    GroupPurchasingUserScore score = GroupPurchasingService.instance.findUserScore(act.getActId(), userId);
                    if (score != null && !score.isPopup()) {
                        if (!score.isServerPay()) {
                            item.popup = true;
                        } else {
                            if (score.isAlliancePay()) {
                                item.popup = false;
                            } else {
                                item.popup = score.getAllianceId() > 0;
                            }
                        }
                        score.setPopup(true);
                        GroupPurchasingService.instance.update(score);
                    } else {
                        item.popup = false;
                    }
                }
                ScheduleEventManager.instance
                        .submit(new DeleteActivityViewEvent(userId, act.getActId(), act.getEndTime()));
                return item;
            }
        }
        return null;
    }
    
}
