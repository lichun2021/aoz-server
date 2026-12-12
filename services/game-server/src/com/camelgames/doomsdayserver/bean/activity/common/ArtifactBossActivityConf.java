package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import org.dom4j.Element;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ArtifactBossActivityConf {

    protected ActivityBaseConf base;
    protected int maxFightNum = 20;
    protected int maxRallyNum = 5;
    protected int stamina = 20;
    protected int maxCommonCount = 100;
    //protected int maxSeniorCount = 100;
    protected float maxCommonRate = 1.0f;
    //protected float maxSeniorRate = 1.0f;
    protected int showDays = 3;
    protected List<ArtifactBossStageRewardConf> stageRewardList = Lists.newArrayList();
    protected List<ArtifactBossKillRewardConf> killRewardList = Lists.newArrayList();
    protected List<ArtifactBossKillConditionConf> killConditionList = Lists.newArrayList();
    protected List<ArtifactBossPoolConf> poolList = Lists.newArrayList();
    protected int eventDay = 3; //星期几开始
    protected int lastHour = 24; //持续的小时数

    public ArtifactBossActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        parseConstants();
        parseStageRewardConf();
        parseKillRewardConf();
        parseKillConditionConf();
        parsePoolConf();
    }

    private void parseStageRewardConf() {
        Element root = base.getXml().getRootElement().element("stage_reward");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            ArtifactBossStageRewardConf conf = new ArtifactBossStageRewardConf();
            conf.init(row);
            stageRewardList.add(conf);
        }
    }

    private void parseKillRewardConf() {
        Element root = base.getXml().getRootElement().element("kill_reward");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            ArtifactBossKillRewardConf conf = new ArtifactBossKillRewardConf();
            conf.init(row);
            killRewardList.add(conf);
        }
    }

    private void parseKillConditionConf() {
        Element root = base.getXml().getRootElement().element("kill_condition");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            ArtifactBossKillConditionConf conf = new ArtifactBossKillConditionConf();
            conf.init(row);
            killConditionList.add(conf);
        }
    }

    private void parsePoolConf() {
        Element root = base.getXml().getRootElement().element("pool");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            ArtifactBossPoolConf conf = new ArtifactBossPoolConf();
            conf.init(row);
            poolList.add(conf);
        }
    }

    private void parseConstants() {
        Element root = base.getXml().getRootElement().element("base_image");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            String s = row.getCellByName("maxRallyNum").getString();
            if (Strings.isNullOrEmpty(s))
                return;
            maxRallyNum = row.getCellByName("maxRallyNum").getInt();
            maxFightNum = row.getCellByName("maxFightNum").getInt();
            stamina = row.getCellByName("stamina").getInt(1);
            maxCommonCount = row.getCellByName("maxCommonCount").getInt(100);
            maxCommonRate = row.getCellByName("maxCommonRate").getFloat(1.0f);
            showDays = row.getCellByName("showDays").getInt(3);
            eventDay = row.getCellByName("event_time").getInt(3);
            lastHour = row.getCellByName("last_time").getInt(24);
        }
    }

    public class ArtifactBossStageRewardConf {
        int fightCount;
        List<Reward> rewards = Lists.newArrayList();

        public void init(Row row) {
            fightCount = row.getCellByName("fightCount").getInt();
            rewards = ConfUtil.parseRewardStr(row.getCellByName("rewards").getString());
        }

        public int getFightCount() {
            return fightCount;
        }

        public List<Reward> getRewards() {
            return rewards;
        }

    }

    public class ArtifactBossPoolConf {

        int minDiff;
        int maxDiff;
        int zoneID;
        List<Integer> monsterGids = Lists.newArrayList();
        List<Integer> monsterLvl = Lists.newArrayList();
        int monsterCount;

        public void init(Row row) {
            minDiff = row.getCellByName("minDiff").getInt();
            maxDiff = row.getCellByName("maxDiff").getInt();
            zoneID = row.getCellByName("zoneID").getInt();
            monsterGids = GameUtility.convertStringToList(row.getCellByName("monsterGids").getString(), Integer.class);
            monsterLvl = GameUtility.convertStringToList(row.getCellByName("monsterLvl").getString().replace(";", ","), Integer.class);
            monsterCount = row.getCellByName("monsterCount").getInt();
        }

        public int getMinDiff() {
            return minDiff;
        }

        public int getMaxDiff() {
            return maxDiff;
        }

        public int getZoneID() {
            return zoneID;
        }

        public List<Integer> getMonsterGids() {
            return monsterGids;
        }

        public List<Integer> getMonsterLvl() {
            return monsterLvl;
        }

        public int getMonsterCount() {
            return monsterCount;
        }

        public int rdmBossLvl() {
            RandomElementFactory<Integer> fac = new RandomElementFactory<Integer>();
            for (int idx = 0; idx < monsterLvl.size(); idx += 2) {
                fac.add(ConfUtil.getDataLevel(monsterLvl.get(idx)), monsterLvl.get(idx + 1));
            }
            return fac.get();
        }

        public RandomElementFactory<Integer> createBossLevelRandomFactory(Map<Long, Integer> killCountMap) {
            int fixTotalWeight = 0;
            int killTotal = 0;
            for (int idx = 0; idx < monsterLvl.size(); idx += 2) {
                int level = ConfUtil.getDataLevel(monsterLvl.get(idx));
                int weight = monsterLvl.get(idx + 1);
                fixTotalWeight += weight;
                if (killCountMap.containsKey((long) level)) {
                    killTotal += killCountMap.get((long) level);
                }
            }

            RandomElementFactory<Integer> fac = new RandomElementFactory<Integer>();
            for (int idx = 0; idx < monsterLvl.size(); idx += 2) {
                int level = ConfUtil.getDataLevel(monsterLvl.get(idx));
                int weight = monsterLvl.get(idx + 1);
                int newWeight = weight;
                if (killCountMap.containsKey((long) level)) {
                    int killCount = killCountMap.get((long)level);
                    newWeight += killCount * 1.0f / killTotal * fixTotalWeight;
                }
                fac.add(level, newWeight);
            }
            return fac;
        }

        public List<Integer> getBossLvls() {
            List<Integer> list = Lists.newArrayList();
            for (int idx = 0; idx < monsterLvl.size(); idx += 2) {
                list.add(ConfUtil.getDataLevel(monsterLvl.get(idx)));
            }
            return list;
        }

    }

    public class ArtifactBossKillRewardConf {

        int gid;
        int lvl;
        List<Reward> userReward = Lists.newArrayList();
        List<Integer> randomReward = Lists.newArrayList();

        public void init(Row row) {
            gid = row.getCellByName("gid").getInt();
            lvl = ConfUtil.getDataLevel(row.getCellByName("lvl").getInt());
            userReward = ConfUtil.parseRewardStr(row.getCellByName("userReward").getString());
            randomReward = GameUtility.convertStringToList(row.getCellByName("randomReward").getString("").replaceAll(";", ","), Integer.class);
        }

        public int getGid() {
            return gid;
        }

        public int getLvl() {
            return lvl;
        }

        public List<Reward> getUserReward() {
            return userReward;
        }

        public Reward getRandomReward(float commonRate) {
            RandomElementFactory<Reward> fac = new RandomElementFactory<Reward>();
            for (int idx = 0; idx < this.randomReward.size(); idx += 4) {
                int gid = this.randomReward.get(idx + 0);
                int prob = this.randomReward.get(idx + 3);
                if (gid == GlobalType.itemMaterialCard1.id()) {
                    prob = (int) (prob * commonRate);
                }
                if (prob > 0) {
                    fac.add(new Reward(gid, ConfUtil.getDataLevel(this.randomReward.get(idx + 1)), this.randomReward.get(idx + 2)), prob);
                }
            }
            return fac.isEmpty() ? null : fac.get();
        }
    }

    public class ArtifactBossKillConditionConf {

        int troopNum;
        int minDamage;
        int maxDamage;
        int rewardCount;

        public void init(Row row) {
            troopNum = row.getCellByName("troopNum").getInt();
            minDamage = row.getCellByName("minDamage").getInt();
            maxDamage = row.getCellByName("maxDamage").getInt();
            rewardCount = row.getCellByName("rewardCount").getInt();
        }

        public int getTroopNum() {
            return troopNum;
        }

        public int getMinDamage() {
            return minDamage;
        }

        public int getMaxDamage() {
            return maxDamage;
        }

        public int getRewardCount() {
            return rewardCount;
        }

    }

    public long getId() {
        return this.base.getId();
    }

    public boolean isFinished() {
        return Time.nowInt() > this.base.getEndTime();
    }

    public boolean isStarted() {
        return Time.nowInt() > this.base.getBeginTime();
    }

    public ActivityBaseConf getBase() {
        return this.base;
    }

    public int getMaxFightNum() {
        return maxFightNum;
    }

    public int getMaxRallyNum() {
        return maxRallyNum;
    }

    public int getStamina() {
        return stamina;
    }

    private float getCommonRate(int commonCount) {
        return commonCount >= this.maxCommonCount ? this.maxCommonRate : 1.0f;
    }

    public List<ArtifactBossStageRewardConf> getStageRewardList() {
        return stageRewardList;
    }

    public List<ArtifactBossKillRewardConf> getKillRewardList() {
        return killRewardList;
    }

    public List<ArtifactBossKillConditionConf> getKillConditionList() {
        return killConditionList;
    }

    public List<ArtifactBossPoolConf> getPoolList() {
        return poolList;
    }

    public ArtifactBossPoolConf getArtifactBossPoolConf(int diff, int zoneId) {
        for (ArtifactBossPoolConf conf : this.poolList) {
            if (conf.getMinDiff() <= diff && diff <= conf.getMaxDiff() && conf.getZoneID() == zoneId) {
                return conf;
            }
        }
        return null;
    }

    public List<Integer> getArtifactBossPoolLvls(int diff) {
        Set<Integer> lvls = Sets.newHashSet();
        for (ArtifactBossPoolConf conf : this.poolList) {
            if (conf.getMinDiff() <= diff && diff <= conf.getMaxDiff()) {
                lvls.addAll(conf.getBossLvls());
            }
        }
        List<Integer> ret = Lists.newArrayList(lvls);
        Collections.sort(ret, new Comparator<Integer>() {
            @Override
            public int compare(Integer arg0, Integer arg1) {
                return Integer.compare(arg0, arg1);
            }
        });
        return ret;
    }

    public List<Integer> randomMonsterGids(int openMonsterLevel) {
        List<Integer> gids = Lists.newArrayList();
        Set<Integer> sets = Sets.newHashSet();
        for (ArtifactBossPoolConf poolConf : this.poolList) {
            if (poolConf.getMinDiff() <= openMonsterLevel && openMonsterLevel <= poolConf.getMaxDiff()) {
                sets.addAll(poolConf.getMonsterGids());
            }
        }
        for (int idx = 0; idx <= 10; idx++) {
            List<Integer> tempGids = Lists.newArrayList(sets);
            Collections.shuffle(tempGids);
            gids.addAll(tempGids);
        }
        return gids.subList(0, 7);
    }

    public ArtifactBossKillRewardConf getKillBossConf(int gid, int lvl) {
        for (ArtifactBossKillRewardConf conf : this.killRewardList) {
            if (gid == conf.getGid() && lvl == conf.getLvl()) {
                return conf;
            }
        }
        return null;
    }

    public List<Reward> getUserKillRewards(int gid, int lvl, int troopNum, long damagePercent, int commonCount, int seniorCount) {
        int num = 0;
        for (ArtifactBossKillConditionConf conf : this.killConditionList) {
            if (conf.getTroopNum() == troopNum && conf.getMinDamage() <= damagePercent && damagePercent <= conf.getMaxDamage()) {
                num += conf.getRewardCount();
            }
        }
        List<Reward> ret = Lists.newArrayList();
        if (num == 0) {
            return ret;
        }
        for (ArtifactBossKillRewardConf conf : this.killRewardList) {
            if (conf.getGid() == gid && conf.getLvl() == lvl) {
                // 固定奖励部分
                ret = conf.getUserReward();
                ret = RewardUtil.multiRewards(ret, num);
                // 随机奖励部分
                for (int randomRewardCnt = 0; randomRewardCnt < num; randomRewardCnt++) {
                    Reward rwd = conf.getRandomReward(getCommonRate(commonCount));
                    if (rwd != null) {
                        ret.add(rwd);
                    }
                }
            }
        }
        ret = RewardUtil.combine(ret);
        return ret;
    }

    // public List<Reward> getAlliKillRewards(int gid, int lvl) {
    // for (ArtifactBossKillRewardConf conf : this.killRewardList) {
    // if (conf.getGid() == gid && conf.getLvl() == lvl) {
    // return conf.getAlliReward();
    // }
    // }
    // return null;
    // }

    public ActivityExhibitionItem toExhibitonItem(GameLanguage language, long startTime, long endTime) {
        long openTime = ActivityConfManager.instance.getServerLoopOpenTime() * Time.Second;
        if (openTime == 0 || openTime + Time.Day * this.getShowDays() > Time.nowLong()) {
            return null;
        }
        if (this.base.isExhibition(language)) {
            String desc = this.base.getDesc(language);
            String title = this.base.getTitle(language);
            ActivityExhibitionItem item = new ActivityExhibitionItem();
            item.background = this.base.getBackGround();
            item.icon = this.base.getIcon();
            item.id = this.getId();
            item.desc = desc;
            item.title = title;
            item.type = ActivityType.ArtifactBoss.id();
            item.artifactBossStatus = 2;
            item.startTime = startTime / Time.Second;
            item.endTime = endTime / Time.Second;
            return item;
        } else {
            return null;
        }
    }

    public int getShowDays() {
        return showDays;
    }

    public int getEventDay() {
        return eventDay;
    }

    public int getLastHour() {
        return lastHour;
    }

    public long getStartTime(long weekStartTime) {
        return weekStartTime + (eventDay - 1) * Time.Day;
    }

    public long getEndTime(long weekStartTime) {
        return weekStartTime + (eventDay - 1) * Time.Hour;
    }

}
