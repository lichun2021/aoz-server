package com.camelgames.doomsdayserver.bean.kingdomwar;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Set;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Sets;

@CacheAnnotation(prefix = "king_m_req")
public class KingdomMemberRequest extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -4389413619927631006L;

    public static final String EntryTableName = "kingdom_member_request";

    public static final int DefaultRank = 0;

    public static final long DefaultUser = 0L;

    private long id;
    private long warId;
    private int gid;
    private Set<Long> candidateList = Sets.newHashSet();
    private long lastResetTime;
    private int candidateNum;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.warId = rs.getLong("war_id");
        this.gid = rs.getInt("gid");
        this.lastResetTime = rs.getLong("last_reset_time");
        this.candidateList = Sets.newHashSet(GameUtility.convertStringToList(rs.getString("candidate_list"), Long.class));
        this.candidateNum = rs.getInt("candidate_num");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "war_id", "gid", "last_reset_time", "candidate_list", "candidate_num" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.warId, this.gid, this.lastResetTime, GameUtility.convertListToString(this.candidateList), this.candidateNum };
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
        return new String[] { "war_id" };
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
        return new long[] { this.warId };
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

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public long getWarId() {
        return warId;
    }

    public int getGid() {
        return gid;
    }

    public Set<Long> getCandidateList() {
        return Sets.newHashSet(candidateList);
    }

    public long getLastResetTime() {
        return lastResetTime;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public void setCandidateList(Set<Long> candidateList) {
        this.candidateList = candidateList;
    }

    public void setLastResetTime(long lastResetTime) {
        this.lastResetTime = lastResetTime;
    }

    public void addCandidate(long userId) {
        this.candidateList.add(userId);
        this.candidateNum = this.candidateList.size();
    }

    public int getCandidateNum() {
        return candidateNum;
    }

    public void setCandidateNum(int candidateNum) {
        this.candidateNum = candidateNum;
    }

    public boolean needReset() {
        return !Time.isSameDay(Time.nowLong(), this.lastResetTime);
    }

    public void reset() {
        this.candidateList.clear();
        this.candidateNum = 0;
        this.lastResetTime = Time.nowLong();
    }
    
    public void removeCandidate(long userId) {
        this.candidateList.remove(userId);
        this.candidateNum = this.candidateList.size();
    }

}
