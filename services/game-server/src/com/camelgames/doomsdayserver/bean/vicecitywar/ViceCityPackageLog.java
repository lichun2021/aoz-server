package com.camelgames.doomsdayserver.bean.vicecitywar;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.JsonUtils;

@CacheAnnotation(prefix = "vice_p_l")
public class ViceCityPackageLog extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -4389413619827631006L;

    public static final String EntryTableName = "vicecity_package_log";

    private long id;
    private long warId;
    private long userId;
    private int gid;
    private int useTime;
    private long chiefId;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.warId = rs.getLong("war_id");
        this.userId = rs.getLong("user_id");
        this.gid = rs.getInt("gid");
        this.useTime = rs.getInt("use_time");
        this.chiefId = rs.getLong("chief_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "war_id", "user_id", "gid", "use_time" ,"chief_id"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.warId, this.userId, this.gid, this.useTime ,this.chiefId};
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
        return new String[] { "war_id" };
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
        return new long[] { this.warId };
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

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public int getUseTime() {
        return useTime;
    }

    public void setUseTime(int useTime) {
        this.useTime = useTime;
    }
    
    public long getChiefId() {
        return chiefId;
    }

    public void setChiefId(long chiefId) {
        this.chiefId = chiefId;
    }


    @Override
    public String toString() {
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("id", id);
        map.put("warId", warId);
        map.put("userId", userId);
        map.put("gid", gid);
        map.put("useTime", useTime);
        map.put("chiefId", chiefId);
        return JsonUtils.toString(map);
    }
    
    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }
}