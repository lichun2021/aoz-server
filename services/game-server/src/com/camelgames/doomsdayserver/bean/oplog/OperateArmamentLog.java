package com.camelgames.doomsdayserver.bean.oplog;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "OperateArmamentLog_")
public class OperateArmamentLog extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "operate_armament_log";

    private transient Object[] oldColumnValue;

    private long id;
    private long userId;
    private long operateTime = Time.nowLong();
    private int operateType;//1:抽箱子 2 ：升级技能 3：达成成就 
    private int boxGid;//箱子gid
    private int boxCount;//箱子数量
    private int skillGid;//技能gid
    private int skillType;//技能type
	private int skillSort;//技能排序
    private int skillLevel;//技能等级
    private int achieveGid;//成就gid

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.operateTime = rs.getLong("operate_time");
        this.operateType = rs.getInt("operate_type");
        this.boxGid = rs.getInt("box_gid");
        this.boxCount = rs.getInt("box_count");
        this.skillGid = rs.getInt("skill_gid");
        this.skillType = rs.getInt("skill_type");
        this.skillSort = rs.getInt("skill_sort");
        this.skillLevel = rs.getInt("skill_level");
        this.achieveGid = rs.getInt("achieve_gid");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "operate_time", "operate_type", "box_gid", "box_count", "skill_gid", "skill_type",
        		"skill_sort","skill_level", "achieve_gid"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.operateTime, this.operateType,this.boxGid,this.boxCount,this.skillGid,this.skillType,
        		this.skillSort,this.skillLevel,this.achieveGid};
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public Object[] getOldColumnValue() {
        return this.oldColumnValue;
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
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.userId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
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

    
    public long getOperateTime() {
        return operateTime;
    }

    public void setOperateTime(long operateTime) {
        this.operateTime = operateTime;
    }

    public int getOperateType() {
		return operateType;
	}

	public void setOperateType(int operateType) {
		this.operateType = operateType;
	}

	public int getBoxGid() {
		return boxGid;
	}

	public void setBoxGid(int boxGid) {
		this.boxGid = boxGid;
	}

	public int getBoxCount() {
		return boxCount;
	}

	public void setBoxCount(int boxCount) {
		this.boxCount = boxCount;
	}

	public int getSkillGid() {
		return skillGid;
	}

	public void setSkillGid(int skillGid) {
		this.skillGid = skillGid;
	}

	public int getSkillType() {
		return skillType;
	}

	public void setSkillType(int skillType) {
		this.skillType = skillType;
	}

	public int getSkillSort() {
		return skillSort;
	}

	public void setSkillSort(int skillSort) {
		this.skillSort = skillSort;
	}

	public int getSkillLevel() {
		return skillLevel;
	}

	public void setSkillLevel(int skillLevel) {
		this.skillLevel = skillLevel;
	}

	public int getAchieveGid() {
		return achieveGid;
	}

	public void setAchieveGid(int achieveGid) {
		this.achieveGid = achieveGid;
	}
}