package com.camelgames.doomsdayserver.expeditionwar.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

/**
 * 这个表中的数据属于手动添加,新远征功能开到多少服务器,手动打开开关
 */
@CacheAnnotation(prefix = "expedition_server_info_ext_")
public class ExpeditionServerInfoExt extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "expedition_server_info_ext";

    private int id;
    private boolean openExpedition;
    /**
     * 首次开启这个远征的时间,这个特别重要,所有服务器都要一样,同时只能手动去修改这个记录, 以服务器时间周一为一周开始, 具体参考
     * CrossKingdomWarTimeManager.monday() 记录循环开始时, 第一场本服王城战的周一那个时刻
     */
    private long loopStartTime;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getInt("id");
        this.openExpedition = rs.getBoolean("open_expedition");
        this.loopStartTime = rs.getLong("loop_start_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "open_expedition", "loop_start_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.openExpedition, this.loopStartTime };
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
        return new long[] { this.id };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = (int) id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public boolean isOpenExpedition() {
        return openExpedition;
    }

    public void setOpenExpedition(boolean openExpedition) {
        this.openExpedition = openExpedition;
    }

    public long getLoopStartTime() {
        return loopStartTime;
    }

    public void setLoopStartTime(long loopStartTime) {
        this.loopStartTime = loopStartTime;
    }

}