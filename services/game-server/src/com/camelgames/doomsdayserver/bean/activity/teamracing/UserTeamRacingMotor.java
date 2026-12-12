package com.camelgames.doomsdayserver.bean.activity.teamracing;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamRacingMotor;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

/**
 * @Title: UserTeamRacingMotor
 * @ClassName: com.camelgames.doomsdayserver.bean.activity.teamracing.UserTeamRacingMotor.java
 * @Description: 用户车型
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-06-18
 */
@CacheAnnotation(prefix = "user_team_racing_motor_", merge = true, transfer = true)
public class UserTeamRacingMotor extends EntryObject implements SqlObject {

    public static final String EntryTableName = "user_team_racing_motor_info";
    private static final long serialVersionUID = 7302802710622033728L;

    long id;
    long activityId;
    long userId;
    int confId;
    int gid;
    int level = -1;
    int color;
    int xp;
    float oil;
    float speed;
    boolean used;
    float growOil;
    float growSpeed;
    boolean isNew = true;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        activityId = rs.getLong("activity_id");
        userId = rs.getLong("user_id");
        confId = rs.getInt("conf_id");
        gid = rs.getInt("gid");
        level = rs.getInt("level");
        color = rs.getInt("color");
        xp = rs.getInt("xp");
        oil = rs.getFloat("oil");
        speed = rs.getFloat("speed");
        used = rs.getBoolean("used");
        growOil = rs.getFloat("grow_oil");
        growSpeed = rs.getFloat("grow_speed");
        isNew = rs.getBoolean("is_new");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"id", "activity_id", "user_id", "conf_id", "gid", "level", "color", "xp", "oil", "speed", "used", "grow_oil", "grow_speed",
                "is_new"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{id, activityId, userId, confId, gid, level, color, xp, oil, speed, used, growOil, growSpeed, isNew};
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
        return new String[]{"user_id"};
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[]{userId};
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public long getId() {
        return id;
    }

    public int getGid() {
        return gid;
    }

    public int
    getLevel() {
        return level;
    }

    public int getColor() {
        return color;
    }

    public int getXp() {
        return xp;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public void setColor(int color) {
        this.color = color;
    }

    public void setXp(int xp) {
        this.xp = xp;
    }

    public boolean isUsed() {
        return used;
    }

    public void setUsed(boolean used) {
        this.used = used;
    }

    public int getConfId() {
        return confId;
    }

    public void setConfId(int confId) {
        this.confId = confId;
    }

    public boolean isNew() {
        return isNew;
    }

    public void setNew(boolean isNew) {
        this.isNew = isNew;
    }

    public ViewTeamRacingMotor toView() {
        ViewTeamRacingMotor view = new ViewTeamRacingMotor();
        view.id = id;
        view.confId = this.confId;
        view.gid = gid;
        view.level = level;
        view.color = color;
        view.xp = xp;
        view.oil = oil;
        view.speed = speed;
        view.used = used;
        view.growOil = growOil;
        view.growSpeed = growSpeed;
        view.newMotor = this.isNew ? 1 : 0;
        return view;
    }

    public float getOil() {
        return oil;
    }

    public void setOil(float oil) {
        this.oil = oil;
    }

    public float getSpeed() {
        return speed;
    }

    public void setSpeed(float speed) {
        this.speed = speed;
    }

    public float getGrowOil() {
        return growOil;
    }

    public void setGrowOil(float growOil) {
        this.growOil = growOil;
    }

    public float getGrowSpeed() {
        return growSpeed;
    }

    public void setGrowSpeed(float growSpeed) {
        this.growSpeed = growSpeed;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }
}