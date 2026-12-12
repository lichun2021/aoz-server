package com.camelgames.doomsdayserver.cross.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "cross_alli_bounty_server")
public class CrossAllianceBountyServer extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 324155739253103587L;
    public transient final static String EntryTableName = "cross_alli_bounty_server";
    private transient Object[] oldColumnValue;

    private long id;
    private long activityId;
    private List<Integer> serverGroup;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.activityId = rs.getLong("activity_id");
        this.serverGroup = GameUtility.convertStringToList(rs.getString("server_group"), Integer.class);
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "activity_id", "server_group" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, activityId, GameUtility.convertListToString(serverGroup) };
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
        return new String[] { "activity_id" };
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
        return new long[] { activityId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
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
    
    public long getId() {
        return id;
    }
    
    public void setId(long id) {
        this.id = id;
    }
    
    public long getActivityId() {
        return activityId;
    }
    
    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }
    
    public List<Integer> getServerGroup() {
        return serverGroup;
    }
    
    public void setServerGroup(List<Integer> serverGroup) {
        this.serverGroup = serverGroup;
    }
}
