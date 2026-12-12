package com.camelgames.doomsdayserver.cross.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.AllianceBattleRequestOrderType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "aw_r_order")
public class AlliBattleRequestOrder extends EntryObject implements SqlObject {

    /**
     * 
     */
    private static final long serialVersionUID = 2937762646922799594L;
    public static final String EntryTableName = "alli_battle_request_order";
    private long id;
    private long time;
    private int serverId;
    private int action;
    // 0:gameserver执行成功, 1:战斗服确认成功,2:gameserver最终确认
    private AllianceBattleRequestOrderType state;
    
    transient private Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.time = rs.getLong("time");
        this.serverId = rs.getInt("server_id");
        this.action = rs.getInt("action");
        this.state = IdEnum.get(AllianceBattleRequestOrderType.class, rs.getInt("state"));
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] {"id","time","server_id","action","state"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {id,time,serverId,action,state.id()};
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
        return new String[] {"id"};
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
        return new long[] {id};
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id =id;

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

    public long getTime() {
        return time;
    }

    public void setTime(long time) {
        this.time = time;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public int getAction() {
        return action;
    }

    public void setAction(int action) {
        this.action = action;
    }

    public AllianceBattleRequestOrderType getState() {
        return state;
    }

    public void setState(AllianceBattleRequestOrderType state) {
        this.state = state;
    }
    

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }


}
