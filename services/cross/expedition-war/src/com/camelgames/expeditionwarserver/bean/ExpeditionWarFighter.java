package com.camelgames.expeditionwarserver.bean;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "expedition_war_fighter")
public class ExpeditionWarFighter extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -1805549161068953748L;

    private long id;
    private long gameFighterId;
    private long userId;
    private int number; // 编号, 1,2,3,4,5五架
    private String name;
    private int gid;
    private int level;
    private int advance; // 大阶级
    private int advanceNum; // 小阶级
    private long troopId;
    private int skinGid;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        gameFighterId = rs.getLong("game_fighter_id");
        userId = rs.getLong("user_id");
        number = rs.getInt("number");
        name = rs.getString("name");
        gid = rs.getInt("gid");
        level = rs.getInt("level");
        advance = rs.getInt("advance");
        advanceNum = rs.getInt("advance_num");
        troopId = rs.getLong("troop_id");
        skinGid = rs.getInt("skin_gid");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "game_fighter_id", "user_id", "number", "name", "gid", "level", "advance", "advance_num", "troop_id", "skin_gid" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.gameFighterId, this.userId, this.number, this.name, this.gid, this.level, this.advance, this.advanceNum, this.troopId, this.skinGid };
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

    @Override
    public String getEntryTableName() {
        return "expedition_war_fighter";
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

    public int getAdvance() {
        return advance;
    }

    public void setAdvance(int advance) {
        this.advance = advance;
    }

    public long getTroopId() {
        return troopId;
    }

    public void setTroopId(long troopId) {
        this.troopId = troopId;
    }

    public int getAdvanceNum() {
        return advanceNum;
    }

    public void setAdvanceNum(int advanceNum) {
        this.advanceNum = advanceNum;
    }

    public boolean isIdle() {
        return troopId == 0;
    }

    public long getGameFighterId() {
        return gameFighterId;
    }

    public void setGameFighterId(long gameFighterId) {
        this.gameFighterId = gameFighterId;
    }

    public int getSkinGid() {
        return skinGid;
    }

    public void setSkinGid(int skinGid) {
        this.skinGid = skinGid;
    }
}
