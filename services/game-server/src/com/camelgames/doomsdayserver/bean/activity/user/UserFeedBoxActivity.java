package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.camelgames.tools.MathUtils;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "UserFeedBoxActivity_")
public class UserFeedBoxActivity extends UserActivityBasic {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "user_feed_box_activity";

    private int level;
    private int xp;
    private int unlockMojoLevel;
    private Map<Integer, Long> levelRewardMap = new HashMap<Integer, Long>();
    private Map<Integer, Long> unLocklevelRewardMap = new HashMap<Integer, Long>();

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.level = rs.getInt("level");
        this.xp = rs.getInt("xp");
        this.unlockMojoLevel = rs.getInt("unlock_mojo_level");
        this.levelRewardMap = getLevelRewardMap(rs.getString("level_reward"));
        this.unLocklevelRewardMap = getLevelRewardMap(rs.getString("unlock_level_reward"));
    }
    
    private Map<Integer, Long> getLevelRewardMap(String string) {
        Map<Integer, Long> retMap = new HashMap<Integer, Long>();
        if (!StringUtils.isEmpty(string)) {
            String[] arr = string.split(",");
            for (int index = 0; index < arr.length; index += 2) {
                retMap.put(MathUtils.parseInt(arr[index]), MathUtils.parseLong(arr[index + 1]));
            }
        }
        return retMap;
    }


    @Override
    protected String[] getExtraColumns() {
        return new String[] { "level", "xp", "unlock_mojo_level", "level_reward", "unlock_level_reward"};
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { this.level, this.xp, this.unlockMojoLevel, getLevelRewardStr(), getUnlockLevelRewardStr()};
    }
    
    private String getLevelRewardStr() {
        List<String> list = new ArrayList<String>();
        for (Integer key : levelRewardMap.keySet()) {
            list.add(key + "");
            list.add(levelRewardMap.get(key) + "");
        }
        return StringUtils.join(list, ",");
    }
    
    private String getUnlockLevelRewardStr() {
        List<String> list = new ArrayList<String>();
        for (Integer key : unLocklevelRewardMap.keySet()) {
            list.add(key + "");
            list.add(unLocklevelRewardMap.get(key) + "");
        }
        return StringUtils.join(list, ",");
    }
    
    
    public boolean hasGotlevelReward(int level) {
        return levelRewardMap.containsKey(level) && levelRewardMap.get(level) > 0;
    }

    public void markLevelReward(int level,long time) {
    	levelRewardMap.put(level, time);
    }
    
    public boolean canLevelReward(int level) {
        return levelRewardMap.containsKey(level) && levelRewardMap.get(level) == 0;
    }
    
    
    public boolean hasGotUnLocklevelReward(int level) {
        return unLocklevelRewardMap.containsKey(level) && unLocklevelRewardMap.get(level) > 0;
    }

    public void markUnlockLevelReward(int level,long time) {
    	unLocklevelRewardMap.put(level, time);
    }
    
    public boolean canUnlockLevelReward(int level) {
        return unLocklevelRewardMap.containsKey(level) && unLocklevelRewardMap.get(level) == 0;
    }


    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getXp() {
        return xp;
    }

    public void setXp(int xp) {
        this.xp = xp;
    }

    public int getUnlockMojoLevel() {
        return unlockMojoLevel;
    }

    public void setUnlockMojoLevel(int unlockMojoLevel) {
        this.unlockMojoLevel = unlockMojoLevel;
    }

	public List<Integer> getCanRewardLevel() {
		List<Integer> canRewardList = Lists.newArrayList();
		for(Integer level : levelRewardMap.keySet()){
			if(canLevelReward(level)){
				canRewardList.add(level);
			}
		}
		return canRewardList;
	}

    public List<Integer> getCanRewardUnlockLevel() {
        List<Integer> canRewardList = Lists.newArrayList();
        for (Integer level : unLocklevelRewardMap.keySet()) {
            if (canUnlockLevelReward(level)) {
                canRewardList.add(level);
            }
        }
        return canRewardList;
    }

    public Map<Integer, Long> getLevelRewardMap() {
        return levelRewardMap;
    }

    public Map<Integer, Long> getUnLocklevelRewardMap() {
        return unLocklevelRewardMap;
    }
}
