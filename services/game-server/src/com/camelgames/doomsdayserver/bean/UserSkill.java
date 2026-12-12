package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.SkillStatus;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.UserSkillConf;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "user_skill_")
public class UserSkill extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -7120254335691776996L;

    public static final String EntryTableName = "user_skill";

    private long id;
    private long userId;
    private int gid;
    private SkillStatus state = SkillStatus.unlearned;
    private int startTime;
    private int finishTime;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.gid = rs.getInt("gid");
        this.state = IdEnum.get(SkillStatus.class, rs.getInt("state"));
        this.startTime = rs.getInt("start_time");
        this.finishTime = rs.getInt("finish_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "gid", "state", "start_time", "finish_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.gid, this.state.id(), this.startTime, this.finishTime };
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
        return new String[] { "user_id" };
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
        return new long[] { userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public int getStartTime() {
        return startTime;
    }

    public void setStartTime(int startTime) {
        this.startTime = startTime;
    }

    public int getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(int finishTime) {
        this.finishTime = finishTime;
    }

    public SkillStatus getState() {
        return state;
    }

    public void setState(SkillStatus state) {
        this.state = state;
    }

    public void learn() {
        this.state = SkillStatus.learned;
        this.startTime = this.finishTime = 0;
    }

    public void unlearn() {
        this.state = SkillStatus.unlearned;
        this.startTime = this.finishTime = 0;
    }

    public void inBuff() {
        UserSkillConf conf = ConfigManager.getInstance().getUserSkillConfMap().get(gid);

        this.state = SkillStatus.inBuff;
        this.startTime = Time.nowInt();
        this.finishTime = this.startTime + conf.getDuration();
    }

    public void inCD() {
        UserSkillConf conf = ConfigManager.getInstance().getUserSkillConfMap().get(gid);

        this.state = SkillStatus.inCD;
        this.startTime = Time.nowInt();
        this.finishTime = this.startTime + conf.getCd();
    }

    public boolean isUnlearned() {
        return this.state == SkillStatus.unlearned;
    }

    public boolean isLearned() {
        return this.state == SkillStatus.learned;
    }

    public boolean isInBuff() {
        return this.state == SkillStatus.inBuff;
    }

    public boolean isInCD() {
        return this.state == SkillStatus.inCD;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

}