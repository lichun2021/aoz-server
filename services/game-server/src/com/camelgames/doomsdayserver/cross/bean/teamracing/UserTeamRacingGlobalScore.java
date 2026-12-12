package com.camelgames.doomsdayserver.cross.bean.teamracing;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;


@CacheAnnotation(prefix = "user_team_racing_g_s")
public class UserTeamRacingGlobalScore extends EntryObject implements SqlObject {
    public static final String EntryTableName = "user_team_racing_global_score";
    private static final long serialVersionUID = -4906423577831954567L;

    protected long id;
    protected long activityId;
    protected int groupId;
    protected long userId;
    protected String userName;
    protected int serverId;
    protected long score;
    protected long allianceId;
    protected String allianceShortName;
    protected String alliFullName;
    protected long addTime;
    protected int curMotorColor;
    protected int curMotorLv;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.activityId = rs.getLong("activity_id");
        this.groupId = rs.getInt("group_id");
        this.userId = rs.getLong("user_id");
        this.userName = rs.getString("user_name");
        this.serverId = rs.getInt("server_id");
        this.score = rs.getLong("score");
        this.allianceId = rs.getLong("alliance_id");
        this.allianceShortName = rs.getString("alli_short_name");
        this.alliFullName = rs.getString("alli_full_name");
        this.addTime = rs.getLong("add_time");
        this.curMotorColor = rs.getInt("cur_motor_color");
        this.curMotorLv = rs.getInt("cur_motor_lv");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"id", "activity_id", "group_id", "user_id", "user_name", "server_id", "score", "alliance_id", "alli_short_name", "alli_full_name", "add_time", "cur_motor_color", "cur_motor_lv"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{this.id, this.activityId, this.groupId, this.userId, this.userName, this.serverId, this.score, this.allianceId, this.allianceShortName, this.alliFullName, this.addTime, this.curMotorColor, this.curMotorLv};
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
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[]{this.id};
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

    public long getId() {
        return id;
    }


    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public long getScore() {
        return score;
    }

    public void setScore(long score) {
        this.score = score;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public String getAllianceShortName() {
        return allianceShortName;
    }

    public void setAllianceShortName(String allianceShortName) {
        this.allianceShortName = allianceShortName;
    }

    public long getAddTime() {
        return addTime;
    }

    public void setAddTime(long addTime) {
        this.addTime = addTime;
    }

    public String getAlliFullName() {
        return alliFullName;
    }

    public void setAlliFullName(String alliFullName) {
        this.alliFullName = alliFullName;
    }

    public int getCurMotorColor() {
        return curMotorColor;
    }

    public void setCurMotorColor(int curMotorColor) {
        this.curMotorColor = curMotorColor;
    }

    public int getCurMotorLv() {
        return curMotorLv;
    }

    public void setCurMotorLv(int curMotorLv) {
        this.curMotorLv = curMotorLv;
    }
}
