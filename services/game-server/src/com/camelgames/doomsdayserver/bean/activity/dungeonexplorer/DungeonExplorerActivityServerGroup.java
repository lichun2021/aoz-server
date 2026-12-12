package com.camelgames.doomsdayserver.bean.activity.dungeonexplorer;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

/**
 * @Title: DungeonExplorerActivityServerGroup
 * @ClassName: com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.DungeonExplorerActivityServerGroup.java
 * @Description: 真实的服务器分组数据
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 20-12-05
 */
@CacheAnnotation(prefix = "user_dungeon_explorer_")
public class DungeonExplorerActivityServerGroup extends EntryObject implements SqlObject {

    public static final String EntryTableName = "dungeon_explorer_server_group";
    private static final long serialVersionUID = 911480587598955942L;

    private long id;

    private Long actId;

    private int serverId;

    private int groupId;

    private int period;

    private int createTimeInt;

    transient private Object[] oldColumnValue;


    public DungeonExplorerActivityServerGroup() {
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[]{this.actId};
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
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"id", "act_id", "server_id", "group_id", "period", "create_time_int"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{id, actId, serverId, groupId, period, createTimeInt};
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
        return new String[]{"act_id"};
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[]{"id"};
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.actId = rs.getLong("act_id");
        this.serverId = rs.getInt("server_id");
        this.groupId = rs.getInt("group_id");
        this.period = rs.getInt("period");
        this.createTimeInt = rs.getInt("create_time_int");
    }

    public long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getActId() {
        return actId;
    }

    public void setActId(Long actId) {
        this.actId = actId;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public int getPeriod() {
        return period;
    }

    public void setPeriod(int period) {
        this.period = period;
    }

    public int getCreateTimeInt() {
        return createTimeInt;
    }

    public void setCreateTimeInt(int createTimeInt) {
        this.createTimeInt = createTimeInt;
    }

    @Override
    public String toString() {
        return "DungeonExplorerActivityServerGroup{" +
                "id=" + id +
                ", actId=" + actId +
                ", serverId=" + serverId +
                ", groupId=" + groupId +
                ", period=" + period +
                ", createTimeInt=" + createTimeInt +
                '}';
    }
}
