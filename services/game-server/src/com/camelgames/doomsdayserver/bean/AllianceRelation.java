package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.AllianceRelationType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "ar")
public class AllianceRelation extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 2274774198075228915L;

    public static final String EntryTableName = "alliance_relation";

    private long id;
    private long allianceId;
    private long targetAllianceId;
    private AllianceRelationType relation;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.allianceId = rs.getLong("alliance_id");
        this.targetAllianceId = rs.getInt("target_alliance_id");
        this.relation = IdEnum.get(AllianceRelationType.class, rs.getInt("relation"));
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "alliance_id", "target_alliance_id", "relation" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, allianceId, targetAllianceId, relation.id() };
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

    public void setId(long id) {
        this.id = id;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public long getTargetAllianceId() {
        return targetAllianceId;
    }

    public void setTargetAllianceId(long targetAllianceId) {
        this.targetAllianceId = targetAllianceId;
    }

    public AllianceRelationType getRelation() {
        return relation;
    }

    public void setRelation(AllianceRelationType relation) {
        this.relation = relation;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.Alliance;
    }

}
