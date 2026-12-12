package com.camelgames.survialwarserver.bean;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "sw_node_")
public class SurvivalWarNodeBase extends EntryObject implements SqlObject {
    private long id;
    private long warId;
    private long nodeId;
    private long allianceId = -1;
    private int type;//1是普通节点，2是大本营
    private long firstScore;
    private long timePoint;//最后结束时刻积分
	private int level;

	private static final long serialVersionUID = -7120254335691776996L;
    transient Object[] oldColumnValue;

    public static final String EntryTableName = "survival_war_node_base";

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        warId = rs.getLong("war_id");
        nodeId = rs.getLong("node_id");
        allianceId = rs.getLong("alliance_id");
        type = rs.getInt("type");
        firstScore = rs.getLong("first_score");
        timePoint = rs.getLong("time_point");
        level = rs.getInt("level");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "war_id", "node_id", "alliance_id", "type", "first_score","time_point", "level" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.warId, this.nodeId, this.allianceId,this.type ,this.firstScore, this.timePoint, this.level};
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
        return new String[] { "war_id" };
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
        return new long[] { warId };
    }

    @Override
    public OwnerType getOwnerType() {
        return null;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public long getNodeId() {
        return nodeId;
    }

    public void setNodeId(long nodeId) {
        this.nodeId = nodeId;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }
    
    public int getType() {
		return type;
	}

	public void setType(int type) {
		this.type = type;
	}
	
	public long getFirstScore() {
		return firstScore;
	}

	public void setFirstScore(long firstScore) {
		this.firstScore = firstScore;
	}
	
	public long getTimePoint() {
		return timePoint;
	}

	public void setTimePoint(long timePoint) {
		this.timePoint = timePoint;
	}

	public int getLevel() {
		return level;
	}

	public void setLevel(int level) {
		this.level = level;
	}
	
	public boolean isBaseNode() {
		return this.type == 2;
	}
	
	public boolean isNormalNode() {
		return this.type == 1;
	}
}
