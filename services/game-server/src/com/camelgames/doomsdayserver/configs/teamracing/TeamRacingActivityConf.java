package com.camelgames.doomsdayserver.configs.teamracing;

import java.util.*;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.teamracing.TeamRacingActivityState;
import com.camelgames.doomsdayserver.bean.activity.teamracing.UserTeamRacingMotor;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.*;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.teamracing.TeamRacingActivityManager;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.service.teamracing.TeamRacingService;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

/**
 * @ClassName TeamRacingActivityConf
 * @BelongPackage com.camelgames.doomsdayserver.configs.teamracing
 * @Description: 组队竞赛活动配置类
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2021/6/15
 * @Version V1.1.0
 */
public class TeamRacingActivityConf extends CommonActivityConf {


    public static final String top10TitleId = "120";
    public static final String top10ContentId = "121";

    private int groupId;//本服的分组ID
    private int defaultGroupId = 0;//默认的分组Id
    private int cityLevelLimit;

    protected int fightTimesLimit;//挑战次数/日
    protected int teamMemberNum;//队伍人数
    protected int dailyGoldNum;//每天最大黄金抽奖数
    protected float oilRatio;//油量参数
    protected float speedRatio;//速度参数

    protected int matchSeconds;//队伍可以自由组的时间长度,单位:秒
    protected int fightSeconds;//竞赛时间长度,单位:秒
    protected int showSeconds;//展示时间长度,单位:秒
    protected int createTeamMojo;//创建队伍钻石
    protected List<Integer> tickerTimes;//组队剩余时间多少的时候，跑马灯提示
    protected List<Integer> crits;//暴击概率，1表示不暴击，2表示2倍暴击，其他数字为权重
    protected int expGid;//改装道具Gid
    protected int expCnt;//改装道具经验/个
    protected int teamExpSecNum;//单个道具获取的时间长度
    protected int teamExpCntLimit;//队伍挂机积累上限
    protected int applyTeamNum;//申请加入队伍的数目
    protected int autoRunCost;// 自动跑酷消耗金币
    protected float oilCost;//每秒油耗
    protected float speedRate;//赛车速度

    protected long hangUpTime = 3600 * Time.Second; // 队伍中挂机每小时可获得宠物口粮个数(时间,单位秒)
    protected int hangUpCnt; // 队伍中挂机每小时可获得宠物口粮个数(数量)
    protected int hangUpMax;// 队伍挂机积累上限
    protected int maxMotorConfLvl;//当前配置中的最大车辆等级
    protected int personRankMinScore;//个人积分上要求最小分值


    private int execClearCrossServerId;//执行清理跨服排行数据的服务器Id
    private RandomElementFactory<BoxRewardWeight> randomElementFactory;

    List<TeamRacingRankRewardConf> teamRewardConfs = Lists.newArrayList();
    List<UserScoreRankRewardConf> userScoreRankRewardConfs = Lists.newArrayList();
    private final Map<Integer, Integer> serverGroupMap = Maps.newHashMap();
    protected Map<Integer, TeamRacingRandomConf> randomConfMap = Maps.newHashMap();
    protected Map<Integer, TeamRacingColorConf> colorConfs = Maps.newLinkedHashMap();
    protected Map<Integer, TeamRacingStoreConf> storeConfs = Maps.newHashMap();
    protected TreeMap<Integer, TeamRacingLvRewardConf> levelRewardConfs = Maps.newTreeMap();
    protected Map<Integer, TeamRacingCatchConf> catchConfs = Maps.newHashMap();
    protected List<TeamRacingJumpConf> jumpConf = Lists.newArrayList();
    protected Map<Integer, TeamRacingMonsterConf> monsterConfMap = Maps.newHashMap();
    protected Map<String, TeamRacingCarSkillConf> carSkillMap = Maps.newHashMap();
    protected List<TeamRacingLevelParamConf> levelParamConfs = Lists.newArrayList();
    protected Map<String, Float> stageParamMap = Maps.newHashMap();
    protected Map<Integer, TeamRacingCarLvlConf> carLvlParamMap = Maps.newHashMap();
    protected Map<Integer, TeamRacingCarLvlScoreConf> carLvlScoreParamMap = Maps.newHashMap();

    protected TreeMap<Integer, List<Reward>> teamScoreRewardConfs = Maps.newTreeMap();

