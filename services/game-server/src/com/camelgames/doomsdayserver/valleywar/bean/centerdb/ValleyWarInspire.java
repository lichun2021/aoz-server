package com.camelgames.doomsdayserver.valleywar.bean.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "valley_war_inspire")
public class ValleyWarInspire extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "valley_war_inspire";

    private long id;
    private long actId;
    private long allianceId;
    private List<Integer> inProgress;
    private List<Integer> active;
    private int lastInspireTime;
    private int inspireCount;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.actId = rs.getLong("act_id");
        this.allianceId = rs.getLong("alli_id");
        this.inProgress = GameUtility.convertStringToList(rs.getString("in_progress"), Integer.class);
        this.active = GameUtility.convertStringToList(rs.getString("active"), Integer.class);
        this.lastInspireTime = rs.getInt("last_inspire_time");
        this.inspireCount = rs.getInt("inspire_count");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "act_id", "alli_id", "in_progress", "active", "last_inspire_time", "inspire_count" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, actId, allianceId, GameUtility.convertListToString(inProgress),
                GameUtility.convertListToString(active), lastInspireTime, inspireCount };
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
        return new String[] { "act_id" };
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
        return new long[] { this.actId };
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

    public long getActId() {
        return actId;
    }

    public void setActId(long actId) {
        this.actId = actId;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public List<Integer> getInProgress() {
        return inProgress;
    }

    public void setInProgress(List<Integer> inProgress) {
        this.inProgress = inProgress;
    }

    public List<Integer> getActive() {
        return active;
    }
    
    public int getInProgressLevel() {
        return inProgress.stream().mapToInt(s -> s).sum();
    }
    
    public int getActiveLevel() {
        return active.stream().mapToInt(s -> s).sum();
    }

    public void setActive(List<Integer> active) {
        this.active = active;
    }

    public int getLastInspireTime() {
        return lastInspireTime;
    }

    public void setLastInspireTime(int lastInspireTime) {
        this.lastInspireTime = lastInspireTime;
    }

    public int getInspireCount() {
        return inspireCount;
    }

    public void setInspireCount(int inspireCount) {
        this.inspireCount = inspireCount;
    }

}
