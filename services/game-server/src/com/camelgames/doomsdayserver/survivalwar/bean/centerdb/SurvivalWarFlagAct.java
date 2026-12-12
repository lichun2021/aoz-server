package com.camelgames.doomsdayserver.survivalwar.bean.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "survival_war_flag_act_")
public class SurvivalWarFlagAct extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "survival_war_flag_act";

    private long id;
    private long warTime;
    private int serverId;
    private long weekStart;
    private long registerStart;
    private long matchStart;
    private long fightStart;
    private int reg;
    private long confId;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.warTime = rs.getLong("war_time");
        this.serverId = rs.getInt("server_id");
        this.weekStart = rs.getLong("week_start");
        this.registerStart = rs.getLong("register_start");
        this.matchStart = rs.getLong("match_start");
        this.fightStart = rs.getLong("fight_start");
        this.reg = rs.getInt("reg");
        this.confId = rs.getLong("conf_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "war_time", "server_id", "week_start", "register_start", "match_start", "fight_start", "reg", "conf_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.warTime, this.serverId, this.weekStart, this.registerStart, this.matchStart, this.fightStart, this.reg, this.confId };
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
        return new String[] { "war_time" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] { "reg" };
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.warTime };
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

    public long getWarTime() {
        return warTime;
    }

    public int getServerId() {
        return serverId;
    }

    public long getWeekStart() {
        return weekStart;
    }

    public long getRegisterStart() {
        return registerStart;
    }

    public long getMatchStart() {
        return matchStart;
    }

    public int getReg() {
        return reg;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setWarTime(long warTime) {
        this.warTime = warTime;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public void setWeekStart(long weekStart) {
        this.weekStart = weekStart;
    }

    public void setRegisterStart(long registerStart) {
        this.registerStart = registerStart;
    }

    public void setMatchStart(long matchStart) {
        this.matchStart = matchStart;
    }

    public void setReg(int reg) {
        this.reg = reg;
    }

    public long getConfId() {
        return confId;
    }

    public void setConfId(long confId) {
        this.confId = confId;
    }

    public long getFightStart() {
        return fightStart;
    }

    public void setFightStart(long fightStart) {
        this.fightStart = fightStart;
    }

}