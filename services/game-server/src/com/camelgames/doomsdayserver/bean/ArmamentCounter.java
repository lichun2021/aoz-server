package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.MathUtils;

@CacheAnnotation(prefix = "armament_counter")
public class ArmamentCounter extends EntryObject implements SqlObject {

    /**
     * 
     */
    private static final long serialVersionUID = 2721732620851185498L;
    long id;
	int armamentBoxCount;
	private Map<Integer, Integer> armamentCounts = new HashMap<Integer, Integer>();//记录金色装备获得次数
	private int slotsInit;
	private int monthCount;//本月抽取次数
	private int monthCanReward;//本月可以领奖次数
	private int lastUseBoxTime;//上次抽取高级宝箱时间

	transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
    	id = rs.getLong("id");
        armamentBoxCount = rs.getInt("armament_box_count");
        armamentCounts = getArmamentCountsMap(rs.getString("armament_counts"));
        slotsInit = rs.getInt("slots_init");
        monthCount = rs.getInt("month_count");
        monthCanReward = rs.getInt("month_can_reward");
        lastUseBoxTime = rs.getInt("last_use_box_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "armament_box_count","armament_counts","slots_init","month_count","month_can_reward","last_use_box_time"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.armamentBoxCount,this.getArmamentCountsStr(),this.slotsInit , this.monthCount, this.monthCanReward,this.lastUseBoxTime};
    }

    @Override
    public Object[] getOldColumnValue() {
        return oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }
    
    private Map<Integer, Integer> getArmamentCountsMap(String string) {
        Map<Integer, Integer> retMap = new HashMap<Integer, Integer>();
        if (!StringUtils.isEmpty(string)) {
            String[] arr = string.split(",");
            for (int index = 0; index < arr.length; index += 2) {
                retMap.put(MathUtils.parseInt(arr[index]), MathUtils.parseInt(arr[index + 1]));
            }
        }
        return retMap;
    }
    
    private String getArmamentCountsStr() {
        List<String> list = new ArrayList<String>();
        for (Integer key : armamentCounts.keySet()) {
            list.add(key + "");
            list.add(armamentCounts.get(key) + "");
        }
        return StringUtils.join(list, ",");
    }
    
    public int getArmamentGetCountByGid(int gid) {
    	if(armamentCounts.containsKey(gid)) {
    		return armamentCounts.get(gid);
    	}
    	return 0;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public String getEntryTableName() {
        return "armament_counter";
    }

    @Override
    public boolean isArrayElement() {
        return true;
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
    public String toString() {
        return String.format("");
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }
    
    public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}
	
	public int getArmamentBoxCount() {
		return armamentBoxCount;
	}

	public void setArmamentBoxCount(int armamentBoxCount) {
		this.armamentBoxCount = armamentBoxCount;
	}
	
	public int getSlotsInit() {
		return slotsInit;
	}

	public void setSlotsInit(int slotsInit) {
		this.slotsInit = slotsInit;
	}
	
	public int getArmamentAlreadyCount(int gid) {
		if(!armamentCounts.containsKey(gid)) {
			return 0;
		}
		return armamentCounts.get(gid);
	}

	public void addArmamentCount(int gid) {
		if(!armamentCounts.containsKey(gid)) {
			armamentCounts.put(gid, 1);
		}else {
			armamentCounts.put(gid, armamentCounts.get(gid) + 1);
		}
	}
	
	public void clearArmamentCounter() {
		armamentCounts.clear();
	}
	
	public int getMonthCount() {
		return monthCount;
	}

	public void setMonthCount(int monthCount) {
		this.monthCount = monthCount;
	}

	public int getMonthCanReward() {
		return monthCanReward;
	}

	public void setMonthCanReward(int monthCanReward) {
		this.monthCanReward = monthCanReward;
	}

	public int getLastUseBoxTime() {
		return lastUseBoxTime;
	}

	public void setLastUseBoxTime(int lastUseBoxTime) {
		this.lastUseBoxTime = lastUseBoxTime;
	}

}