package com.camelgames.doomsdayserver.threekingdom.bean.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "three_kingdom_war_")
public class ThreeKingdomWar extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "three_kingdom_war";

    private long id; // 三国warId
    private long startTime; // 索引
    private long endTime;// 索引
    private long actId;// 索引,活动Id
    private int battleServerId;
//    private long attAllianceId;// 索引,活动Id
//    private long defAllianceId;// 索引,活动Id
    private int groupId;// 分组
//    private int atkScore;
//    private int defScore;
//    private int atkMemberCount;
//    private int atkLostCount;
    private int alliGroup;// 服务器分组

	private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.startTime = rs.getLong("start_time");
        this.endTime = rs.getLong("end_time");
        this.battleServerId = rs.getInt("battle_server_id");
        this.actId = rs.getLong("act_id");
//        this.attAllianceId = rs.getLong("att_alli_id");
//        this.defAllianceId = rs.getLong("def_alli_id");
        this.groupId = rs.getInt("group_id");
//        this.atkScore = rs.getInt("atk_score");
//        this.defScore = rs.getInt("def_score");
//        this.atkMemberCount = rs.getInt("atk_member_count");
//        this.atkLostCount = rs.getInt("atk_lost_count");
        this.alliGroup = rs.getInt("alli_group");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "start_time", "end_time", "battle_server_id", "act_id", "group_id",
                "alli_group" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.startTime, this.endTime, this.battleServerId, this.actId,
                this.groupId, this.alliGroup };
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
        return new String[] { "id" };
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
        return new long[] { id };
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

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public long getActId() {
        return actId;
    }

    public void setActId(long actId) {
        this.actId = actId;
    }

    public int getBattleServerId() {
        return battleServerId;
    }

    public void setBattleServerId(int battleServerId) {
        this.battleServerId = battleServerId;
    }


    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }


    public int getAlliGroup() {
        return alliGroup;
    }

    public void setAlliGroup(int alliGroup) {
        this.alliGroup = alliGroup;
    }

    public boolean inBattleServer() {
        return this.battleServerId == ConstantConfig.server_id;
    }

    public boolean inFight() {
        return this.startTime <= Time.nowLong() && Time.nowLong() <= this.endTime;
    }

    /*public String getWarKey() {
        return this.actId + "_" + startTime + "_"
                + (this.attAllianceId < this.defAllianceId ? this.attAllianceId + "_" + this.defAllianceId
                        : this.defAllianceId + "_" + this.attAllianceId);
    }

    public List<Long> getAlliIdList() {
        return Lists.newArrayList(this.attAllianceId, this.defAllianceId);
    }*/
}
