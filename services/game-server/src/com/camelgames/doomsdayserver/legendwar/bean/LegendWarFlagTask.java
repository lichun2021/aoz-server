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

@CacheAnnotation(prefix = "legend_war_flag_task")
public class LegendWarFlagTask extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "legend_war_flag_task";

    protected long id;
    protected long userId;
    protected long warId;
    protected LegendWarStatus status = LegendWarStatus.Fight1;
    protected long current;
    protected long max;
    protected int reward;
    protected int serverId;
    protected int mailTip; // 是否发送邮件奖励
    protected int cityLevel;
    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.warId = rs.getLong("war_id");
        this.status = IdEnum.get(LegendWarStatus.class, rs.getInt("status"));
        this.current = rs.getLong("current");
        this.max = rs.getLong("max");
        this.reward = rs.getInt("reward");
        this.serverId = rs.getInt("server_id");
        this.mailTip = rs.getInt("mail_tip");
        this.cityLevel = rs.getInt("city_level");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "war_id", "status", "current", "max", "reward", "server_id", "mail_tip", "city_level" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.warId, this.status.id(), this.current, this.max, this.reward, this.serverId, this.mailTip, this.cityLevel };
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
        return new String[] { "user_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] { "current", "reward" };
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.userId };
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

    public long getUserId() {
        return userId;
    }

    public long getWarId() {
        return warId;
    }

    public LegendWarStatus getStatus() {
        return status;
    }

    public long getCurrent() {
        return current;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public void setStatus(LegendWarStatus status) {
        this.status = status;
    }

    public void setCurrent(long current) {
        this.current = current;
    }

    public long getMax() {
        return max;
    }

    public int getReward() {
        return reward;
    }

    public void setMax(long max) {
        this.max = max;
    }

    public void setReward(int reward) {
        this.reward = reward;
    }

    public void addScore(long addScore) {
        this.current += addScore;
    }

    public void addReward() {
        this.reward = Time.nowInt();
        this.mailTip = 1;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public int getMailTip() {
        return mailTip;
    }

    public void setMailTip(int mailTip) {
        this.mailTip = mailTip;
    }

    public int getCityLevel() {
        return cityLevel;
    }

    public void setCityLevel(int cityLevel) {
        this.cityLevel = cityLevel;
    }

}
