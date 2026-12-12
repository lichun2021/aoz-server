package com.camelgames.alliancebattleserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.AlliBattleSyncType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "g_bf_w")
public class GlobalBattleFieldWar extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -1985730283330270450L;

    public static final String EntryTableName = "global_battle_field_war";

    private long id;
    private AlliBattleSyncType warType;
    private long leftAllianceId;
    private long rightAllianceId;
    private int createServerId;
    private long startTime;
    private long finishTime;

    transient private Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        warType = IdEnum.get(AlliBattleSyncType.class, rs.getInt("war_type"));
        leftAllianceId = rs.getLong("left_alliance_id");
        rightAllianceId = rs.getLong("right_alliance_id");
        createServerId = rs.getInt("create_server_id");
        this.startTime = rs.getLong("start_time");
        this.finishTime = rs.getLong("finish_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "war_type", "left_alliance_id", "right_alliance_id", "create_server_id", "start_time", "finish_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, warType.id(), leftAllianceId, rightAllianceId, createServerId, this.startTime, this.finishTime };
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

    public AlliBattleSyncType getWarType() {
        return warType;
    }

    public void setWarType(AlliBattleSyncType warType) {
        this.warType = warType;
    }

    public long getLeftAllianceId() {
        return leftAllianceId;
    }

    public void setLeftAllianceId(long leftAllianceId) {
        this.leftAllianceId = leftAllianceId;
    }

    public long getRightAllianceId() {
        return rightAllianceId;
    }

    public void setRightAllianceId(long rightAllianceId) {
        this.rightAllianceId = rightAllianceId;
    }

    public int getCreateServerId() {
        return createServerId;
    }

    public void setCreateServerId(int createServerId) {
        this.createServerId = createServerId;
    }

    public long getStartTime() {
        return startTime;
    }

    public GlobalBattleFieldWar setStartTime(long startTime) {
        this.startTime = startTime;
        return this;
    }

    public long getFinishTime() {
        return finishTime;
    }

    public GlobalBattleFieldWar setFinishTime(long finishTime) {
        this.finishTime = finishTime;
        return this;
    }

    public long oneHourBeforeWar() {
        return this.startTime - Time.Hour;
    }

    public long oneHourAfterWar() {
        return this.finishTime + Time.Hour;
    }

    @Override
    public OwnerType getOwnerType() {
        // TODO Auto-generated method stub
        return null;
    }

}
