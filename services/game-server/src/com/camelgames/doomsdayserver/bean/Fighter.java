package com.camelgames.doomsdayserver.bean;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.FighterStatus;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "fighter")
public class Fighter extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -7887034253752411025L;

    private long id;
    private long userId;
    private int number; // 编号, 0,1,2,3,4五架
    private String name;
    private int gid;
    private FighterStatus status;
    private int level;
    private int Xp;
    private int advance; // 大阶级
    private int advanceNum; // 小阶级
    private long lastResetTime;
    private int nextNameResetTime;
    private long troopId;
    private int wearSkinGid;
    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        userId = rs.getLong("user_id");
        number = rs.getInt("number");
        name = rs.getString("name");
        gid = rs.getInt("gid");
        status = IdEnum.get(FighterStatus.class, rs.getInt("status"));
        level = rs.getInt("level");
        Xp = rs.getInt("xp");
        advance = rs.getInt("advance");
        advanceNum = rs.getInt("advance_num");
        lastResetTime = rs.getLong("last_reset_time");
        nextNameResetTime = rs.getInt("next_name_reset_time");
        troopId = rs.getLong("troop_id");
        wearSkinGid = rs.getInt("wear_skin_gid");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "number", "name", "gid", "status", "level", "xp", "advance", "advance_num", "last_reset_time", "next_name_reset_time", "troop_id", "wear_skin_gid" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.number, this.name, this.gid, this.status.id(), this.level, this.Xp, this.advance, this.advanceNum, this.lastResetTime, this.nextNameResetTime, this.troopId, this.wearSkinGid };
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
        return "fighter";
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
    public OwnerType getOwnerType() {
        return OwnerType.User;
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

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getXp() {
        return Xp;
    }

    public void setXp(int xp) {
        Xp = xp;
    }

    public int getAdvance() {
        return advance;
    }

    public void setAdvance(int advance) {
        this.advance = advance;
    }

    public int getAdvanceNum() {
        return advanceNum;
    }

    public void setAdvanceNum(int advanceNum) {
        this.advanceNum = advanceNum;
    }

    public long getTroopId() {
        return troopId;
    }

    public void setTroopId(long troopId) {
        this.troopId = troopId;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public FighterStatus getStatus() {
        return status;
    }

    public void setStatus(FighterStatus status) {
        this.status = status;
    }

    public boolean isActive() {
        return status == FighterStatus.active;
    }

    public boolean isIdle() {
        return troopId == 0;
    }

    public long getLastResetTime() {
        return lastResetTime;
    }

    public void setLastResetTime(long lastResetTime) {
        this.lastResetTime = lastResetTime;
    }

    public int getNextNameResetTime() {
        return nextNameResetTime;
    }

    public void setNextNameResetTime(int nextNameResetTime) {
        this.nextNameResetTime = nextNameResetTime;
    }

    public int getWearSkinGid() {
        return wearSkinGid;
    }

    public void setWearSkinGid(int wearSkinGid) {
        this.wearSkinGid = wearSkinGid;
    }
}
