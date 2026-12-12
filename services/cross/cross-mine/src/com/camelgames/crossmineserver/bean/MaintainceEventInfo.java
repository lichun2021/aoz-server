package com.camelgames.crossmineserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.MessageFormat;
import java.util.Date;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.CrossMineMaintainceType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "maintaince_event")
public class MaintainceEventInfo extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "maintaince_event";

    private long id;
    private long startTime;
    private long finishTime;
    private boolean harvestFarm;
    private long harvestTime;

    //-1表示所有服务器
    private int serverId;
    private int eventType;
    private boolean valid;
    private int mineServerId;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.startTime = rs.getLong("start_time");
        this.finishTime = rs.getLong("finish_time");
        this.harvestFarm = rs.getBoolean("harvest_farm");
        this.harvestTime = rs.getLong("harvest_time");
        this.serverId = rs.getInt("server_id");
        this.eventType = rs.getInt("event_type");
        this.valid = rs.getBoolean("valid");
        this.mineServerId = rs.getInt("mine_server_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "start_time", "finish_time", "harvest_farm", "harvest_time", "server_id", "event_type", "valid", "mine_server_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.startTime, this.finishTime, this.harvestFarm, this.harvestTime, this.serverId, this.eventType, this.valid,
                mineServerId };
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
        return new String[] { "" };
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.id };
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

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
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

    public long getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(long finishTime) {
        this.finishTime = finishTime;
    }

    public boolean isHarvestFarm() {
        return harvestFarm;
    }

    public void setHarvestFarm(boolean harvestFarm) {
        this.harvestFarm = harvestFarm;
    }

    public long getHarvestTime() {
        return harvestTime;
    }

    public void setHarvestTime(long harvestTime) {
        this.harvestTime = harvestTime;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public int getEventType() {
        return eventType;
    }

    public void setEventType(int eventType) {
        this.eventType = eventType;
    }

    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
    }

    public String toDebugStr() {
        return MessageFormat.format(
                "id:{0,number,#},  开始时间:{1,date,yyyy-MM-dd HH:mm:ss},  结束时间:{2,date, yyyy-MM-dd HH:mm:ss}, 类型:{3}, 是否自动收获: {4}, 影响服务器编号(-1表示所有服务器):{5}",
                new Object[] { this.id, new Date(this.startTime), new Date(this.finishTime), IdEnum.tryGet(CrossMineMaintainceType.class, this.eventType),
                        this.harvestFarm, this.serverId });
    }

    public int getMineServerId() {
        return mineServerId;
    }

    public void setMineServerId(int mineServerId) {
        this.mineServerId = mineServerId;
    }

}