    protected TreeMap<Integer, List<Integer>> colorConfIdsMap = Maps.newTreeMap();
    protected List<String> mustTrapMotorConf = Lists.newArrayList();
    int minSuperConfId;
    protected String[] curGroupServerIds;

    protected int initialSpeed;
    protected int maxSpeed;
    protected int tryDayTimes;
    protected int userMaxScoreRankRewardNum;
    protected int teamScoreRankNum;

    private final RandomElementFactory<Integer> superRandFac = new RandomElementFactory<>();


    public TeamRacingActivityConf() {
    }

    public TeamRacingActivityConf(ActivityBaseConf conf) {
        if (conf.getEndTime() < Time.nowInt()) {
            LoggerService.debug("team racing act :{} is out of date, load out mem, begin:{}, end:{}", conf.getId(), conf.getBeginTime(), conf.getEndTime());
        } else {
            LoggerService.debug("team racing act :{} is in prgross,begin:{}, end:{}, will load.", conf.getId(), conf.getBeginTime(), conf.getEndTime());
        }
        this.base = conf;
        this.init();
    }


    @Override
    public void init() {
        parseActConstants();
        parseTeamRacingGroupIdConf();
        parseTeamRacingRankConf();
        parseTeamRacingCatchConf();
        parseTeamRacingRandomConf();
        parseTeamRacingLevelConf();
        parseTeamRacingColorConf();
        parseTeamRacingLevelRewardConf();
        //parseTeamRacingStoreConf();
        parseTeamRacingJumpConf();
        parseTeamRacingMonsterConf();
        parseTeamRacingSkillConf();

        parseTeamRacingLevelParamConf();

        parseTeamRacingScoreRewardConf();

        parseTeamRacingLevelScoreConf();

        parseUserTeamRacingRankConf();

        setClearCrossServerId();

        TeamRacingActivityState actState = TeamRacingService.instance.getActivityState(this.base.getId());

        if (actState == null) {
            /*//还原活动数据库的数据情况
            TeamRacingService.instance.clearDataOfLocal();
            TeamRacingService.instance.clearDataOfCross(execClearCrossServerId);*/

            //创建state数据
            TeamRacingActivityManager.instance.createActivityState(this.base.getId(), this.base.getBeginTime(), this.getGroupId(),
                    this.getMatchSeconds(), this.getFightSeconds(), this.getShowSeconds());
        }
        TeamRacingActivityManager.instance.setCurActivityState(actState);
    }

    private void setClearCrossServerId() {
        execClearCrossServerId = TeamRacingActivityManager.instance.queryExecSercerId(this.getId());
        LoggerService.debug("team racing init exec server id :{}, actId:{}", execClearCrossServerId, this.getId());
    }

