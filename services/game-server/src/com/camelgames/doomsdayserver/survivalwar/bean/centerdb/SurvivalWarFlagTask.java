package com.camelgames.doomsdayserver.survivalwar.bean.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.SurvivalTaskStatus;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "survival_war_flag_task_")
public class SurvivalWarFlagTask extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "survival_war_flag_task";

    private long id;
    private long warId;
    private long userId;
    private int serverId;
    private long cur;
    private long max;
    private SurvivalTaskStatus status = SurvivalTaskStatus.Init;
    private int cityLvl;
    private int roundId;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.warId = rs.getLong("war_id");
        this.userId = rs.getLong("user_id");
        this.serverId = rs.getInt("server_id");
        this.cur = rs.getLong("cur");
        this.max = rs.getLong("max");
        this.status = IdEnum.get(SurvivalTaskStatus.class, rs.getInt("task_status"));
        this.cityLvl = rs.getInt("city_lvl");
        this.roundId = rs.getInt("round_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] {
                "id", "war_id", "user_id", "server_id", "cur", "max", "task_status", "city_lvl", "round_id"
        };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {
                this.id, this.warId, this.userId, this.serverId, this.cur, this.max, this.status.id(), this.cityLvl, this.roundId
        };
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
        return new String[] {"user_id"};
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] {"cur"};
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] {userId};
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

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public long getCur() {
        return cur;
    }

    public void setCur(long cur) {
        this.cur = cur;
    }

    public long getMax() {
        return max;
    }

    public void setMax(long max) {
        this.max = max;
    }

    public SurvivalTaskStatus getStatus() {
        return status;
    }

    public void setStatus(SurvivalTaskStatus status) {
        this.status = status;
    }

    public void addGoal(long addGoal) {
        if (this.status != SurvivalTaskStatus.Init) {
            return;
        }
        this.cur = this.cur + addGoal;
        if (this.cur >= this.max) {
            this.status = SurvivalTaskStatus.Finish;
        }
    }

    public int getCityLvl() {
        return cityLvl;
    }

    public void setCityLvl(int cityLvl) {
        this.cityLvl = cityLvl;
    }

    public int getRoundId() {
        return roundId;
    }

    public void setRoundId(int roundId) {
        this.roundId = roundId;
    }
}
