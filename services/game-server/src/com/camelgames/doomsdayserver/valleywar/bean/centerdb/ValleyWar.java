package com.camelgames.doomsdayserver.valleywar.bean.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "valley_war_")
public class ValleyWar extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "valley_war";

    private long id; // 勇者峡谷warId
    private long startTime; // 索引
    private long endTime;// 索引
    private long actId;// 索引,活动Id
    private int battleServerId;
    private long attAllianceId;// 索引,活动Id
    private long defAllianceId;// 索引,活动Id
    private int groupId;// 分组
    private int atkScore;
    private int defScore;
    private int atkMemberCount;
    private int atkLostCount;
    private int alliGroup;// 服务器分组
    private List<Long> atkMemberList = Lists.newArrayList();

	private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.startTime = rs.getLong("start_time");
        this.endTime = rs.getLong("end_time");
        this.battleServerId = rs.getInt("battle_server_id");
        this.actId = rs.getLong("act_id");
        this.attAllianceId = rs.getLong("att_alli_id");
        this.defAllianceId = rs.getLong("def_alli_id");
        this.groupId = rs.getInt("group_id");
        this.atkScore = rs.getInt("atk_score");
        this.defScore = rs.getInt("def_score");
        this.atkMemberCount = rs.getInt("atk_member_count");
        this.atkLostCount = rs.getInt("atk_lost_count");
        this.alliGroup = rs.getInt("alli_group");
        this.atkMemberList = GameUtility.convertStringToList(rs.getString("atk_member_list"), Long.class);
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "start_time", "end_time", "battle_server_id", "act_id", "att_alli_id",
                "def_alli_id", "group_id", "atk_score", "def_score", "atk_member_count", "atk_lost_count",
                "alli_group" , "atk_member_list"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.startTime, this.endTime, this.battleServerId, this.actId,
                this.attAllianceId, this.defAllianceId, this.groupId, this.atkScore, this.defScore, this.atkMemberCount,
                this.atkLostCount, this.alliGroup,GameUtility.convertListToString(this.atkMemberList) };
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

    public long getAttAllianceId() {
        return attAllianceId;
    }

    public void setAttAllianceId(long attAllianceId) {
        this.attAllianceId = attAllianceId;
    }

    public long getDefAllianceId() {
        return defAllianceId;
    }

    public void setDefAllianceId(long defAllianceId) {
        this.defAllianceId = defAllianceId;
    }

    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public int getAtkScore() {
        return atkScore;
    }

    public void setAtkScore(int atkScore) {
        this.atkScore = atkScore;
    }

    public int getDefScore() {
        return defScore;
    }

    public void setDefScore(int defScore) {
        this.defScore = defScore;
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

    public String getWarKey() {
        return this.actId + "_" + startTime + "_"
                + (this.attAllianceId < this.defAllianceId ? this.attAllianceId + "_" + this.defAllianceId
                        : this.defAllianceId + "_" + this.attAllianceId);
    }

    public List<Long> getAlliIdList() {
        return Lists.newArrayList(this.attAllianceId, this.defAllianceId);
    }
    
    public List<Long> getAtkMemberList() {
		return atkMemberList;
	}

	public void setAtkMemberList(List<Long> atkMemberList) {
		this.atkMemberList = atkMemberList;
	}
}
