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

@CacheAnnotation(prefix = "expedition_war_prepare_alliance_skill")
public class ExpeditionWarPrepareAllianceSkill extends EntryObject implements SqlObject {

    public static final String EntryTableName = "expedition_war_prepare_alliance_skill";
    private static final long serialVersionUID = 1428747935600028235L;

    private long id;
    private long allianceId;
    private long warId;
    private int skillGid;
    private List<Integer> skillBuff = Lists.newArrayList();
    private long expireTime;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.allianceId = rs.getLong("alliance_id");
        this.warId = rs.getLong("war_id");
        this.skillGid = rs.getInt("skill_gid");
        this.skillBuff = GameUtility.convertStringToList(rs.getString("skill_buff"), Integer.class);
        this.expireTime = rs.getLong("expire_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "alliance_id", "war_id", "skill_gid", "skill_buff", "expire_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.allianceId, this.warId, this.skillGid, GameUtility.convertListToString(this.skillBuff), this.expireTime };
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

    public List<Integer> getSkillBuff() {
        return skillBuff;
    }

    public void setSkillBuff(List<Integer> skillBuff) {
        this.skillBuff = skillBuff;
    }

    public int getSkillGid() {
        return skillGid;
    }

    public void setSkillGid(int skillGid) {
        this.skillGid = skillGid;
    }
}
