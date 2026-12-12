package com.camelgames.doomsdayserver.threekingdom.bean.centerdb;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Objects;

/**
 *
 *         联盟分组情况
 * 
 */
@CacheAnnotation(prefix = "three_kingdom_grade")
public class ThreeKingdomGrade extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "three_kingdom_grade";

    private long id;
    private long allianceId;
    private long actId;
    private int grade; // 进阶等级 1.小组赛,2:积分赛
    private int groupId; // 小组赛分组id 1-9
    private int finalGroupId; // 积分赛分组id 1-16
    private int alliGroup; // 服务器分组 配置
    private int serverId;
    private int finalScore;
    
    private transient Object[] oldColumnValue;

    public ThreeKingdomGrade() {
    }

    public ThreeKingdomGrade(long id, long allianceId, long actId, int grade, int groupId, int finalGroupId, int alliGroup, int serverId, int finalScore) {
        this.id = id;
        this.allianceId = allianceId;
        this.actId = actId;
        this.grade = grade;
        this.groupId = groupId;
        this.finalGroupId = finalGroupId;
        this.alliGroup = alliGroup;
        this.serverId = serverId;
        this.finalScore = finalScore;
    }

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
        finalScore = rs.getInt("final_score");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "alli_id", "act_id", "grade", "group_id", "final_group_id", "alli_group", "server_id","final_score" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.allianceId, this.actId, this.grade, this.groupId, this.finalGroupId, this.alliGroup, this.serverId ,this.finalScore};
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


    public int getFinalScore() {
        return finalScore;
    }

    public void setFinalScore(int finalScore) {
        this.finalScore = finalScore;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(this.allianceId);
    }

    @Override
    public boolean equals(Object obj) {

        if(obj==null || !(obj instanceof ThreeKingdomGrade)){
            return false;
        }
        ThreeKingdomGrade b = (ThreeKingdomGrade) obj;
        return b.getAllianceId() == this.allianceId;
    }
}
