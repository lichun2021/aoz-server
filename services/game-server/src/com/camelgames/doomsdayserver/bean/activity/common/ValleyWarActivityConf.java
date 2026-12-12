package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.*;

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
import com.camelgames.doomsdayserver.service.activity.common.ValleyWarActivityManager;
import com.camelgames.doomsdayserver.valleywar.ValleyWarDataManager;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyAct;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

public class ValleyWarActivityConf {
    protected ActivityBaseConf base;

    private Map<Integer, Integer> pointMap = Maps.newHashMap();
    protected List<RankRewardConf> perRankConfList = Lists.newArrayList(); // 个人排名奖励
    private int personalRankMax;
    protected List<RankRewardConf> alliRankConfList = Lists.newArrayList(); // 联盟排名奖励
    protected List<RankRewardConf> finalsRewardConfList = Lists.newArrayList(); // 决赛奖励

    protected Map<Integer, PreGroup> preGroupMap = Maps.newHashMap();// 小组赛赛程
    protected int groupStageTurns; // 小组赛轮次

    protected Map<Integer, List<Integer>> serverGroupMap = Maps.newHashMap();// 联盟分组
    protected Map<Integer, Integer> serverMap = Maps.newHashMap();// 联盟分组
    
    protected Map<Integer, ValleyWarDonate> donateMap = Maps.newHashMap();
    protected Map<Integer, ValleyWarDonateReward> donateRewardMap = Maps.newHashMap();
    protected List<ValleyWarScore> scoreConfs = Lists.newArrayList();
    
    protected int joinAlliance; // 入盟时间
    protected int topN; // 王国前N名进入初赛池子
    protected int groupSize; // 初赛分组
    protected int spyNeed; // 侦查花费道具个数
    protected int peopleMax; // 参与人数上限
    protected int cityLevel; // 参与城堡等级
    protected int alliSize; // 总联盟数
    protected int preTopN; // 小组赛前N名晋级
    protected int showHours; // 上线展示期
    protected int groupHours; // 小组赛每轮时长
    protected int finalsHours; // 决赛每轮时长
    protected int resultHours; // 决赛结算/结果展示
    protected int spyCount; // 每个玩家可侦察次数

