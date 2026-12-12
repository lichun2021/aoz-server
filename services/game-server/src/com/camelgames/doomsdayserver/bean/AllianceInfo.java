package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.AlliTaskType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

@CacheAnnotation(prefix = "ai")
public class AllianceInfo extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -1365494393629896471L;

    public static final long NO_ALLIANCE = 0;
    public static final String EntryTableName = "alliance";
    public static final long NoCustomFlag = 0;
    public static final int NoCustomFlagEffect = 0;
    public static final int DefaultFlagEffect = 1;

    private long id;
    private String name;
    private String shortName;
    private GameLanguage language;
    private String announcement;
    private String flag;
    private String flagBuffIcon;//联盟声望获取的buff 可让玩家设置联盟旗帜 color,iconBox
	private boolean needVerify;
    private int score;
    private int createTime;
    private int taxFood;
    private int taxOil;
    private int taxRareEarth;
    private int taxIron;
    private int taxMojo;// 金币
    private long customFlag = NoCustomFlag;
    private int customFlagEffect = NoCustomFlagEffect;
    private int changeRelationTimes;
    private long lastChangeRelationTime;
    private boolean raidOpen;// 联盟副本是否开启
    private long raidLastOpenTime; // 联盟副本上次开启时间
    private long raidLastFinishTime;// 联盟副本上次结束时间
    private int raidTimes;// 联盟副本本周开启次数
    private Set<Integer> raidPassIds = Sets.newHashSet();
    private boolean needApprove = false; // 头像是否需要审核
    private long uploadUser = UserInfo.ADMIN_USER;
    private long minPower;
    private int minUserLevel;
    private int minCityLevel;
    private long approveFlag = NoCustomFlag;
    private long lastTerritoryRewardTime;
    private int recommendTech;
    private int recommendSkill;

    // 联盟目标
    private int taskScoreNum;
    private boolean taskScoreReward;
    private int taskCityNum;
    private boolean taskCityReward;
    private int taskKillZombieNum;
    private boolean taskKillZombieReward;
    int fromServerId = ConstantConfig.server_id;
    private int alliMissionRefreshTime;
    private boolean alliMissionOpen;
    private int treasureUseCount;
    private int treasureUseTime;
    private long guaranteeTime;
    
    private int initStageTask;//是否初始化了联盟阶段任务

    // 为了限制先上线玩家插满旗帜抢地盘，在合服后的5天内（全局变量表）全部采取CD限制，每插一个旗帜都有2小时（全局变量表）的CD
    private long flagInitTime;
    private long flagNextTime;
    
    private int announcementNextTime;
    
    private int dailyCreateGroupChatCount = 0;
    private int lastCreateGroupChatTime = 0;
    
    private long lastPopularityMonthRewardTime;
    // 联盟专属月度声望
    @Deprecated
    private int monthPopularity;
    // 联盟专属年度声望
    @Deprecated
	private int yearPopularity;
    private int superCarnivalSeizeHallAttackClock;
    
    transient Object[] oldColumnValue;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = GameUtility.eraseEmojis(name);
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.name = rs.getString("name");
        this.shortName = rs.getString("short_name");
        this.language = IdEnum.get(GameLanguage.class, rs.getInt("language"));
        this.announcement = rs.getString("announce");
        this.score = rs.getInt("score");
        this.needVerify = rs.getBoolean("need_verify");
        this.createTime = rs.getInt("create_time");
        this.flag = rs.getString("flag");
        this.flagBuffIcon = rs.getString("flag_buff_icon");
        this.taxFood = rs.getInt("tax_food");
        this.taxOil = rs.getInt("tax_oil");
        this.taxRareEarth = rs.getInt("tax_rare_earth");
        this.taxIron = rs.getInt("tax_iron");
        this.taxMojo = rs.getInt("tax_mojo");
        this.customFlag = rs.getLong("custom_flag");
        this.customFlagEffect = rs.getInt("custom_flag_effect");
        this.changeRelationTimes = rs.getInt("change_relation_times");
        this.lastChangeRelationTime = rs.getLong("last_change_relation_time");
        this.raidOpen = rs.getBoolean("raid_open");
        this.raidLastOpenTime = rs.getLong("raid_last_open_time");
        this.raidLastFinishTime = rs.getLong("raid_last_finish_time");
        this.raidTimes = rs.getInt("raid_times");
        this.raidPassIds = Sets.newHashSet(GameUtility.convertStringToList(rs.getString("raid_pass_ids"), Integer.class));
        this.needApprove = rs.getBoolean("need_approve");
        this.uploadUser = rs.getLong("upload_user");
        this.minPower = rs.getLong("min_power");
        this.minUserLevel = rs.getInt("min_user_level");
        this.minCityLevel = rs.getInt("min_city_level");
        this.approveFlag = rs.getLong("approve_flag");
        this.lastTerritoryRewardTime = rs.getLong("last_territory_reward_time");
        this.recommendTech = rs.getInt("recommend_tech");
        this.recommendSkill = rs.getInt("recommend_skill");

        this.taskScoreNum = rs.getInt("task_score_num");
        this.taskScoreReward = rs.getBoolean("task_score_reward");
        this.taskCityNum = rs.getInt("task_city_num");
        this.taskCityReward = rs.getBoolean("task_city_reward");
        this.taskKillZombieNum = rs.getInt("task_flag_num");
        this.taskKillZombieReward = rs.getBoolean("task_flag_reward");
        this.alliMissionRefreshTime = rs.getInt("alli_mission_refresh_time");
        this.alliMissionOpen = rs.getBoolean("alli_mission_open");
        this.treasureUseCount = rs.getInt("treasure_use_count");
        this.treasureUseTime = rs.getInt("treasure_use_time");
        this.guaranteeTime = rs.getLong("guarantee_time");
        this.initStageTask = rs.getInt("init_stage_task");
        this.flagInitTime = rs.getLong("flag_init_time");
        this.flagNextTime = rs.getLong("flag_next_time");
        this.announcementNextTime = rs.getInt("ant");
        
        this.dailyCreateGroupChatCount = rs.getInt("daily_create_group_chat_count");
        this.lastCreateGroupChatTime = rs.getInt("last_create_group_chat_time");
        this.lastPopularityMonthRewardTime = rs.getLong("last_popularity_month_reward_time");
        this.monthPopularity = rs.getInt("month_popularity");
        this.yearPopularity = rs.getInt("year_popularity");
        this.superCarnivalSeizeHallAttackClock = rs.getInt("super_carnival_seize_hall_attack_clock");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "name", "short_name", "language", "announce", "score", "need_verify", "create_time", "flag", "flag_buff_icon","tax_food", "tax_oil",
                "tax_rare_earth", "tax_iron", "tax_mojo",
                "custom_flag", "custom_flag_effect", "change_relation_times", "last_change_relation_time", "raid_open", "raid_last_open_time", "raid_last_finish_time", "raid_times", "raid_pass_ids",
                "need_approve", "upload_user", "min_power", "min_user_level", "min_city_level", "approve_flag", "last_territory_reward_time", "recommend_tech", "recommend_skill", "task_score_num",
                "task_score_reward", "task_city_num", "task_city_reward", "task_flag_num", "task_flag_reward", "alli_mission_refresh_time", "alli_mission_open", "treasure_use_count",
                "treasure_use_time", "guarantee_time", "init_stage_task", "flag_init_time", "flag_next_time","ant", 
                "daily_create_group_chat_count", "last_create_group_chat_time","last_popularity_month_reward_time", "month_popularity","year_popularity","super_carnival_seize_hall_attack_clock" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, name, shortName, language.id(), announcement, score, needVerify, createTime, this.flag,this.flagBuffIcon, this.taxFood, this.taxOil, this.taxRareEarth, this.taxIron, this.taxMojo,
                this.customFlag, this.customFlagEffect, this.changeRelationTimes, this.lastChangeRelationTime, this.raidOpen, this.raidLastOpenTime, this.raidLastFinishTime, this.raidTimes,
                GameUtility.convertListToString(this.raidPassIds), this.needApprove, this.uploadUser, this.minPower, this.minUserLevel, this.minCityLevel, this.approveFlag,
                this.lastTerritoryRewardTime, this.recommendTech, this.recommendSkill, taskScoreNum, taskScoreReward, taskCityNum, taskCityReward, taskKillZombieNum, taskKillZombieReward, alliMissionRefreshTime,
                alliMissionOpen, treasureUseCount, treasureUseTime, this.guaranteeTime, this.initStageTask, flagInitTime, flagNextTime,this.announcementNextTime,
                dailyCreateGroupChatCount, lastCreateGroupChatTime, lastPopularityMonthRewardTime,monthPopularity,yearPopularity,superCarnivalSeizeHallAttackClock};
    }

	@Override
    public Object[] getOldColumnValue() {
        return oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] { "score", "tax_food", "tax_oil", "tax_rare_earth", "tax_iron", "tax_mojo" };
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { id };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public String getShortName() {
        return shortName;
    }

    public void setShortName(String shortName) {
        this.shortName = GameUtility.eraseEmojis(shortName);
    }

    public GameLanguage getLanguage() {
        return language;
    }

    public void setLanguage(GameLanguage language) {
        this.language = language;
    }

    public String getAnnouncement() {
        return GameUtility.decodeStr(this.announcement);
    }

    public void setAnnouncement(String announcement) {
        this.announcement = GameUtility.encodeStr(announcement);
    }

    public boolean isNeedVerify() {
        return needVerify;
    }

    public void setNeedVerify(boolean needVerify) {
        this.needVerify = needVerify;
    }

    public int getScore() {
        return score;
    }

    public long getScoreLong() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public int getCreateTime() {
        return createTime;
    }

    public void setCreateTime(int createTime) {
        this.createTime = createTime;
    }

    public String getFlag() {
        return flag;
    }

    public void setFlag(String flag) {
        this.flag = flag;
    }
    
    public String getFlagBuffIcon() {
		return flagBuffIcon;
	}

	public void setFlagBuffIcon(String flagBuffIcon) {
		this.flagBuffIcon = flagBuffIcon;
	}

    public int getTaxFood() {
        return taxFood;
    }

    public void setTaxFood(int taxFood) {
        this.taxFood = taxFood;
    }

    public int getTaxOil() {
        return taxOil;
    }

    public void setTaxOil(int taxOil) {
        this.taxOil = taxOil;
    }

    public int getTaxRareEarth() {
        return taxRareEarth;
    }

    public void setTaxRareEarth(int taxRareEarth) {
        this.taxRareEarth = taxRareEarth;
    }

    public int getTaxIron() {
        return taxIron;
    }

    public void setTaxIron(int taxIron) {
        this.taxIron = taxIron;
    }

    public int getTaxMojo() {
        return taxMojo;
    }

    public void setTaxMojo(int taxMojo) {
        this.taxMojo = taxMojo;
    }

    public void clearTaxByGid(int gid) {
        if (GlobalType.mojo.id() == gid || GlobalType.freeMojo.id() == gid) {
            this.taxMojo = 0;
        } else if (GlobalType.food.id() == gid) {
            this.taxFood = 0;
        } else if (GlobalType.oil.id() == gid) {
            this.taxOil = 0;
        } else if (GlobalType.rareEarth.id() == gid) {
            this.taxRareEarth = 0;
        } else if (GlobalType.iron.id() == gid) {
            this.taxIron = 0;
        } else
            throw RPCExceptions.unknow();
    }

    public int getTaxByGid(int gid) {
        if (GlobalType.mojo.id() == gid || GlobalType.freeMojo.id() == gid) {
            return this.taxMojo;
        } else if (GlobalType.food.id() == gid) {
            return this.taxFood;
        } else if (GlobalType.oil.id() == gid) {
            return this.taxOil;
        } else if (GlobalType.rareEarth.id() == gid) {
            return this.taxRareEarth;
        } else if (GlobalType.iron.id() == gid) {
            return this.taxIron;
        } else
            throw RPCExceptions.unknow();
    }

    public void setTaxByGidCount(int gid, int count) {
        if (GlobalType.mojo.id() == gid || GlobalType.freeMojo.id() == gid) {
            this.taxMojo += count;
        } else if (GlobalType.food.id() == gid) {
            this.taxFood += count;
        } else if (GlobalType.oil.id() == gid) {
            this.taxOil += count;
        } else if (GlobalType.rareEarth.id() == gid) {
            this.taxRareEarth += count;
        } else if (GlobalType.iron.id() == gid) {
            this.taxIron += count;
        } else
            throw RPCExceptions.unknow();
    }

    public List<Integer> getTaxList() {
        return Lists.newArrayList(GlobalType.freeMojo.id(), this.taxMojo, GlobalType.food.id(), this.taxFood, GlobalType.oil.id(), this.taxOil, GlobalType.iron.id(), this.taxIron, GlobalType.rareEarth
                .id(), this.taxRareEarth);
    }

    public long getCustomFlag() {
        return customFlag;
    }

    public void setCustomFlag(long customFlag) {
        this.customFlag = customFlag;
    }

    public int getCustomFlagEffect() {
        return customFlagEffect;
    }

    public void setCustomFlagEffect(int customFlagEffect) {
        this.customFlagEffect = customFlagEffect;
    }

    public int getChangeRelationTimes() {
        return changeRelationTimes;
    }

    public long getLastChangeRelationTime() {
        return lastChangeRelationTime;
    }

    public void setChangeRelationTimes(int changeRelationTimes) {
        this.changeRelationTimes = changeRelationTimes;
    }

    public void setLastChangeRelationTime(long lastChangeRelationTime) {
        this.lastChangeRelationTime = lastChangeRelationTime;
    }

    public void addChangeRelationTime() {
        this.changeRelationTimes += 1;
        this.lastChangeRelationTime = Time.nowLong();
    }

    public boolean isRaidOpen() {
        return raidOpen;
    }

    public long getRaidLastOpenTime() {
        return raidLastOpenTime;
    }

    public long getRaidLastFinishTime() {
        return raidLastFinishTime;
    }

    public int getRaidTimes() {
        return raidTimes;
    }

    public void setRaidOpen(boolean raidOpen) {
        this.raidOpen = raidOpen;
    }

    public void setRaidLastOpenTime(long raidLastOpenTime) {
        this.raidLastOpenTime = raidLastOpenTime;
    }

    public void setRaidLastFinishTime(long raidLastFinishTime) {
        this.raidLastFinishTime = raidLastFinishTime;
    }

    public void setRaidTimes(int raidTimes) {
        this.raidTimes = raidTimes;
    }

    public Set<Integer> getRaidPassIds() {
        return Sets.newHashSet(raidPassIds);
    }

    public void setRaidPassIds(Set<Integer> raidPassIds) {
        this.raidPassIds = raidPassIds;
    }

    public void passRaid(int confId, boolean win) {
        if (win) {
            this.raidPassIds.add(confId);
        }
        this.raidLastFinishTime = Time.nowLong();
        this.raidTimes++;
    }

    public int getLastPassRaidId() {
        if (this.raidPassIds.size() == 0)
            return 0;
        return GameUtility.max(this.raidPassIds);
    }

    public boolean isNeedApprove() {
        return needApprove;
    }

    public AllianceInfo setNeedApprove(boolean needApprove) {
        this.needApprove = needApprove;
        return this;
    }

    public long getUploadUser() {
        return uploadUser;
    }

    public AllianceInfo setUploadUser(long uploadUser) {
        this.uploadUser = uploadUser;
        return this;
    }

    public long getMinPower() {
        return minPower;
    }

    public AllianceInfo setMinPower(long minPower) {
        this.minPower = minPower;
        return this;
    }

    public int getMinUserLevel() {
        return minUserLevel;
    }

    public AllianceInfo setMinUserLevel(int minUserLevel) {
        this.minUserLevel = minUserLevel;
        return this;
    }

    public int getMinCityLevel() {
        return minCityLevel;
    }

    public AllianceInfo setMinCityLevel(int minCityLevel) {
        this.minCityLevel = minCityLevel;
        return this;
    }

    public long getApproveFlag() {
        return approveFlag;
    }

    public AllianceInfo setApproveFlag(long approveFlag) {
        this.approveFlag = approveFlag;
        return this;
    }

    public String getApproveAllianceFlag() {
        int flagEffect = this.customFlagEffect == AllianceInfo.NoCustomFlagEffect ? AllianceInfo.DefaultFlagEffect : this.customFlagEffect;
        if (this.approveFlag != NoCustomFlag)
            return this.flag + ";" + this.approveFlag + "," + flagEffect;
        if (this.customFlag != NoCustomFlag)
            return this.flag + ";" + this.customFlag + "," + flagEffect;
        return this.flag;
    }

    public long getLastTerritoryRewardTime() {
        return lastTerritoryRewardTime;
    }

    public AllianceInfo setLastTerritoryRewardTime(long lastTerritoryRewardTime) {
        this.lastTerritoryRewardTime = lastTerritoryRewardTime;
        return this;
    }

    public int getRecommendTech() {
        return recommendTech;
    }

    public AllianceInfo setRecommendTech(int recommendTech) {
        this.recommendTech = recommendTech;
        return this;
    }

    public int getRecommendSkill() {
        return recommendSkill;
    }

    public void setRecommendSkill(int recommendSkill) {
        this.recommendSkill = recommendSkill;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.Alliance;
    }

    public String alliStr() {
        return "#" + this.fromServerId + " (" + this.shortName + " )" + this.name;
    }

    public int getTaskScoreNum() {
        return taskScoreNum;
    }

    public boolean isTaskScoreReward() {
        return taskScoreReward;
    }

    public int getTaskCityNum() {
        return taskCityNum;
    }

    public boolean isTaskCityReward() {
        return taskCityReward;
    }

    public int getTaskKillZombieNum() {
        return taskKillZombieNum;
    }

    public boolean isTaskKillZombieReward() {
        return taskKillZombieReward;
    }

    public void setTaskScoreNum(int taskScoreNum) {
        this.taskScoreNum = taskScoreNum;
    }

    public void setTaskScoreReward(boolean taskScoreReward) {
        this.taskScoreReward = taskScoreReward;
    }

    public void setTaskCityNum(int taskCityNum) {
        this.taskCityNum = taskCityNum;
    }

    public void setTaskCityReward(boolean taskCityReward) {
        this.taskCityReward = taskCityReward;
    }

    public void setTaskKillZombieNum(int taskKillZombieNum) {
        this.taskKillZombieNum = taskKillZombieNum;
    }

    public void setTaskKillZombieReward(boolean taskKillZombieReward) {
        this.taskKillZombieReward = taskKillZombieReward;
    }

    public void setTaskTarget(AlliTaskType type, int count) {
        switch (type) {
        case donate:
            this.taskScoreNum = Math.min(GlobalConf.instance.getAlliTaskAlliScore(), this.taskScoreNum + count);
            break;
        case alliCity:
            this.taskCityNum = Math.min(GlobalConf.instance.getAlliTaskCityNum(), Math.max(this.taskCityNum, count));
            break;
        case killZombie:
            this.taskKillZombieNum = Math.min(GlobalConf.instance.getAlliTaskKillZombieNum(), Math.max(this.taskKillZombieNum, count));
            break;
        }
    }

    public int getFromServerId() {
        return fromServerId;
    }

    public void setFromServerId(int fromServerId) {
        this.fromServerId = fromServerId;
    }

    public boolean isLocalAlliance() {
        return this.fromServerId == ConstantConfig.server_id;
    }

    public int getAlliMissionRefreshTime() {
        return alliMissionRefreshTime;
    }

    public void setAlliMissionRefreshTime(int alliMissionRefreshTime) {
        this.alliMissionRefreshTime = alliMissionRefreshTime;
    }

    public boolean isAlliMissionOpen() {
        return alliMissionOpen;
    }

    public void setAlliMissionOpen(boolean alliMissionOpen) {
        this.alliMissionOpen = alliMissionOpen;
    }

    public int getTreasureUseCount() {
        return treasureUseCount;
    }

    public int getTreasureUseTime() {
        return treasureUseTime;
    }

    public void setTreasureUseCount(int treasureUseCount) {
        this.treasureUseCount = treasureUseCount;
    }

    public void setTreasureUseTime(int treasureUseTime) {
        this.treasureUseTime = treasureUseTime;
    }

    public long getGuaranteeTime() {
        return guaranteeTime;
    }

    public void setGuaranteeTime(long guaranteeTime) {
        this.guaranteeTime = guaranteeTime;
    }
    
    public int getInitStageTask() {
        return initStageTask;
    }

    public void setInitStageTask(int initStageTask) {
        this.initStageTask = initStageTask;
    }

    public long getFlagInitTime() {
        return flagInitTime;
    }

    public void setFlagInitTime(long flagInitTime) {
        this.flagInitTime = flagInitTime;
    }

    public long getFlagNextTime() {
        return flagNextTime;
    }

    public void setFlagNextTime(long flagNextTime) {
        this.flagNextTime = flagNextTime;
    }
    
    public int getAnnouncementNextTime() {
        return announcementNextTime;
    }

    public void setAnnouncementNextTime(int announcementNextTime) {
        this.announcementNextTime = announcementNextTime;
    }

    public int getDailyCreateGroupChatCount() {
        return dailyCreateGroupChatCount;
    }
    
    public void setDailyCreateGroupChatCount(int c) {
        dailyCreateGroupChatCount = c;
    }
    
    public int getLastCreateGroupChatTime() {
        return lastCreateGroupChatTime;
    }
    
    public void setLastCreateGroupChatTime(int t) {
        lastCreateGroupChatTime = t;
    }
    
    @Deprecated
    public long getLastPopularityMonthRewardTime() {
		return lastPopularityMonthRewardTime;
	}

    @Deprecated
	public void setLastPopularityMonthRewardTime(long lastPopularityMonthRewardTime) {
		this.lastPopularityMonthRewardTime = lastPopularityMonthRewardTime;
	}
	@Deprecated
	public int getMonthPopularity() {
		return monthPopularity;
	}
    @Deprecated
	public void setMonthPopularity(int monthPopularity) {
		this.monthPopularity = monthPopularity;
	}
    @Deprecated
	public int getYearPopularity() {
		return yearPopularity;
	}
    @Deprecated
	public void setYearPopularity(int yearPopularity) {
		this.yearPopularity = yearPopularity;
	}

    public int getSuperCarnivalSeizeHallAttackClock() {
        return superCarnivalSeizeHallAttackClock;
    }

    public void setSuperCarnivalSeizeHallAttackClock(int superCarnivalSeizeHallAttackClock) {
        this.superCarnivalSeizeHallAttackClock = superCarnivalSeizeHallAttackClock;
    }
}