    private void parseActConstants() {
        Element root = base.getXml().getRootElement().element("base_image");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            cityLevelLimit = ConfUtil.getDataLevel(row.getCellByName("cityLevel").getInt(8));
            fightTimesLimit = row.getCellByName("timesLimit").getInt(5);
            teamMemberNum = row.getCellByName("teamNum").getInt(5);
            dailyGoldNum = row.getCellByName("dailyGoldNum").getInt(20);
            applyTeamNum = row.getCellByName("applyTeamNum").getInt(5);
            oilRatio = row.getCellByName("oilRatio").getFloat(1.5f);
            speedRatio = row.getCellByName("speedRatio").getFloat(0.5f);
            matchSeconds = row.getCellByName("matchSeconds").getInt(259200);
            showSeconds = 86400;
            createTeamMojo = row.getCellByName("createTeamMojo").getInt(2000);
            tickerTimes = GameUtility.convertStringToList(row.getCellByName("tickerTime").getString("").replace(";", ","), Integer.class);
            crits = GameUtility.convertStringToList(row.getCellByName("crit").getString("").replace(";", ","), Integer.class);
            expGid = row.getCellByName("expGid").getInt(2);
            expCnt = row.getCellByName("expCnt").getInt(2000);
            teamExpSecNum = row.getCellByName("teamExpCnt").getInt(1200);
            teamExpCntLimit = row.getCellByName("teamExpCntLimit").getInt(600 * 1000);

            autoRunCost = row.getCellByName("autoRunCost").getInt(50);

            hangUpTime = row.getCellByName("hangUpTime").getInt(3600) * Time.Second;
            hangUpCnt = row.getCellByName("hangUpCnt").getInt(3);
            hangUpMax = row.getCellByName("hangUpMax").getInt(100);

            fightSeconds = (this.base.getEndTime() - this.base.getBeginTime()) - matchSeconds;


            String boxReward = row.getString("boxReward");

            oilCost = row.getFloat("oilCost");

            speedRate = row.getFloat("speedRate");
            initialSpeed = row.getInt("initialSpeed");
            maxSpeed = row.getInt("maxSpeed");
            tryDayTimes = row.getInt("tryDayTimes");
            personRankMinScore = row.getInt("personRankMinScore");

            String[] boxRewards = StringUtils.split(boxReward, ";");
            randomElementFactory = new RandomElementFactory<>();
            for (String str : boxRewards) {
                List<Integer> datas = GameUtility.convertStringToList(str, Integer.class);
                BoxRewardWeight weight = new BoxRewardWeight();
                weight.setRewardGid(datas.get(0));
                weight.setRewardLevel(ConfUtil.getDataLevel(datas.get(1)));
                weight.setRewardNum(datas.get(2));
                weight.setWeight(datas.get(3));
                randomElementFactory.add(weight, weight.getWeight());
            }


            if (fightSeconds <= 0) {
                LoggerService.error("team racing :No fight seconds left:{}", fightSeconds);
                throw new IllegalArgumentException();
            }
        }
    }

    private void parseTeamRacingGroupIdConf() {
        Element root = base.getXml().getRootElement().element("race_car_group");
        if (root == null) return;

        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        for (Element element : childElements) {
            Row row = new Row(element);
            int groupId = row.getCellByName("groupId").getInt();
            String[] serverIds = row.getCellByName("servers").getString().split(",");
            for (String s : serverIds) {
                int serverId = Integer.parseInt(s);
                serverGroupMap.put(serverId, groupId);
                if (serverId == ConstantConfig.server_id) {
                    this.groupId = groupId;
                    curGroupServerIds = serverIds;
                    LoggerService.debug("team racing sid = {} group id ={}, curGroupServerIds = {}, param returned.", ConstantConfig.server_id, groupId, curGroupServerIds);
                    return;
                } else {
                    if (defaultGroupId < groupId) {
                        defaultGroupId = groupId;
                        //设置最后的server的分组来使用
                        curGroupServerIds = serverIds;
                    }
                }

            }
        }

        if (this.groupId == 0) {
            LoggerService.debug("team racing sid = {} group id ={}, curGroupServerIds = {}, default group = {}.", ConstantConfig.server_id, groupId, curGroupServerIds, defaultGroupId);
            throw new IllegalArgumentException("There is no server act chooed, need check config.");
        }


    }

    private void parseTeamRacingRankConf() {
        Element root = base.getXml().getRootElement().element("race_car_reward");
        if (root == null)
            return;
        List<TeamRacingRankRewardConf> confs = Lists.newArrayList();
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            TeamRacingRankRewardConf conf = new TeamRacingRankRewardConf(row);
            confs.add(conf);
            if(teamScoreRankNum < conf.getMaxRank()){
                teamScoreRankNum = conf.getMaxRank();
            }
        }
        this.teamRewardConfs = confs;
        LoggerService.debug("team racing load teamScoreRankNum :{}", teamScoreRankNum);
    }

    private void parseTeamRacingCatchConf() {
        Element root = base.getXml().getRootElement().element("race_car_random");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            TeamRacingCatchConf conf = new TeamRacingCatchConf();
            conf.init(row);
            this.catchConfs.put(conf.getTrapType(), conf);
            if (conf.getTrapType() == 3) {
                mustTrapMotorConf.add(String.valueOf(conf.getDropShardLimit()));
                int poolSize = conf.getDropShardLimitPool().size();
                List<String> strs = Lists.newArrayList();
                for (int i = 0; i < poolSize; i += 2) {
                    strs.add(String.valueOf(conf.getDropShardLimitPool().get(i)));
                }
                mustTrapMotorConf.add(String.join(",", strs));

                int poolsSize = conf.getDropShardLimitPools().size();
                for (int i = 0; i < poolsSize; i += 2) {
                    List<Integer> cnts = conf.getDropShardLimitPools().get(i);
                    List<Integer> list = conf.getDropShardLimitPools().get(i + 1);

                    mustTrapMotorConf.add(String.valueOf(cnts.get(0)));
                    int tmpPoolSize = list.size();
                    List<String> tmpStrs = Lists.newArrayList();
                    for (int j = 0; j < tmpPoolSize; j += 2) {
                        tmpStrs.add(String.valueOf(list.get(j)));
                    }
                    mustTrapMotorConf.add(String.join(",", tmpStrs));
                }
            }
        }
    }

    private void parseTeamRacingRandomConf() {
        Element root = base.getXml().getRootElement().element("race_car_random");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            TeamRacingRandomConf conf = new TeamRacingRandomConf();
            conf.init(row);
            this.randomConfMap.put(conf.getTrapType(), conf);
        }
    }

    private void parseTeamRacingLevelConf() {
        Element root = base.getXml().getRootElement().element("race_car_level");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            TeamRacingCarLvlConf conf = new TeamRacingCarLvlConf();
            conf.init(row);
            if (conf.getLvl() > maxMotorConfLvl) {
                maxMotorConfLvl = conf.getLvl();
            }
            this.carLvlParamMap.put(conf.getLvl(), conf);
        }
    }

    private void parseTeamRacingLevelScoreConf() {
        Element root = base.getXml().getRootElement().element("race_car_level_score");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            TeamRacingCarLvlScoreConf conf = new TeamRacingCarLvlScoreConf();
            conf.init(row);
            this.carLvlScoreParamMap.put(conf.getLvl(), conf);
        }
    }

    private void parseTeamRacingColorConf() {
        Element root = base.getXml().getRootElement().element("race_car_color");
        if (root == null)
            return;

        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            TeamRacingColorConf conf = new TeamRacingColorConf();
            conf.init(row);
            this.colorConfs.put(conf.getConfId(), conf);
            List<Integer> confIds = colorConfIdsMap.get(conf.getColor());
            if (confIds == null) {
                confIds = Lists.newArrayList();
                confIds.add(conf.getConfId());
                colorConfIdsMap.put(conf.getColor(), confIds);
            } else {
                confIds.add(conf.getConfId());
            }
        }

        List<Integer> confIds = colorConfIdsMap.get(3);
        Collections.sort(confIds);
        minSuperConfId = confIds.get(0);

        for (Integer confId : colorConfIdsMap.get(2)) {
            superRandFac.add(confId, 100);
        }

    }

    public RandomElementFactory<Integer> getSuperRandFac() {
        return superRandFac;
    }

    private void parseTeamRacingStoreConf() {
        Element root = base.getXml().getRootElement().element("race_car_store");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            TeamRacingStoreConf conf = new TeamRacingStoreConf();
            conf.init(row);
            this.storeConfs.put(conf.getBuyIdx(), conf);
        }
    }

    private void parseTeamRacingLevelRewardConf() {
        Element root = base.getXml().getRootElement().element("race_car_levelReward");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        childElements.stream().forEach((child) -> {
            Row row = new Row(child);
            TeamRacingLvRewardConf conf = new TeamRacingLvRewardConf();
            conf.init(row);
            this.levelRewardConfs.put(conf.getLv(), conf);
        });
    }

    private void parseTeamRacingJumpConf() {
        Element root = base.getXml().getRootElement().element("jump_conf");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            TeamRacingJumpConf conf = new TeamRacingJumpConf();
            conf.init(row);
            this.jumpConf.add(conf);
        }
    }

    private void parseTeamRacingMonsterConf() {
        Element root = base.getXml().getRootElement().element("race_car_monster");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            TeamRacingMonsterConf conf = new TeamRacingMonsterConf();
            conf.init(row);
            this.monsterConfMap.put(conf.gid, conf);
        }
    }

    private void parseTeamRacingSkillConf() {
        Element root = base.getXml().getRootElement().element("race_car_skill");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            TeamRacingCarSkillConf conf = new TeamRacingCarSkillConf();
            conf.init(row);
            this.carSkillMap.put(String.format("%s-%s", conf.getGid(), conf.getLevel()), conf);
        }
    }

    private void parseTeamRacingLevelParamConf() {
        Element root = base.getXml().getRootElement().element("race_car_stageRate");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            TeamRacingLevelParamConf conf = new TeamRacingLevelParamConf();
            conf.init(row);
            this.levelParamConfs.add(conf);
            this.stageParamMap.put(conf.name, conf.getValue());
        }
    }


    private void parseTeamRacingScoreRewardConf() {
        Element root = base.getXml().getRootElement().element("race_car_teamReward");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            int ts = ConfUtil.getDataLevel(row.getCellByName("teamScore").getInt());
            List<Reward> rwds = ConfUtil.parseRewardStr(row.getCellByName("reward").getString(""));
            this.teamScoreRewardConfs.put(ts, rwds);
        }
    }

    private void parseUserTeamRacingRankConf() {
        Element root = base.getXml().getRootElement().element("race_car_reward_person");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            UserScoreRankRewardConf conf = new UserScoreRankRewardConf(row);
            userScoreRankRewardConfs.add(conf);
            if(conf.getMaxRank() > userMaxScoreRankRewardNum){
                userMaxScoreRankRewardNum = conf.getMaxRank();
            }
        }
        LoggerService.debug("team racing load userMaxScoreRankRewardNum :{}", userMaxScoreRankRewardNum);
    }

    public ActivityBaseConf getBase() {
        return this.base;
    }

    public long getId() {
        return this.base.getId();
    }

    public int getFightTimesLimit() {
        return fightTimesLimit;
    }

    public int getTeamMemberNum() {
        return teamMemberNum;
    }

    public int getDailyGoldNum() {
        return dailyGoldNum;
    }

    public float getOilRatio() {
        return oilRatio;
    }

    public float getSpeedRatio() {
        return speedRatio;
    }

    public int getShowSeconds() {
        return showSeconds;
    }

    public int getMatchSeconds() {
        return matchSeconds;
    }

    public int getCreateTeamMojo() {
        return createTeamMojo;
    }

    public List<Integer> getTickerTimes() {
        return tickerTimes;
    }

    public List<Integer> getCrits() {
        return crits;
    }

    public int getExpGid() {
        return expGid;
    }

    public int getExpCnt() {
        return expCnt;
    }

    public int getTeamExpCntLimit() {
        return teamExpCntLimit;
    }

    public Map<Integer, TeamRacingRandomConf> getRandomConfMap() {
        return randomConfMap;
    }

    public Map<Integer, TeamRacingColorConf> getColorConfs() {
        return colorConfs;
    }

    public Map<Integer, TeamRacingStoreConf> getStoreConfs() {
        return storeConfs;
    }

    public Map<Integer, TeamRacingLvRewardConf> getLevelRewardConfs() {
        return levelRewardConfs;
    }

    public List<TeamRacingJumpConf> getJumpConf() {
        return jumpConf;
    }

    public int getGroupId() {
        return groupId;
    }


    public int getFightSeconds() {
        return fightSeconds;
    }


    public List<TeamRacingRankRewardConf> getTeamRewardConfs() {
        return teamRewardConfs;
    }

    public Map<Integer, Integer> getServerGroupMap() {
        return serverGroupMap;
    }

    public int getApplyTeamNum() {
        return applyTeamNum;
    }

    public int getAutoRunCost() {
        return autoRunCost;
    }

    public int getTeamExpSecNum() {
        return teamExpSecNum;
    }

    public long getHangUpTime() {
        return hangUpTime;
    }

    public int getHangUpCnt() {
        return hangUpCnt;
    }

    public int getHangUpMax() {
        return hangUpMax;
    }

    public float getOilCost() {
        return oilCost;
    }

    public float getSpeedRate() {
        return speedRate;
    }

    public Map<Integer, TeamRacingMonsterConf> getMonsterConfMap() {
        return monsterConfMap;
    }

    public RandomElementFactory<BoxRewardWeight> getRandomElementFactory() {
        return randomElementFactory;
    }

    public int getExecClearCrossServerId() {
        return execClearCrossServerId;
    }

    public Map<Integer, TeamRacingCatchConf> getCatchConfs() {
        return catchConfs;
    }

    public List<String> getJumpIds(int day, GameEnums.GameLanguage lang) {
        List<String> list = Lists.newArrayList();
        for (TeamRacingJumpConf conf : this.jumpConf) {
            if (conf.isIftrue() && (conf.getDay() == 0 || conf.getDay() == day)) {
                list.add(conf.getId());
                list.add(conf.getItemType());
                list.add(conf.getJump());
                list.add(this.base.getContent3(conf.getId(), lang));
            }
        }
        return list;
    }

    public void changeMotor(UserTeamRacingMotor motor) {
        TeamRacingCarLvlConf levelConf = this.getLevelConf(motor.getLevel());
        TeamRacingColorConf colorConf = this.getColorConf(motor.getConfId());

        motor.setGid(levelConf.getGid());
        motor.setLevel(levelConf.getLvl());
        motor.setColor(colorConf.getColor());
        motor.setOil(this.getOil(motor.getConfId(), motor.getLevel()));
        motor.setSpeed(this.getSpeed(motor.getConfId(), motor.getLevel()));
        motor.setGrowOil(colorConf.getGrowOil());
        motor.setGrowSpeed(colorConf.getGrowSpeed());
    }

    public TeamRacingCarLvlConf getLevelConf(int level) {
        return this.carLvlParamMap.get(level);
    }

    public TeamRacingColorConf getColorConf(int confId) {
        return this.colorConfs.get(confId);
    }

    public Map<Integer, TeamRacingCarLvlScoreConf> getCarLvlScoreParamMap() {
        return carLvlScoreParamMap;
    }

    public TreeMap<Integer, List<Reward>> getTeamScoreRewardConfs() {
        return teamScoreRewardConfs;
    }

    public int getOil(int confId, int level) {
        TeamRacingColorConf color = this.getColorConf(confId);
      /*  LoggerService.debug("team racing motor param oil :color.getOil()={}, level={}, color.getGrowOil()={}, this.getOilRatio()={}, color.getOil() + (level " +
                        "+ 1) * color.getGrowOil() * this.getOilRatio()={},(int) Math.ceil(color.getOil() + (level + 1) * color.getGrowOil() * this" +
                        ".getOilRatio()={} ", color.getOil(), level,
                color.getGrowOil(), this.getOilRatio(), color.getOil() + (level + 1) * color.getGrowOil() * this.getOilRatio(),
                (int) Math.ceil(color.getOil() + (level + 1) * color.getGrowOil() * this.getOilRatio()));*/
        int targetLv = level + 1;
        if (targetLv < 46) {
            return (int) Math.ceil(color.getOil() + (level + 1) * color.getGrowOil() * this.getOilRatio());
        } else if (targetLv >= 46 && targetLv < 51) {
            return (int) Math.ceil(color.getOil() + 45 * color.getGrowOil() * this.getOilRatio() + (targetLv - 45) * color.getGrowOil() * this.getOilRatio() * 2);
        } else {
            //Oil=Oil+  45*growOil*oilRatio+  5*growOil*oilRatio*2+  (Lv-50)*growOil*oilRatio*3
            return (int) Math.ceil(color.getOil() + 45 * color.getGrowOil() * this.getOilRatio() + 5 * color.getGrowOil() * this.getOilRatio() * 2
                    + (targetLv - 50) * color.getGrowOil() * getOilRatio() * 3);
        }
        //return (int) Math.ceil(color.getOil() + (level + 1) * color.getGrowOil() * this.getOilRatio());
    }

    public int getSpeed(int confId, int level) {
        TeamRacingColorConf color = this.getColorConf(confId);
        /*LoggerService.debug("team racing motor param speed :color.getSpeed()={}, level={}, color.getGrowSpeed()={}, " +
                        "this.getOilRatio()={}, color.getSpeed() + (level + 1) * color.getGrowSpeed() * this.getSpeedRatio()={}," +
                        "(int) Math.ceil(color.getSpeed() + (level + 1) * color.getGrowSpeed() * this.getSpeedRatio())={} ", color.getSpeed(), level,
                color.getGrowSpeed(), this.getOilRatio(), color.getSpeed() + (level + 1) * color.getGrowSpeed() * this.getSpeedRatio(),
                (int) Math.ceil(color.getSpeed() + (level + 1) * color.getGrowSpeed() * this.getSpeedRatio()));*/
        return (int) Math.ceil(color.getSpeed() + (level + 1) * color.getGrowSpeed() * this.getSpeedRatio());
    }

    public int getExpItemNum(long userId) {
        return ItemService.instance.getItemCount(userId, this.expGid, 0);
    }

    public List<ViewMotorLevelConf> getLevelViews() {
        List<ViewMotorLevelConf> list = Lists.newArrayList();
        for (TeamRacingCarLvlConf l : this.carLvlParamMap.values()) {
            ViewMotorLevelConf v = new ViewMotorLevelConf();
            v.gid = l.getGid();
            v.level = l.getLvl();
            v.costItem = l.getCostItem();
            v.scale = l.getScale();
            v.skillLevels = l.getSkillLevels();
            list.add(v);
        }
        return list;
    }

    public List<ViewMotorColorConf> getColorViews() {
        List<ViewMotorColorConf> list = Lists.newArrayList();
        for (TeamRacingColorConf l : this.colorConfs.values()) {
            ViewMotorColorConf v = new ViewMotorColorConf();
            v.confId = l.getConfId();
            v.gid = l.getGid();
            v.color = l.getColor();
            v.retItem = l.getRetItem() == null ? 0 : l.getRetItem().getCount();
            v.oil = l.getOil();
            v.speed = l.getSpeed();
            v.growHP = l.getGrowOil();
            v.growSpeed = l.getGrowSpeed();
            v.skillIds = l.getSkillIds();
            list.add(v);
        }
        return list;
    }

    public int getMaxColor() {
        Set<Integer> colors = Sets.newHashSet();
        for (TeamRacingColorConf conf : this.colorConfs.values()) {
            colors.add(conf.getColor());
        }
        return GameUtility.max(colors);
    }

    public List<ViewMonsterConf> getMonsterViews() {
        List<ViewMonsterConf> list = Lists.newArrayList();
        for (TeamRacingMonsterConf l : this.monsterConfMap.values()) {
            ViewMonsterConf v = new ViewMonsterConf();
            v.type = l.getType();
            v.gid = l.getGid();
            v.moveSpeed = l.getMoveSpeed();
            v.resName = l.getResName();
            v.score = l.getScore();
            v.speedBuff = l.getSpeedBuff();
            v.reward = l.getReward();
            list.add(v);
        }
        return list;
    }

    public List<ViewSkillConf> getSkillConfViews() {
        List<ViewSkillConf> list = Lists.newArrayList();
        for (TeamRacingCarSkillConf l : this.carSkillMap.values()) {
            ViewSkillConf v = new ViewSkillConf();
            v.gid = l.getGid();
            v.level = l.getLevel();

            v.value1 = l.getValue1();
            v.value2 = l.getValue2();
            v.value3 = l.getValue3();
            v.value4 = l.getValue4();
            list.add(v);
        }
        return list;
    }

    public List<ViewLevelParamConf> getLevelParamConfViews() {
        List<ViewLevelParamConf> list = Lists.newArrayList();
        for (TeamRacingLevelParamConf c : this.levelParamConfs) {
            ViewLevelParamConf v = new ViewLevelParamConf();
            v.type = c.getType();
            v.name = c.getName();
            v.value = c.getValue();
            list.add(v);
        }
        return list;
    }

    public int getInitialSpeed() {
        return initialSpeed;
    }

    public int getMaxSpeed() {
        return maxSpeed;
    }

    public TreeMap<Integer, List<Integer>> getColorConfIdsMap() {
        return colorConfIdsMap;
    }

    public int getMinSuperConfId() {
        return minSuperConfId;
    }

    public int getCityLevelLimit() {
        return cityLevelLimit;
    }

    public List<String> getMustTrapMotorConf() {
        return mustTrapMotorConf;
    }

    public int getTryDayTimes() {
        return tryDayTimes;
    }

    public Map<String, Float> getStageParamMap() {
        return stageParamMap;
    }

    public Map<Integer, TeamRacingCarLvlConf> getCarLvlParamMap() {
        return carLvlParamMap;
    }

    public Map<String, TeamRacingCarSkillConf> getCarSkillMap() {
        return carSkillMap;
    }

    public int getMaxMotorConfLvl() {
        return maxMotorConfLvl;
    }

    public String[] getCurGroupServerIds() {
        return curGroupServerIds;
    }

    public int getPersonRankMinScore() {
        return personRankMinScore;
    }

    public List<UserScoreRankRewardConf> getUserScoreRankRewardConfs() {
        return userScoreRankRewardConfs;
    }

    public int getUserMaxScoreRankRewardNum(){
        return userMaxScoreRankRewardNum;
    }

    public int getTeamScoreRankNum(){
        return teamScoreRankNum;
    }
}
