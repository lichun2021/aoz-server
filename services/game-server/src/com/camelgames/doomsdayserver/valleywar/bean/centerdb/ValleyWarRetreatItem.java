package com.camelgames.doomsdayserver.valleywar.bean.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "valley_war_retreat_item")
public class ValleyWarRetreatItem extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -1974645456762962888L;

    public static final String EntryTableName = "valley_war_retreat_item";

    private long id;
    private long userId;
    private long actId;
    private long enterTime;
    private long serverId;
    private int ftype;
    private int gid;
    private int level;
    private int count;
    private boolean retreat;
    private int nodeId;
    private String operateUserName;

	private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.actId = rs.getLong("act_id");
        this.enterTime = rs.getLong("enter_time");
        this.serverId = rs.getLong("server_id");
        this.ftype = rs.getInt("ftype");
        this.gid = rs.getInt("gid");
        this.level = rs.getInt("level");
        this.count = rs.getInt("count");
        this.retreat = rs.getBoolean("retreat");
        this.nodeId = rs.getInt("node_id");
        this.operateUserName = rs.getString("operate_user_name");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "act_id", "enter_time", "server_id", "ftype", "gid", "level", "count", "retreat" ,"node_id", "operate_user_name"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.actId, this.enterTime, this.serverId, this.ftype, this.gid, this.level, this.count, this.retreat, this.nodeId, this.operateUserName };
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
    public String[] getIncrementColunmNames() {
        return null;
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

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }


    public long getEnterTime() {
        return enterTime;
    }

    public void setEnterTime(long enterTime) {
        this.enterTime = enterTime;
    }

    public long getServerId() {
        return serverId;
    }

    public void setServerId(long serverId) {
        this.serverId = serverId;
    }

    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public boolean isRetreat() {
        return retreat;
    }

    public void setRetreat(boolean retreat) {
        this.retreat = retreat;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getActId() {
        return actId;
    }

    public void setActId(long actId) {
        this.actId = actId;
    }

    public int getFtype() {
        return ftype;
    }

    public void setFtype(int ftype) {
        this.ftype = ftype;
    }
    
    public int getNodeId() {
		return nodeId;
	}

	public void setNodeId(int nodeId) {
		this.nodeId = nodeId;
	}
	
	public String getOperateUserName() {
		return operateUserName;
	}

	public void setOperateUserName(String operateUserName) {
		this.operateUserName = operateUserName;
	}

    public ValleyWarRetreatItem(long actId, long userId, int itemId,  int serverId, int type) {

        this.userId = userId;
        this.actId = actId;
        this.enterTime = Time.nowLong();
        this.serverId = serverId;
        this.gid = itemId;
        this.count = 1;
        this.ftype = type;
    }

    public ValleyWarRetreatItem() {

    }

}