    public ValleyWarActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        this.initConstantMap();
        this.initPointConf();
        this.parsePersonalRankConf();
        this.parseAllianceRankConf();
        this.parsePreGroupConf();
        this.parseFinalsRewardConf();
        this.parseServerGroupConf();
        this.parseDonateConf();
        this.parseDonatePointsConf();
        this.parseScoreConf();
    }
    
    public class ValleyWarScore {
        protected int point;
        protected List<Reward> rewards = Lists.newArrayList();
        
        public int getPoint() {
            return point;
        }
        
        public List<Reward> getRewards() {
            return rewards;
        }
        
        public ValleyWarScore() {
        }
        
        public ValleyWarScore(int point) {
            this.point = point;
        }
    }
    
    public class ValleyWarDonate {
        protected int number;
        protected int gid;
        protected int donateNumber;
        protected int donateLimit;
        protected int points;
        
        public int getNumber() {
            return number;
        }
        public int getGid() {
            return gid;
        }
        public int getDonateNumber() {
            return donateNumber;
        }
        public int getDonateLimit() {
            return donateLimit;
        }
        public int getPoints() {
            return points;
        }
    }
    
    public class ValleyWarDonateReward {
        protected int phase;
        protected int points;
        protected List<Reward> rewards = Lists.newArrayList();
        
        public int getPhase() {
            return phase;
        }
        public int getPoints() {
            return points;
        }
        public List<Reward> getRewards() {
            return Collections.unmodifiableList(rewards);
        }
        
    }
    
    private void parseDonateConf() {
        Element root = base.getXml().getRootElement().element("donate");
        if (root == null) {
            return;
        }
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            ValleyWarDonate item = new ValleyWarDonate();
            item.number = row.getCellByName("number").getInt();
            item.gid = row.getCellByName("item").getInt();
            item.donateNumber = row.getCellByName("donate_number").getInt();
            item.donateLimit = row.getCellByName("donate_limit").getInt();
            item.points = row.getCellByName("points").getInt();
            donateMap.put(item.gid, item);
        }
    }
    
    private void parseDonatePointsConf() {
        Element root = base.getXml().getRootElement().element("points");
        if (root == null) {
            return;
        }
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            ValleyWarDonateReward item = new ValleyWarDonateReward();
            item.phase = row.getCellByName("phase").getInt();
            item.points = row.getCellByName("points").getInt();
            item.rewards = ConfUtil.parseRewardStr(row.getCellByName("reward").getString());
            donateRewardMap.put(item.phase, item);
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
            ValleyWarScore item = new ValleyWarScore();
            item.point = row.getCellByName("phase_reward_points").getInt();
            item.rewards = ConfUtil.parseRewardStr(row.getCellByName("phase_reward").getString());
            scoreConfs.add(item);
        }
        scoreConfs.sort(new Comparator<ValleyWarScore>() {
            @Override
            public int compare(ValleyWarScore o1, ValleyWarScore o2) {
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
            String s = row.getCellByName("topN").getString();
            if (Strings.isNullOrEmpty(s) || s.equals("0"))
                return;
            topN = row.getCellByName("topN").getInt(4);
            groupSize = row.getCellByName("groupSize").getInt(8);
            spyNeed = row.getCellByName("spyNeed").getInt(100);
            joinAlliance = (int) (row.getCellByName("joinAlliance").getInt(4) * Time.Day / 1000);
            peopleMax = row.getCellByName("peopleMax").getInt(60);
            cityLevel = ConfUtil.getDataLevel(row.getCellByName("cityLevel").getInt(25));
            alliSize = row.getCellByName("alliSize").getInt(200);
            spyCount = row.getCellByName("spyCount").getInt(1);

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
        Map<Integer, Integer> map = Maps.newHashMap();
        List<Element> childElements = root.elements();
        int index = 1;
        for(int i= 0;i<7;i++) {
        	for (Element child : childElements) {
                ValleyWarPointConf conf = new ValleyWarPointConf();
                conf.init(new Row(child));
                map.put(index, conf.getPoint());
                index ++;
            }
        }
        
        this.pointMap = map;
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
        }
    }

    private void parseFinalsRewardConf() {
        Element root = base.getXml().getRootElement().element("finals_reward");
        for (Element child : (List<Element>) root.elements()) {
            Row row = new Row(child);
            String indStr = row.getCellByName("ind").getString();
            String[] inds = indStr.split(",");

            List<Reward> reward = ConfUtil.parseRewardStr(row.getCellByName("reward").getString());
            List<Reward> masterReward = ConfUtil.parseRewardStr(row.getCellByName("masterReward").getString());
            List<Reward> rewardOther = ConfUtil.parseRewardStr(row.getCellByName("rewardother").getString());
            int honorBuildingreward = row.getCellByName("honor_buildingreward").getInt();
            int alliancePopularity = row.getCellByName("alliance_popularity").getInt(0);
            RankRewardConf rconf = new RankRewardConf(Integer.parseInt(inds[0]), Integer.parseInt(inds[1]), reward,
                    masterReward, rewardOther, honorBuildingreward,alliancePopularity);
            this.finalsRewardConfList.add(rconf);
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
            groupStageTurns = conf.getPre().size();
        }
        this.preGroupMap = map;
    }

    public class ValleyWarPointConf {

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

    public class RankRewardConf {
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

    public class PreGroup {

        protected int index;
        protected List<List<Integer>> pre = Lists.newArrayList();

        public void init(Row row) {
            this.index = row.getCellByName("index").getInt();
            for (int i = 1; i <= 9; i++) {
                String preStr = row.getCellByName("pre" + i).getString();
                if (Strings.isNullOrEmpty(preStr)) {
                    break;
                }
                List<Integer> list = GameUtility.convertStringToList(preStr, Integer.class);
                pre.add(list);
            }
        }

        public int getIndex() {
            return index;
        }

        public List<List<Integer>> getPre() {
            return pre;
        }
    }

    public ActivityExhibitionItem toExhibitonItem(long userId) {
        WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
        if (wu == null || !wu.isLocalUser() || !wu.hasAlliance()) {
            return null;
        }
        ValleyAct act = ValleyWarDataManager.instance.getActById(this.getId());
        if (act == null || !act.isActValid()) {
            return null;
        }
        ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(act.getActId());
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
                item.valleyWarStatus = act.getActStatus().id();
                item.banner = this.base.getBanner();
                item.actEndTime = act.getEndviewTime() / Time.Second;
                ScheduleEventManager.instance
                        .submit(new DeleteActivityViewEvent(userId, act.getActId(), act.getEndviewTime()));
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

    public Map<Integer, Integer> getPointMap() {
        return pointMap;
    }

    public int getJoinAlliance() {
        return joinAlliance;
    }

    public int getTopN() {
        return topN;
    }

    public int getGroupSize() {
        return groupSize;
    }

    public int getSpyNeed() {
        return spyNeed;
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

    public Map<Integer, PreGroup> getPreGroupMap() {
        return preGroupMap;
    }

    public int getAlliSize() {
        return alliSize;
    }

    public int getSpyCount() {
        return spyCount;
    }
    
    public int getGroupStageTurns() {
        return groupStageTurns;
    }
    
    public List<ActivityRankReward> getPerRankRewars() {
        List<ActivityRankReward> retList = new ArrayList<ActivityRankReward>();
        for (RankRewardConf rConf : perRankConfList) {
            ActivityRankReward views = new ActivityRankReward();
            views = rConf.toMessage();
            retList.add(views);
        }
        return retList;
    }

    public List<ActivityRankReward> getAlliRankRewars() {
        List<ActivityRankReward> retList = new ArrayList<ActivityRankReward>();
        for (RankRewardConf rConf : alliRankConfList) {
            ActivityRankReward views = new ActivityRankReward();
            views = rConf.toMessage();
            retList.add(views);
        }
        return retList;
    }
    
    public List<ActivityRankReward> getFinalsReward() {
        List<ActivityRankReward> retList = new ArrayList<ActivityRankReward>();
        for (RankRewardConf rConf : finalsRewardConfList) {
            ActivityRankReward views = new ActivityRankReward();
            views = rConf.toMessage();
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
    
    public List<RankRewardConf> getFinalsRewardConfList() {
        return finalsRewardConfList;
    }
    
    public Map<Integer, ValleyWarDonate> getValleyWarDonateConf() {
        return donateMap;
    }
    
    public Map<Integer, ValleyWarDonateReward> getValleyWarDonateRewardConf() {
        return donateRewardMap;
    }
    
    public int getPersonalRankMax() {
        return personalRankMax;
    }
    
    public List<ValleyWarScore> getScoreConfs() {
        return scoreConfs;
    }
}
