package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.MathUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "zombie_p")
public class ZombiePet extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -912694732505788301L;

    public static final String EntryTableName = "zombie_pet";

    private long id;
    private long userId;
    private int gid;
    private int healthLevel;//康幅度等级
    private int healthExp;//康幅度经验
    private int intimacyLevel;//亲密度等级
    private int intimacyExp;//亲密度经验
    private String name;//名字
    
    private int freeHealCount;//今日免费治疗过的次数
    private int lastFreeHealTime;//上次免费治疗时间
    private int goldHealCount;//今日金币治疗次数
    private int freeIntimacyCount;//今日免费亲密度的次数
    private int lastFreeIntimacyTime;//上次免费亲密度剧情时间
    private int giftIntimacyCount;//今日亲密度送礼次数
    private int exploreStatus;//探索状态 0 空闲   1探索    2可收获
    private int exploreStartTime;
    private int exploreEndTime;
    private int exploreCount;//今天探索次数
    private int exploreFreeRefreshCount;//探索免费刷新次数
    private int exploreGoldRefreshCount;//探索黄金刷新次数
    private int lastExploreRewardRefreshTime;//上次探索奖励自动刷新时间
    private int exploreRewardQuality;//对应奖励品质
    private int exploreRewardGid;//对应奖励Gid
    private List<Reward> exploreRewards;//奖励
    
    private int lastOperateTime;//最后操作时间
    private int totalFreeHealCount;//总的免费治疗次数
    private int changeNameCount;//改名次数
    
    private int touchIntimacyExp;//每日触碰增加亲密度
    
    private int canDateCount;//总共可约会次数
	private int todayDateCount;//今日约会次数
    private List<Integer> collectGid = Lists.newArrayList();
    private int randomCd;//随机下次小剧情cd时间
	private Map<Integer, Integer> levelExploreCount = new HashMap<Integer, Integer>();
	private Map<Integer, Long> groupRewardMap = new HashMap<Integer, Long>();//剧情收集点亮与领奖


	transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.gid = rs.getInt("gid");
        this.healthLevel = rs.getInt("health_level");
        this.healthExp = rs.getInt("health_exp");
        this.intimacyLevel = rs.getInt("intimacy_level");
        this.intimacyExp = rs.getInt("intimacy_exp");
        this.name = rs.getString("name");
        this.freeHealCount = rs.getInt("free_heal_count");
        this.lastFreeHealTime = rs.getInt("last_free_heal_time");
        this.goldHealCount = rs.getInt("gold_heal_count");
        
        this.freeIntimacyCount = rs.getInt("free_intimacy_count");
        this.lastFreeIntimacyTime = rs.getInt("last_free_intimacy_time");
        this.giftIntimacyCount = rs.getInt("gift_intimacy_count");
        
        this.exploreStatus = rs.getInt("explore_status");
        this.exploreStartTime = rs.getInt("explore_startTime");
        this.exploreEndTime = rs.getInt("explore_end_time");
        this.exploreCount = rs.getInt("explore_count");
        this.exploreFreeRefreshCount = rs.getInt("explore_free_refresh_count");
        this.exploreGoldRefreshCount = rs.getInt("explore_gold_refresh_count");
        this.lastExploreRewardRefreshTime = rs.getInt("last_explore_reward_refresh_time");
        this.exploreRewardQuality = rs.getInt("explore_reward_quality");
        this.exploreRewardGid = rs.getInt("explore_reward_gid");
        this.exploreRewards = RewardUtil.from(rs.getString("explore_rewards"));
        
        this.lastOperateTime = rs.getInt("last_operate_time");
        this.totalFreeHealCount = rs.getInt("total_free_heal_count");
        this.changeNameCount = rs.getInt("change_name_count");
        this.touchIntimacyExp = rs.getInt("touch_intimacy_exp");
        
        this.canDateCount = rs.getInt("can_date_count");
        this.todayDateCount = rs.getInt("today_date_count");
        this.collectGid = GameUtility.convertStringToList(rs.getString("collect_gid"), Integer.class);
        this.randomCd = rs.getInt("random_cd");
        
        String str = rs.getString("level_explore_count");
        if (StringUtils.isBlank(str)) {
        	levelExploreCount = new HashMap<Integer, Integer>();
        } else {
        	levelExploreCount = GameUtility.convertListStringToMap(str);
        }
        
        this.groupRewardMap = getGroupRewardMap(rs.getString("group_reward"));
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "gid", "health_level", "health_exp", "intimacy_level", "intimacy_exp", "name","free_heal_count", "last_free_heal_time", "gold_heal_count", "free_intimacy_count", "last_free_intimacy_time", "gift_intimacy_count",
                "explore_status","explore_startTime", "explore_end_time", "explore_count", "explore_free_refresh_count", "explore_gold_refresh_count", "last_explore_reward_refresh_time","explore_reward_quality", "explore_reward_gid", "explore_rewards", "last_operate_time","total_free_heal_count","change_name_count", "touch_intimacy_exp","level_explore_count"
                ,"can_date_count","today_date_count","collect_gid","random_cd","group_reward"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.gid, this.healthLevel, this.healthExp, this.intimacyLevel, this.intimacyExp, this.name,this.freeHealCount, this.lastFreeHealTime, this.goldHealCount, this.freeIntimacyCount, this.lastFreeIntimacyTime, this.giftIntimacyCount,
                this.exploreStatus, this.exploreStartTime, this.exploreEndTime, this.exploreCount, this.exploreFreeRefreshCount, this.exploreGoldRefreshCount, this.lastExploreRewardRefreshTime, this.exploreRewardQuality,this.exploreRewardGid, RewardUtil.to(this.exploreRewards), 
                this.lastOperateTime,this.totalFreeHealCount,this.changeNameCount, this.touchIntimacyExp, GameUtility.convertIntMapToStr(levelExploreCount)
                ,this.canDateCount,this.todayDateCount,GameUtility.convertListToString(this.collectGid),this.randomCd,this.getGroupRewardStr()};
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
        return new String[] { "user_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }
    

    public int getHealthLevel() {
        return healthLevel;
    }

    public void setHealthLevel(int healthLevel) {
        this.healthLevel = healthLevel;
    }

    public int getHealthExp() {
        return healthExp;
    }

    public void setHealthExp(int healthExp) {
        this.healthExp = healthExp;
    }

    public int getIntimacyLevel() {
        return intimacyLevel;
    }

    public void setIntimacyLevel(int intimacyLevel) {
        this.intimacyLevel = intimacyLevel;
    }

    public int getIntimacyExp() {
        return intimacyExp;
    }

    public void setIntimacyExp(int intimacyExp) {
        this.intimacyExp = intimacyExp;
    }
    
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
    
    public int getFreeHealCount() {
        return freeHealCount;
    }

    public void setFreeHealCount(int freeHealCount) {
        this.freeHealCount = freeHealCount;
    }

    public int getLastFreeHealTime() {
        return lastFreeHealTime;
    }

    public void setLastFreeHealTime(int lastFreeHealTime) {
        this.lastFreeHealTime = lastFreeHealTime;
    }

    public int getGoldHealCount() {
        return goldHealCount;
    }

    public void setGoldHealCount(int goldHealCount) {
        this.goldHealCount = goldHealCount;
    }
    
    
    public int getFreeIntimacyCount() {
        return freeIntimacyCount;
    }

    public void setFreeIntimacyCount(int freeIntimacyCount) {
        this.freeIntimacyCount = freeIntimacyCount;
    }

    public int getLastFreeIntimacyTime() {
        return lastFreeIntimacyTime;
    }

    public void setLastFreeIntimacyTime(int lastFreeIntimacyTime) {
        this.lastFreeIntimacyTime = lastFreeIntimacyTime;
    }

    public int getGiftIntimacyCount() {
        return giftIntimacyCount;
    }

    public void setGiftIntimacyCount(int giftIntimacyCount) {
        this.giftIntimacyCount = giftIntimacyCount;
    }
    
    public int getExploreStatus() {
        return exploreStatus;
    }

    public void setExploreStatus(int exploreStatus) {
        this.exploreStatus = exploreStatus;
    }

    public int getExploreStartTime() {
        return exploreStartTime;
    }

    public void setExploreStartTime(int exploreStartTime) {
        this.exploreStartTime = exploreStartTime;
    }

    public int getExploreEndTime() {
        return exploreEndTime;
    }

    public void setExploreEndTime(int exploreEndTime) {
        this.exploreEndTime = exploreEndTime;
    }

    public int getExploreCount() {
        return exploreCount;
    }

    public void setExploreCount(int exploreCount) {
        this.exploreCount = exploreCount;
    }

    public int getExploreFreeRefreshCount() {
        return exploreFreeRefreshCount;
    }

    public void setExploreFreeRefreshCount(int exploreFreeRefreshCount) {
        this.exploreFreeRefreshCount = exploreFreeRefreshCount;
    }

    public int getExploreRewardQuality() {
        return exploreRewardQuality;
    }

    public void setExploreRewardQuality(int exploreRewardQuality) {
        this.exploreRewardQuality = exploreRewardQuality;
    }
    
    public int getExploreRewardGid() {
        return exploreRewardGid;
    }

    public void setExploreRewardGid(int exploreRewardGid) {
        this.exploreRewardGid = exploreRewardGid;
    }

    public List<Reward> getExploreRewards() {
        return exploreRewards;
    }

    public void setExploreRewards(List<Reward> exploreRewards) {
        this.exploreRewards = exploreRewards;
    }
    
    public int getExploreGoldRefreshCount() {
        return exploreGoldRefreshCount;
    }

    public void setExploreGoldRefreshCount(int exploreGoldRefreshCount) {
        this.exploreGoldRefreshCount = exploreGoldRefreshCount;
    }
    
    public int getLastExploreRewardRefreshTime() {
        return lastExploreRewardRefreshTime;
    }

    public void setLastExploreRewardRefreshTime(int lastExploreRewardRefreshTime) {
        this.lastExploreRewardRefreshTime = lastExploreRewardRefreshTime;
    }
    
    public int getLastOperateTime() {
        return lastOperateTime;
    }

    public void setLastOperateTime(int lastOperateTime) {
        if(needReset()){
            reset();
        }
        this.lastOperateTime = lastOperateTime;
    }
    
    public int getTotalFreeHealCount() {
        return totalFreeHealCount;
    }

    public void setTotalFreeHealCount(int totalFreeHealCount) {
        this.totalFreeHealCount = totalFreeHealCount;
    }
    
    public int getChangeNameCount() {
        return changeNameCount;
    }

    public void setChangeNameCount(int changeNameCount) {
        this.changeNameCount = changeNameCount;
    }
    
    public int getTouchIntimacyExp() {
		return touchIntimacyExp;
	}

	public void setTouchIntimacyExp(int touchIntimacyExp) {
		this.touchIntimacyExp = touchIntimacyExp;
	}
	
	public Map<Integer, Integer> getLevelExploreCount() {
        return Collections.unmodifiableMap(levelExploreCount);
    }

    public void addLevelExploreCount(Integer level) {
        if (levelExploreCount.containsKey(level)) {
        	levelExploreCount.put(level, levelExploreCount.get(level) + 1);
        } else {
        	levelExploreCount.put(level, 1);
        }
    }
    
    public int getLvExploreCount(){
    	if(levelExploreCount == null || !levelExploreCount.containsKey(this.healthLevel)){
    		return 0;
    	}
    	return levelExploreCount.get(this.healthLevel);
    }
    
    public int getCanDateCount() {
		return canDateCount;
	}

	public void setCanDateCount(int canDateCount) {
		this.canDateCount = canDateCount;
	}

	public int getTodayDateCount() {
		return todayDateCount;
	}

	public void setTodayDateCount(int todayDateCount) {
		this.todayDateCount = todayDateCount;
	}

	public List<Integer> getCollectGid() {
		return collectGid;
	}

	public void setCollectGid(List<Integer> collectGid) {
		this.collectGid = collectGid;
	}
	
	public int getRandomCd() {
		return randomCd;
	}

	public void setRandomCd(int randomCd) {
		this.randomCd = randomCd;
	}


    public boolean needReset() {
        return !Time.isSameDay(Time.nowLong(), this.lastOperateTime*Time.Second);
    }

    public void reset() {
        this.freeHealCount = 0;
        this.goldHealCount = 0;
        this.freeIntimacyCount = 0;
        this.giftIntimacyCount = 0;
        this.exploreCount = 0;
        this.exploreFreeRefreshCount = 0;
        this.exploreGoldRefreshCount = 0;
        this.touchIntimacyExp = 0;
        this.todayDateCount = 0;
        this.lastOperateTime = Time.nowInt();
    }
    
    private Map<Integer, Long> getGroupRewardMap(String string) {
        Map<Integer, Long> retMap = new HashMap<Integer, Long>();
        if (!StringUtils.isEmpty(string)) {
            String[] arr = string.split(",");
            for (int index = 0; index < arr.length; index += 2) {
                retMap.put(MathUtils.parseInt(arr[index]), MathUtils.parseLong(arr[index + 1]));
            }
        }
        return retMap;
    }
    
    private String getGroupRewardStr() {
        List<String> list = new ArrayList<String>();
        for (Integer key : groupRewardMap.keySet()) {
            list.add(key + "");
            list.add(groupRewardMap.get(key) + "");
        }
        return StringUtils.join(list, ",");
    }
    
    public boolean hasGotGroupReward(int group) {
        return groupRewardMap.containsKey(group) && groupRewardMap.get(group) > 0;
    }

    public void markGroupReward(int group,long time) {
    	groupRewardMap.put(group, time);
    }
    
    public boolean canGroupReward(int group) {
        return groupRewardMap.containsKey(group) && groupRewardMap.get(group) == 0;
    }



    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }
    
}