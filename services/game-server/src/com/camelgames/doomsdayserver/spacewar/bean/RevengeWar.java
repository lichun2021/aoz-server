package com.camelgames.doomsdayserver.spacewar.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "revenge_war_")
public class RevengeWar extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "revenge_war";

    private long id;
    private int attackServer;
    private int defendServer;
    private long startTime;
    private int attackDeclared;
    private int defendDeclared;
    private long userId;
    private int createTime = Time.nowInt();

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.attackServer = rs.getInt("atk_svr");
        this.defendServer = rs.getInt("def_svr");
        this.startTime = rs.getLong("start_time");
        this.attackDeclared = rs.getInt("atk_d");
        this.defendDeclared = rs.getInt("def_d");
        this.userId = rs.getLong("user_id");
        this.createTime = rs.getInt("c_t");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "atk_svr", "def_svr", "start_time", "atk_d", "def_d", "user_id", "c_t" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.attackServer, this.defendServer, this.startTime, this.attackDeclared, this.defendDeclared, this.userId, this.createTime };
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
        return new String[] { "atk_svr" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] { "atk_d", "def_d" };
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.attackServer };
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
        return this.id;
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

    public int getAttackServer() {
        return attackServer;
    }

    public void setAttackServer(int attackServer) {
        this.attackServer = attackServer;
    }

    public int getDefendServer() {
        return defendServer;
    }

    public void setDefendServer(int defendServer) {
        this.defendServer = defendServer;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public int getAttackDeclared() {
        return attackDeclared;
    }

    public void setAttackDeclared(int attackDeclared) {
        this.attackDeclared = attackDeclared;
    }

    public int getDefendDeclared() {
        return defendDeclared;
    }

    public void setDefendDeclared(int defendDeclared) {
        this.defendDeclared = defendDeclared;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getCreateTime() {
        return createTime;
    }

    public void setCreateTime(int createTime) {
        this.createTime = createTime;
    }

}
