package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.AllianceRelationType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "arr")
public class AllianceRelationRequest extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 2274774198075228915L;

    public static final String EntryTableName = "alliance_relation_request";

    private long id;
    private long allianceId;
    private long targetAllianceId;
    private AllianceRelationType relation = AllianceRelationType.family;
    private long userId;
    private long applyTime = Time.nowLong();

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.allianceId = rs.getLong("alliance_id");
        this.targetAllianceId = rs.getInt("target_alliance_id");
        this.relation = IdEnum.get(AllianceRelationType.class, rs.getInt("relation"));
        this.userId = rs.getLong("user_id");
        this.applyTime = rs.getLong("apply_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "alliance_id", "target_alliance_id", "relation", "user_id", "apply_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, allianceId, targetAllianceId, relation.id(), userId, applyTime };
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
        return new String[] { "alliance_id" };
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
        return new long[] { allianceId };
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

    public long getAllianceId() {
        return allianceId;
    }

    public long getTargetAllianceId() {
        return targetAllianceId;
    }

    public AllianceRelationType getRelation() {
        return relation;
    }

    public long getUserId() {
        return userId;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public void setTargetAllianceId(long targetAllianceId) {
        this.targetAllianceId = targetAllianceId;
    }

    public void setRelation(AllianceRelationType relation) {
        this.relation = relation;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getApplyTime() {
        return applyTime;
    }

    public int getApplyTimeInt() {
        return (int) (applyTime / 1000);
    }

    public void setApplyTime(long applyTime) {
        this.applyTime = applyTime;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.Alliance;
    }

}
