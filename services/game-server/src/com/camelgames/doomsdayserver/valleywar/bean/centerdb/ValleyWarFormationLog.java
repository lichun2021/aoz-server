package com.camelgames.doomsdayserver.valleywar.bean.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.doomsdayserver.GameEnums.ValleyWarlog;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "valley_war_formation_log")
public class ValleyWarFormationLog extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -1974645456762962887L;

    public static final String EntryTableName = "valley_war_formation_log";

    private long id;
    private long actId;
    private long alliId;
    private long userId;
    private int nodeId;
    private int newNodeId;
    private int fType;
    private int setTime;
    private int itemId;
    private int itemLevel;
    private long formationUserId;//待命部队userID >0的时候说明是从待命部队移动过来的
    
    private int nodeScore1;
	private int nodeScore2;
	
	private long userId1;//被移动的玩家id
	private long userId2;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.actId = rs.getLong("act_id");
        this.alliId = rs.getLong("alli_id");
        this.userId = rs.getLong("user_id");
        this.nodeId = rs.getInt("node_id");
        this.newNodeId = rs.getInt("new_node_id");
        this.fType = rs.getInt("f_type");
        this.setTime = rs.getInt("set_time");
        this.itemId = rs.getInt("item_id");
        this.itemLevel = rs.getInt("item_level");
        this.formationUserId = rs.getLong("formation_user_id");
        this.nodeScore1 = rs.getInt("node_score1");
        this.nodeScore2 = rs.getInt("node_score2");
        this.userId1 = rs.getLong("user_id1");
        this.userId2 = rs.getLong("user_id2");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "act_id", "alli_id", "user_id", "node_id", "new_node_id", "f_type", "set_time", "item_id", "item_level","formation_user_id", "node_score1", "node_score2", "user_id1","user_id2"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.actId, this.alliId, this.userId, this.nodeId, this.newNodeId, this.fType, this.setTime, this.itemId, this.itemLevel,this.formationUserId ,this.nodeScore1,this.nodeScore2,this.userId1,this.userId2};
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
        return new String[] { "alli_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.alliId };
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
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public long getAlliId() {
        return alliId;
    }

    public void setAlliId(long alliId) {
        this.alliId = alliId;
    }

    public int getNodeId() {
        return nodeId;
    }

    public void setNodeId(int nodeId) {
        this.nodeId = nodeId;
    }

    public int getfType() {
        return fType;
    }

    public void setfType(int fType) {
        this.fType = fType;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getNewNodeId() {
        return newNodeId;
    }

    public void setNewNodeId(int newNodeId) {
        this.newNodeId = newNodeId;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public long getActId() {
        return actId;
    }

    public void setActId(long actId) {
        this.actId = actId;
    }

    public int getSetTime() {
        return setTime;
    }

    public void setSetTime(int setTime) {
        this.setTime = setTime;
    }

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public int getItemLevel() {
        return itemLevel;
    }

    public void setItemLevel(int itemLevel) {
        this.itemLevel = itemLevel;
    }
    
    public long getFormationUserId() {
		return formationUserId;
	}

	public void setFormationUserId(long formationUserId) {
		this.formationUserId = formationUserId;
	}
	
	public int getNodeScore1() {
		return nodeScore1;
	}

	public void setNodeScore1(int nodeScore1) {
		this.nodeScore1 = nodeScore1;
	}

	public int getNodeScore2() {
		return nodeScore2;
	}

	public void setNodeScore2(int nodeScore2) {
		this.nodeScore2 = nodeScore2;
	}
	
	public long getUserId1() {
		return userId1;
	}

	public void setUserId1(long userId1) {
		this.userId1 = userId1;
	}

	public long getUserId2() {
		return userId2;
	}

	public void setUserId2(long userId2) {
		this.userId2 = userId2;
	}


    public ValleyWarFormationLog(long alliId, long actId, long userId, int nodeId, int newNodeId, ValleyWarlog log,long formationUserId) {
        this.alliId = alliId;
        this.actId = actId;
        this.userId = userId;
        this.nodeId = nodeId;
        this.newNodeId = newNodeId;
        this.fType = log.id();
        this.setTime = Time.nowInt();
        this.formationUserId = formationUserId;
    }

    public ValleyWarFormationLog(long alliId, long actId, long userId, int nodeId, int newNodeId, ValleyWarlog log, int itemId, int itemLevel) {
        this.alliId = alliId;
        this.actId = actId;
        this.userId = userId;
        this.nodeId = nodeId;
        this.newNodeId = newNodeId;
        this.fType = log.id();
        this.setTime = Time.nowInt();
        this.itemId = itemId;
        this.itemLevel = itemLevel;
    }
    public ValleyWarFormationLog() {

    }

}