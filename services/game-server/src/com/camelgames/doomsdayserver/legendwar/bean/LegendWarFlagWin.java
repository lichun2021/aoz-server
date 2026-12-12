package com.camelgames.doomsdayserver.legendwar.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.IdEnum;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.doomsdayserver.GameEnums.LegendWarStatus;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "legend_war_flag_win")
public class LegendWarFlagWin extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -7120254335691776996L;

    public static final String EntryTableName = "legend_war_flag_win";

    private long id;
    private long attacker;
    private long warId;
    private LegendWarStatus status = LegendWarStatus.Fight1;
    private long defender;
    private int loopNum;
    private int time = Time.nowInt();

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.attacker = rs.getLong("attacker");
        this.warId = rs.getLong("war_id");
        this.status = IdEnum.get(LegendWarStatus.class, rs.getInt("status"));
        this.defender = rs.getLong("defender");
        this.time = rs.getInt("time");
        this.loopNum = rs.getInt("loop_num");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "attacker", "war_id", "status", "defender", "time", "loop_num" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.attacker, this.warId, this.status.id(), this.defender, this.time, this.loopNum };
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
        return new String[] { "attacker" };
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
        return new long[] { this.attacker };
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
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public long getId() {
        return id;
    }

    public long getAttacker() {
        return attacker;
    }

    public long getWarId() {
        return warId;
    }

    public LegendWarStatus getStatus() {
        return status;
    }

    public long getDefender() {
        return defender;
    }

    public int getTime() {
        return time;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setAttacker(long attacker) {
        this.attacker = attacker;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public void setStatus(LegendWarStatus status) {
        this.status = status;
    }

    public void setDefender(long defender) {
        this.defender = defender;
    }

    public void setTime(int time) {
        this.time = time;
    }

    public int getLoopNum() {
        return loopNum;
    }

    public void setLoopNum(int loopNum) {
        this.loopNum = loopNum;
    }

}
