package com.camelgames.doomsdayserver.log;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "rally_log_")
public class RallyLog extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "rally_log";

    private transient Object[] oldColumnValue;

    private long id;
    private long rallyId;
    private long rallyLeaderId;
    private long rallyLeaderPos;
    private long rallySoldierNum;
    private long rallyTargetId;
    private long rallyTargetBuild;
    private long rallyTargetPos;
    private long rallyTargetReinforce;
    private long rallyStartTime;
    private long rallyCancelTime;
    private int rallyType;

    @Override
    public void processRow(ResultSet rs) throws SQLException {

        this.id = rs.getLong("id");
        this.rallyId = rs.getLong("rally_id");
        this.rallyLeaderId = rs.getLong("rally_leader_id");
        this.rallyLeaderPos = rs.getLong("rally_leader_pos");
        this.rallySoldierNum = rs.getLong("rally_soldier_num");
        this.rallyTargetId = rs.getLong("rally_target_id");
        this.rallyTargetBuild = rs.getLong("rally_target_build");
        this.rallyTargetPos = rs.getLong("rally_target_pos");
        this.rallyTargetReinforce = rs.getLong("rally_target_reinforce");
        this.rallyStartTime = rs.getLong("rally_start_time");
        this.rallyCancelTime = rs.getLong("rally_cancel_time");
        this.rallyType = rs.getInt("rally_type");
    }

    @Override
    public String getEntryObjectIdColunm() {

        return "id";
    }

    @Override
    public String[] getEntryColunms() {

        return new String[]{"id", "rally_id", "rally_leader_id", "rally_leader_pos", "rally_soldier_num", "rally_target_id", "rally_target_build", "rally_target_pos", "rally_target_reinforce",
                "rally_start_time", "rally_cancel_time", "rally_type"};
    }

    @Override
    public Object[] getEntryColunmValues() {

        return new Object[]{this.id, this.rallyId, this.rallyLeaderId, this.rallyLeaderPos, this.rallySoldierNum, this.rallyTargetId, this.rallyTargetBuild, this.rallyTargetPos,
                this.rallyTargetReinforce, this.rallyStartTime, this.rallyCancelTime, this.rallyType};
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

        return new String[]{"id"};
    }

    @Override
    public String[] getIncrementColunmNames() {

        return null;
    }

    @Override
    public String getEntryTableName() {

        return EntryTableName;
    }

    public void setRallyId(long rallyId) {
        this.rallyId = rallyId;
    }

    public void setRallyLeaderId(long rallyLeaderId) {
        this.rallyLeaderId = rallyLeaderId;
    }

    public void setRallyLeaderPos(long rallyLeaderPos) {
        this.rallyLeaderPos = rallyLeaderPos;
    }

    public void setRallySoldierNum(long rallySoldierNum) {
        this.rallySoldierNum = rallySoldierNum;
    }

    public void setRallyTargetId(long rallyTargetId) {
        this.rallyTargetId = rallyTargetId;
    }

    public void setRallyTargetBuild(long rallyTargetBuild) {
        this.rallyTargetBuild = rallyTargetBuild;
    }

    public void setRallyTargetPos(long rallyTargetPos) {
        this.rallyTargetPos = rallyTargetPos;
    }

    public void setRallyTargetReinforce(long rallyTargetReinforce) {
        this.rallyTargetReinforce = rallyTargetReinforce;
    }

    public void setRallyStartTime(long rallyStartTime) {
        this.rallyStartTime = rallyStartTime;
    }

    public void setRallyCancleTime(long rallyCancleTime) {
        this.rallyCancelTime = rallyCancleTime;
    }

    public void setRallyType(int rallyType) {
        this.rallyType = rallyType;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getRallyId() {
        return rallyId;
    }

    public long getRallyLeaderId() {
        return rallyLeaderId;
    }

    public long getRallyLeaderPos() {
        return rallyLeaderPos;
    }

    public long getRallySoldierNum() {
        return rallySoldierNum;
    }

    public long getRallyTargetId() {
        return rallyTargetId;
    }

    public long getRallyTargetBuild() {
        return rallyTargetBuild;
    }

    public long getRallyTargetPos() {
        return rallyTargetPos;
    }

    public long getRallyTargetReinforce() {
        return rallyTargetReinforce;
    }

    public long getRallyStartTime() {
        return rallyStartTime;
    }

    public long getRallyCancleTime() {
        return rallyCancelTime;
    }

    public int getRallyType() {
        return rallyType;
    }

    @Override
    public boolean isArrayElement() {

        return false;
    }

    @Override
    public long[] getOwners() {

        return new long[]{this.id};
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

        return this.id;
    }
}
