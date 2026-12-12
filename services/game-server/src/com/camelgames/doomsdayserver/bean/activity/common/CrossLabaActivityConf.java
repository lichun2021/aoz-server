package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.ActivityStatus;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.crosslaba.CrossLabaDataManager;
import com.camelgames.doomsdayserver.crosslaba.bean.CrossLabaActInfo;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class CrossLabaActivityConf {

    protected ActivityBaseConf base;
    Random random = new Random();
    public static final int max_reward_count = 5;
    public static final int special_reward_gid = 201326709; //超级大奖的gid
    public static final int special_reward_view_count = 2; //在玩家没有抽奖之前展示的超级大奖的数量
    private static final String PROBABILITY_TEXT = "4"; // 概率公示文本所在行id=4
    private int initMojo = 10000; // 初始奖池mojo数量
    private int showRewardMaxCount;// 初始显示奖励数量
    private int dayPlayMaxCount;// 每天最大次数
    private int payMojo;// 单次抽奖消耗，mojo
    private int gid;// 单次消耗道具
    private int payCount;// 单次消耗抽奖券
    private float rate;// mojo进入奖池比例
    private int openLevel;// 开放等级
    private int resetMojo = 0;
    private List<CrossLabaConf> labaList = new ArrayList<CrossLabaConf>();
    private Map<Integer, CrossLabaConf> labaMap = new HashMap<Integer, CrossLabaConf>();
    private int[] weightAdd;
    // 宝石大奖占奖池比率
    private int gemRewardRate = 0;
    private Map<Long, CrossLabaGroupConf> groupMap = Maps.newHashMap();
    private int labaType = 0; // 0:表示老的跨服拉霸(100钻石+道具),1:表示新的跨服拉霸(10000钻石)
    
    public CrossLabaActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        init();
        initGroup();
        Assertion.isTrue(this.isOldType() || this.isNewType(), "act {} is laba, conf error", this.getId());
        if (this.isOldType()) {
            Assertion.isTrue(this.getGid() >= 0, "act %d is old laba, conf error, gid:%d", this.getId(), this.getGid());
            Assertion.isTrue(this.getPayCount() >= 0, "act %d is old laba, conf error, getPayCount:%d", this.getId(), this.getPayCount());
        } else if (this.isNewType()) {
            Assertion.isTrue(this.getGid() == 0, "act %d is new laba, conf error, gid:%d", this.getId(), this.getGid());
            Assertion.isTrue(this.getPayCount() == 0, "act %d is new laba, conf error, getPayCount:%d", this.getId(), this.getPayCount());
        }
    }

    public void init() {
        Element root = base.getXml().getRootElement().element("param");
        Element paramElement = (Element) root.elements().get(0);
        Row row = new Row(paramElement);
        initMojo = row.getCellByName("initMojo").getInt();
        showRewardMaxCount = row.getCellByName("showRewardMaxCount").getInt();
        dayPlayMaxCount = row.getCellByName("dayPlayMaxCount").getInt();
        payMojo = row.getCellByName("payMojo").getInt();
        gid = row.getCellByName("gid").getInt();
        payCount = row.getCellByName("payCount").getInt();
        rate = row.getCellByName("rate").getFloat();
        openLevel = ConfUtil.getDataLevel(row.getCellByName("openLevel").getInt());
        resetMojo = row.getCellByName("resetMojo").getInt(0);
        labaType = row.getCellByName("labaType").getInt(0);
        root = base.getXml().getRootElement().element("reward");
        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        List<CrossLabaConf> nList = new ArrayList<CrossLabaConf>();
        for (Element child : childElements) {
            Row nrow = new Row(child);
            CrossLabaConf conf = new CrossLabaConf();
            conf.init(nrow);
            nList.add(conf);

            labaMap.put(conf.getId(), conf);
            if (conf.getGid() == GlobalType.labaGemAward.getId()) {
                gemRewardRate = conf.getCount();
                String weightAddStr = nrow.getCellByName("weightAdd").getString();
                String[] weightAddArray = weightAddStr.split(",");
                weightAdd = new int[] { Integer.parseInt(weightAddArray[0]), Integer.parseInt(weightAddArray[1]) };
            }
        }
        this.labaList = nList;
    }

    private void initGroup() {
        Element root = base.getXml().getRootElement().element("match_groups");
        if (root == null) {
            return;
        }
        Map<Long, CrossLabaGroupConf> map = Maps.newHashMap();
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row nrow = new Row(child);
            CrossLabaGroupConf conf = new CrossLabaGroupConf();
            conf.init(nrow);
            map.put(conf.getGroupId(), conf);
        }
        this.groupMap = map;
    }

    public class CrossLabaGroupConf {

        private long groupId;
        private int battleServerId;
        private List<Integer> serverIds = Lists.newArrayList();

        public void init(Row row) {
            this.groupId = row.getCellByName("groupId").getLong();
            this.battleServerId = row.getCellByName("battleServerId").getInt();
            this.serverIds = GameUtility.convertStringToList(row.getCellByName("serverIds").getString(), Integer.class);
        }

        public long getGroupId() {
            return groupId;
        }

        public int getBattleServerId() {
            return battleServerId;
        }

        public List<Integer> getServerIds() {
            return serverIds;
        }

    }

    public class CrossLabaConf {

        private int id;
        private int gid;
        private int count;
        private int level;
        private int weight;
        private List<int[]> rate;
        private int totalRate = 0;

        public void init(Row row) {
            this.id = row.getCellByName("id").getInt();
            this.gid = row.getCellByName("gid").getInt();
            this.count = row.getCellByName("count").getInt();
            this.level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
            this.weight = row.getCellByName("weight").getInt();
            String[] ratestr = row.getCellByName("rate").getString().split(";");
            List<int[]> rateArr = new ArrayList<int[]>();
            for (String str : ratestr) {
                if (StringUtils.isNotEmpty(str)) {
                    String[] dr = str.split(",");
                    rateArr.add(new int[] { Integer.parseInt(dr[0]), Integer.parseInt(dr[1]) });
                    totalRate = totalRate + Integer.parseInt(dr[1]);
                }
            }
            this.rate = rateArr;
        }

        public int getId() {
            return id;
        }

        public int getGid() {
            return gid;
        }

        public int getCount() {
            return count;
        }

        public int getLevel() {
            return level;
        }

        public int getWeight() {
            return weight;
        }

        public List<int[]> getRate() {
            return rate;
        }

        public int getRandomCount() {
            int pr = new Random().nextInt(totalRate);
            int value = 0;
            for (int[] weight : rate) {
                value = value + weight[1];
                if (pr < value) {
                    return weight[0];
                }
            }
            return 0;

        }

        public Reward getReward() {
            return new Reward(this.gid, this.level, this.count);
        }

    }

    public int getInitMojo() {
        return initMojo;
    }

    public int getShowRewardMaxCount() {
        return showRewardMaxCount;
    }

    public int getDayPlayMaxCount() {
        return dayPlayMaxCount;
    }

    public int getPayMojo() {
        return payMojo;
    }

    public int getGid() {
        return gid;
    }

    public int getPayCount() {
        return payCount;
    }

    public float getRate() {
        return rate;
    }

    public int getOpenLevel() {
        return openLevel;
    }

    public List<CrossLabaConf> getLabaList() {
        return labaList;
    }

    public CrossLabaConf getLabaConf(int rewardId) {
        return labaMap.get(rewardId);
    }

    public long getId() {
        return base.getId();
    }

    public boolean timeIsInActivity(int time) {
        if (base.getBeginTime() <= time && time <= base.getEndTime()) {
            return true;
        }
        return false;
    }

    public int getGemRewardRate() {
        return gemRewardRate;
    }

    public int[] getWeightAdd() {
        return weightAdd;
    }

    public boolean isStarted() {
        return Time.nowInt() > base.getBeginTime();
    }

    public boolean isFinished() {
        return Time.nowInt() > base.getEndTime();
    }

    public int getResetMojo() {
        return resetMojo;
    }

    public int getLabaType() {
        return labaType;
    }
    
    public ActivityBaseConf getBase() {
        return base;
    }
    
    public String getProbShow(GameLanguage language) {
        return base.getl10nText(PROBABILITY_TEXT, language);
    }
    
    public ActivityExhibitionItem toExhibitonItem(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user == null || !user.isLocalUser()) {
            return null;
        }
        CrossLabaActInfo info = CrossLabaDataManager.instance.findCrossLabaActInfo(this.base.getId());
        if (info == null) {
            return null;
        }
        if (this.isStarted() && !this.isFinished() && this.base.isEnable() && this.base.getStatus() == ActivityStatus.Valid) {
            if (!StringUtils.isEmpty(this.base.getIcon()) && !StringUtils.isEmpty(this.base.getTitle(user.getLanguage())) && !StringUtils.isEmpty(this.base.getDesc(user.getLanguage()))) {
                ActivityExhibitionItem item = new ActivityExhibitionItem();
                item.background = this.base.getBackGround();
                item.icon = this.base.getIcon();
                item.id = this.base.getId();
                item.startTime = this.base.getBeginTime();
                item.endTime = this.base.getEndTime();
                item.desc = this.base.getDesc(user.getLanguage());
                item.title = this.base.getTitle(user.getLanguage());
                item.type = ActivityType.Laba.id();
                item.labaType = this.labaType;
                return item;
            }
        }
        return null;
    }

    public Map<Long, CrossLabaGroupConf> getGroupMap() {
        return groupMap;
    }

    /**
     * 老的跨服拉霸(100钻石+道具)
     */
    public boolean isOldType() {
        return this.labaType == 0;
    }

    /**
     * 新的跨服拉霸(10000钻石)
     */
    public boolean isNewType() {
        return this.labaType == 1;
    }

}
