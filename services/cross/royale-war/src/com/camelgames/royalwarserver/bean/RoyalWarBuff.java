package com.camelgames.royalwarserver.bean;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.RoyalWarStatus;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "royal_war_buff")
public class RoyalWarBuff extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -7120254335691776996L;

    public static final String EntryTableName = "royal_war_buff";

    private long id;
    private long userId;
    private long warId;
    private RoyalWarStatus status = RoyalWarStatus.Fight1S1;
    private int gid;
    private int level;
    private int count;
    private long expireTime;
    private String fromUserName;
    private String fromAllianceName;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.warId = rs.getLong("war_id");
        this.status = IdEnum.get(RoyalWarStatus.class, rs.getInt("status"));
        this.gid = rs.getInt("gid");
        this.level = rs.getInt("level");
        this.count = rs.getInt("count");
        this.expireTime = rs.getLong("expire_time");
        this.fromUserName = rs.getString("from_user_name");
        this.fromAllianceName = rs.getString("from_alliance_name");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "war_id", "status", "gid", "level", "count", "expire_time" ,"from_user_name","from_alliance_name"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.warId, this.status.id(), this.gid, this.level, this.count, this.expireTime ,this.fromUserName ,this.fromAllianceName};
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
        return OwnerType.None;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public long getId() {
        return id;
    }

    public int getGid() {
        return gid;
    }

    public int getLevel() {
        return level;
    }

    public long getExpireTime() {
        return expireTime;
    }
    
    public int getExpireTimeInt() {
        return (int) (this.expireTime / 1000);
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

    public void setExpireTime(long expireTime) {
        this.expireTime = expireTime;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }
    
    public String getFromUserName() {
        return fromUserName;
    }

    public void setFromUserName(String fromUserName) {
        this.fromUserName = fromUserName;
    }
    
    public String getFromAllianceName() {
        return fromAllianceName;
    }

    public void setFromAllianceName(String fromAllianceName) {
        this.fromAllianceName = fromAllianceName;
    }

    public boolean isExpired() {
        return Time.nowLong() >= this.expireTime;
    }

    public int getTimeLeft() {
        return (int) ((this.expireTime - Time.nowLong()) / Time.Second);
    }

    public RoyalWarStatus getStatus() {
        return status;
    }

    public void setStatus(RoyalWarStatus status) {
        this.status = status;
    }
    
    public boolean isTakeEffect() {
        return this.expireTime > Time.nowLong();
    }
}
