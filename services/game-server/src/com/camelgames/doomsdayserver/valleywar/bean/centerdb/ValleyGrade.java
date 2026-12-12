package com.camelgames.doomsdayserver.valleywar.bean.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

/**
 * @author Liguoping
 *
 *         联盟分组情况
 * 
 */
@CacheAnnotation(prefix = "valley_grade")
public class ValleyGrade extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "valley_grade";

    private long id;
    private long allianceId;
    private long actId;
    private int grade; // 进阶等级 1:小组赛 2:32强 3:16强 4:8强 5:4强 6:决赛 7:冠军
    private int groupId; // 小组赛分组id 1-16
    private int finalGroupId; // 淘汰赛分组id 1-16
    private int alliGroup; // 服务器分组 配置
    private int serverId;
    
    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.allianceId = rs.getInt("alli_id");
        this.actId = rs.getLong("act_id");
        this.grade = rs.getInt("grade");
        this.groupId = rs.getInt("group_id");
        this.finalGroupId = rs.getInt("final_group_id");
        this.alliGroup = rs.getInt("alli_group");
        this.serverId = rs.getInt("server_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "alli_id", "act_id", "grade", "group_id", "final_group_id", "alli_group", "server_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.allianceId, this.actId, this.grade, this.groupId, this.finalGroupId, this.alliGroup, this.serverId };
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
        return new String[] { "act_id" };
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
        return new long[] { this.actId };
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

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public long getActId() {
        return actId;
    }

    public void setActId(long actId) {
        this.actId = actId;
    }

    public int getGrade() {
        return grade;
    }

    public void setGrade(int grade) {
        this.grade = grade;
    }

    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public int getFinalGroupId() {
        return finalGroupId;
    }

    public void setFinalGroupId(int finalGroupId) {
        this.finalGroupId = finalGroupId;
    }

    public int getAlliGroup() {
        return alliGroup;
    }

    public void setAlliGroup(int alliGroup) {
        this.alliGroup = alliGroup;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }
}
