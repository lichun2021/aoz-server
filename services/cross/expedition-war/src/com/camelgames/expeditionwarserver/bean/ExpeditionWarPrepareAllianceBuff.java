package com.camelgames.expeditionwarserver.bean;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@CacheAnnotation(prefix = "expedition_war_prepare_alliance_buff")
public class ExpeditionWarPrepareAllianceBuff extends EntryObject implements SqlObject {


    public static final String EntryTableName = "expedition_war_prepare_alliance_buff";
    private static final long serialVersionUID = -1054431863074037507L;

    private long id;
    private long allianceId;
    private long warId;
    private int prepareLevel;
    private List<Integer> buff = Lists.newArrayList();
    private long expireTime;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.allianceId = rs.getLong("alliance_id");
        this.warId = rs.getLong("war_id");
        this.prepareLevel = rs.getInt("prepare_level");
        this.buff = GameUtility.convertStringToList(rs.getString("buff"), Integer.class);
        this.expireTime = rs.getLong("expire_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "alliance_id", "war_id", "prepare_level", "buff", "expire_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.allianceId, this.warId, this.prepareLevel, GameUtility.convertListToString(this.buff), this.expireTime };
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
        return new String[] { "alliance_id" };
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.allianceId };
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
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public long getId() {
        return id;
    }

    public long getExpireTime() {
        return expireTime;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setExpireTime(long expireTime) {
        this.expireTime = expireTime;
    }

    public boolean isExpired() {
        return Time.nowLong() >= this.expireTime;
    }

    public int getTimeLeft() {
        return (int) ((this.expireTime - Time.nowLong()) / Time.Second);
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public int getPrepareLevel() {
        return prepareLevel;
    }

    public void setPrepareLevel(int prepareLevel) {
        this.prepareLevel = prepareLevel;
    }

    public List<Integer> getBuff() {
        return buff;
    }

    public void setBuff(List<Integer> buff) {
        this.buff = buff;
    }
}
