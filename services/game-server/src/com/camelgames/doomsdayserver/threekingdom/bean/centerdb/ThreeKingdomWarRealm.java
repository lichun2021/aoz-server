package com.camelgames.doomsdayserver.threekingdom.bean.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "three_kingdom_war_realm")
public class ThreeKingdomWarRealm extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "three_kingdom_war_realm";

    private long id; // 三国warRealmId
    private long warId; // warId
    private long attAllianceId;// 选中的参与战斗的allianceId
    private int atkScore;
    private int atkMemberCount;
    private int atkLostCount;
    private int idx;
    private long actId;
    private List<Long> atkMemberList = Lists.newArrayList();
    

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.warId = rs.getLong("war_id");
        this.attAllianceId = rs.getLong("att_alli_id");
        this.atkScore = rs.getInt("atk_score");
        this.atkMemberCount = rs.getInt("atk_member_count");
        this.atkLostCount = rs.getInt("atk_lost_count");
        this.idx = rs.getInt("idx");
        this.actId = rs.getInt("act_id");
        this.atkMemberList = GameUtility.convertStringToList(rs.getString("atk_member_list"), Long.class);
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"id", "war_id", "att_alli_id", "atk_score", "atk_member_count", "atk_lost_count", "idx", "act_id","atk_member_list"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{this.id, this.warId, this.attAllianceId, this.atkScore, this.atkMemberCount, this.atkLostCount,  idx, actId,GameUtility.convertListToString(this.atkMemberList)};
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
        return new String[]{ "id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[]{ id };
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

    public int getIdx() {
        return idx;
    }

    public void setIdx(int idx) {
        this.idx = idx;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public long getAttAllianceId() {
        return attAllianceId;
    }

    public void setAttAllianceId(long attAllianceId) {
        this.attAllianceId = attAllianceId;
    }

    public int getAtkScore() {
        return atkScore;
    }

    public void setAtkScore(int atkScore) {
        this.atkScore = atkScore;
    }

    public int getAtkMemberCount() {
        return atkMemberCount;
    }

    public void setAtkMemberCount(int atkMemberCount) {
        this.atkMemberCount = atkMemberCount;
    }

    public int getAtkLostCount() {
        return atkLostCount;
    }

    public void setAtkLostCount(int atkLostCount) {
        this.atkLostCount = atkLostCount;
    }

    /*public String getWarKey() {
        return this.actId + "_" + startTime + "_"
                + (this.attAllianceId < this.defAllianceId ? this.attAllianceId + "_" + this.defAllianceId
                        : this.defAllianceId + "_" + this.attAllianceId);
    }

    public List<Long> getAlliIdList() {
        return Lists.newArrayList(this.attAllianceId, this.defAllianceId);
    }

    public boolean inFight() {
        return this.startTime <= Time.nowLong() && Time.nowLong() <= this.endTime;
    }*/

    public long getActId() {
        return actId;
    }

    public void setActId(long actId) {
        this.actId = actId;
    }
    
    public List<Long> getAtkMemberList() {
		return atkMemberList;
	}

	public void setAtkMemberList(List<Long> atkMemberList) {
		this.atkMemberList = atkMemberList;
	}


}
