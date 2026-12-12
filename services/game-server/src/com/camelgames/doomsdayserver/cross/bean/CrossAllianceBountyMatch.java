package com.camelgames.doomsdayserver.cross.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "cross_alli_bounty_match")
public class CrossAllianceBountyMatch extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 324155739253103588L;
    public transient final static String EntryTableName = "cross_alli_bounty_match";
    private transient Object[] oldColumnValue;

    private long id;
    private long activityId;
    private long serverGroupId;
    private List<Long> alliGroup;
    private List<Long> alliPower;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.activityId = rs.getLong("activity_id");
        this.serverGroupId = rs.getLong("server_group_id");
        this.alliGroup = GameUtility.convertStringToList(rs.getString("alli_group"), Long.class);
        this.alliPower = GameUtility.convertStringToList(rs.getString("alli_power"), Long.class);
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "activity_id", "server_group_id",  "alli_group", "alli_power" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, activityId, serverGroupId, GameUtility.convertListToString(alliGroup), GameUtility.convertListToString(alliPower) };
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

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long id) {
        this.activityId = id;
    }

    public long getId() {
        return id;
    }
    
    public void setId(long id) {
        this.id = id;
    }
    
    public List<Long> getAlliGroup() {
        return alliGroup;
    }
    
    public void setAlliGroup(List<Long> alliGroup) {
        this.alliGroup = alliGroup;
    }
    
    public List<Long> getAlliPower() {
        return alliPower;
    }
    
    public void setAlliPower(List<Long> alliPower) {
        this.alliPower = alliPower;
    }
    
    public long getServerGroupId() {
        return serverGroupId;
    }
    
    public void setServerGroupId(long serverGroupId) {
        this.serverGroupId = serverGroupId;
    }
    
    public long getPowerByAllianceId(long allianceId) {
        int index = alliGroup.indexOf(allianceId);
        if (index == -1 || index >= alliPower.size()) {
            return 0;
        }
        return alliPower.get(index);
    }
}
