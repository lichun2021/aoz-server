package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.dom4j.Element;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class BattlePassActivityConf {

    protected ActivityBaseConf base;
    //所有任务列表
    protected List<BattlePassTaskConf> taskConfs;

    //按照gid分类的列表，用于快速查询
    protected Map<Integer, List<BattlePassTaskConf>> taskMap;

    protected List<BattlePassTierRewardConf> tierRewardConfs;

    /**
     * key: id
     */
    protected Map<Integer, BattlePassTierRewardConf> tierRewardMap;

    /**
     * key: tier reward的Level
     * 
     * value: 需要的score
     */
    protected Map<Integer, Integer> tierRewardLevelScoreMap;

    protected int chestKeyGid; //开宝箱的道具gid
    protected int expiredChestKeyGid; //活动过期以后把宝箱替换以后的道具gid

    protected RandomElementFactory<Reward> chestRandomReward;

    /**
     * 购买黄金的价格
     */
    protected int scorePrice;

    /**
     * 购买金牌界面道具展示
     */
    protected List<Reward> specialShowIcon;
    /**
     * 宝箱奖池展示
     */
    protected List<Reward> boxContentShow;
    protected List<Integer> weights;
    
    public final static String expiredMailContent = "3";

    public int theme;
    
    protected int addQueueDay;

    public BattlePassActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        parseBase();
        parseTaskConf(); //不同奖励任务的积分配置
        parseTierRewardConf(); //每一层奖励的配置
        parseChestConf(); //抽奖宝箱的配置
    }

    private void parseBase() {
        Element root = base.getXml().getRootElement().element("base_image");
        Element child = (Element) root.elements().get(0);
        Row row = new Row(child);
        scorePrice = row.getInt("price");
        specialShowIcon = ConfUtil.parseRewardStr(row.getString("specialshow_icon"));
        specialShowIcon = Collections.unmodifiableList(this.specialShowIcon);
        theme = row.getInt("theme",1);
        addQueueDay = row.getInt("add_Queue", 0);
    }

    private void parseChestConf() {
        Element root = base.getXml().getRootElement().element("chest");
        Element child = (Element)root.elements().get(0);
        Row row = new Row(child);
        chestKeyGid = row.getInt("token");
        chestRandomReward = new RandomElementFactory<Reward>();
        this.expiredChestKeyGid = row.getInt("expired", 0);
        weights = new ArrayList<>();
        List<Integer> list = GameUtility.convertStringToList(row.getCellByName("reward").getString().replaceAll(";", ","), Integer.class);
        for (int index = 0; index < list.size(); index += 4) {
            int gid = list.get(index);
            int level = ConfUtil.getDataLevel(list.get(index + 1));
            int count = list.get(index + 2);
            int prob = list.get(index + 3);
            weights.add(prob);
            chestRandomReward.add(new Reward(gid, level, count), prob);
        }
        boxContentShow = ConfUtil.parseRewardStr(row.getString("boxcontent_show"));
        boxContentShow = Collections.unmodifiableList(this.boxContentShow);
    }

    private void parseTaskConf() {
        taskConfs = Lists.newArrayList();
        taskMap = Maps.newTreeMap();
        Element root = base.getXml().getRootElement().element("daily_task");
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);

            BattlePassTaskConf conf = new BattlePassTaskConf();
            conf.id = row.getInt("id");
            conf.daily = row.getInt("type") == 0;
            conf.gid = row.getInt("mission");
            conf.icon = row.getString("iconname");
            conf.target = row.getInt("target");
            conf.score = row.getInt("score");
            taskConfs.add(conf);
            List<BattlePassTaskConf> list = taskMap.get(conf.gid);
            if (list == null) {
                list = Lists.newArrayList();
                taskMap.put(conf.gid, list);
            }
            list.add(conf);
        }
        taskConfs = Collections.unmodifiableList(taskConfs);
        for (Integer gid : taskMap.keySet()) {
            taskMap.put(gid, Collections.unmodifiableList(taskMap.get(gid)));
        }
    }

    public List<BattlePassTaskConf> getTaskConfs() {
        return taskConfs;
    }

    public List<BattlePassTierRewardConf> getTierRewardConfs() {
        return tierRewardConfs;
    }

    public BattlePassTierRewardConf getTierRewardConf(int id) {
        return this.tierRewardMap.get(id);
    }

    public List<BattlePassTaskConf> getTaskConfByType(int gid) {
        return this.taskMap.get(gid);
    }

    public int getScorePrice() {
        return scorePrice;
    }

    public List<Reward> getSpecialShowIcon() {
        return specialShowIcon;
    }
    
    public int getTheme() {
        return theme;
    }

    private void parseTierRewardConf() {
        tierRewardConfs = Lists.newArrayList();
        tierRewardMap = Maps.newTreeMap();
        tierRewardLevelScoreMap = Maps.newTreeMap();
        for (Element child : (List<Element>) base.getXml().getRootElement().element("daily_task_score").elements()) {
            Row row = new Row(child);
            BattlePassTierRewardConf conf = new BattlePassTierRewardConf();
            conf.id = row.getInt("id");
            conf.specialShow = row.getInt("special") != 0;
            conf.score = row.getInt("score");
            conf.battlePass = row.getInt("rank") != 0;
            conf.rewards = ConfUtil.parseRewardStr(row.getString("reward"));
            conf.rewards = Collections.unmodifiableList(conf.rewards);
            conf.level = ConfUtil.getDataLevel(row.getInt("lv"));
            tierRewardConfs.add(conf);
            tierRewardMap.put(conf.getId(), conf);

            Integer oldLevelScore = tierRewardLevelScoreMap.get(conf.level);
            Assertion.isTrue(oldLevelScore == null || oldLevelScore.intValue() == conf.score,
                    "battle pass activity %d , level score not match! level=%d, oldScore=%d, newScore=%d", this.getId(), conf.level, oldLevelScore, conf.score);
            tierRewardLevelScoreMap.put(conf.level, conf.score);
        }
        tierRewardConfs = Collections.unmodifiableList(tierRewardConfs);
        tierRewardMap = Collections.unmodifiableMap(tierRewardMap);
    }

    public int getChestKeyGid() {
        return chestKeyGid;
    }

    public int getExpiredChestKeyGid() {
        return expiredChestKeyGid;
    }

    public Reward getChestRewards() {
        return chestRandomReward.get();
    }

    public List<Reward> getBoxContentShow() {
        return boxContentShow;
    }
    
    public List<Integer> getWeights() {
        return weights;
    }
    
    public Integer getTierRewardLevelScore(int level) {
        return tierRewardLevelScoreMap.get(level);
    }

    public class BattlePassTaskConf {
        protected int id;
        protected boolean daily;
        protected int gid;
        protected String icon;
        protected int target;
        protected int score;

        public int getId() {
            return id;
        }

        public boolean isDaily() {
            return daily;
        }

        public int getGid() {
            return gid;
        }

        public String getIcon() {
            return icon;
        }

        public int getTarget() {
            return target;
        }

        public int getScore() {
            return score;
        }
    }

    public class BattlePassTierRewardConf {
        protected int id;
        protected int score;
        protected boolean specialShow; //特殊显示的标志
        protected boolean battlePass; //是否是购买了battlePass才能获取的宝箱
        protected List<Reward> rewards;
        protected int level;

        public int getId() {
            return id;
        }

        public int getScore() {
            return score;
        }

        public boolean isSpecialShow() {
            return specialShow;
        }

        public boolean isBattlePass() {
            return battlePass;
        }

        public List<Reward> getRewards() {
            return rewards;
        }

        public int getLevel() {
            return level;
        }
    }

    public long getId() {
        return base.getId();
    }

    public boolean isValid() {
        return this.getBase().isValid();
    }

    public boolean isFinished() {
        return Time.nowInt() > this.base.getEndTime();
    }

    public boolean isStarted() {
        return Time.nowInt() > this.base.getBeginTime();
    }

    public ActivityBaseConf getBase() {
        return base;
    }

    public int getAddQueueDay() {
        return addQueueDay;
    }

    public ActivityExhibitionItem toExhibitonItem(UserInfo user) {
        return null;
        //        int cityLevel = CityService.instance.getCityLevel(user.getId());
        //        return cityLevel >= this.openCityLevel ? this.base.toExhibitonItem(user.getLanguage()) : null;
    }
}
