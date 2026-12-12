package com.camelgames.doomsdayserver.bean.kingdomwar;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.JsonUtils;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "king_m")
public class KingdomMember extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -4389413619927631006L;

    public static final String EntryTableName = "kingdom_member";

    public static final int DefaultRank = 0;

    public static final long DefaultUser = 0L;
    
    public static final int waitMaxSize = 3;

    private long id;
    private long warId;
    private long userId;
    private int gid; // 0表示没有职位 , 1指国王
    private int appointmentTime;
    private List<Long> waitList = Lists.newArrayList();
    
    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.warId = rs.getLong("war_id");
        this.userId = rs.getLong("user_id");
        this.gid = rs.getInt("gid");
        this.appointmentTime = rs.getInt("appointment_time");
        this.waitList = GameUtility.convertStringToList(rs.getString("wait_list"), Long.class);
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "war_id", "user_id", "gid", "appointment_time", "wait_list" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.warId, this.userId, this.gid, this.appointmentTime, GameUtility.convertListToString(this.waitList) };
    }

    @Override
    public Object[] getOldColumnValue() {
        return this.oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = null;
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

    public int getAppointmentTime() {
        return appointmentTime;
    }

    public void setAppointmentTime(int appointmentTime) {
        this.appointmentTime = appointmentTime;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public int getNextAppointmentTime() {
        return this.appointmentTime + GlobalConf.instance.getChangeKingdomMemberCD();
    }

    public List<Long> getWaitList() {
        return waitList;
    }

    public void setWaitList(List<Long> waitList) {
        this.waitList = waitList;
    }
    
    public void clearWaitList() {
        this.waitList = Lists.newArrayList();
        this.appointmentTime = 0;
    }

    @Override
    public String toString() {
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("id", id);
        map.put("warId", warId);
        map.put("userId", userId);
        map.put("gid", gid);
        map.put("appointmentTime", appointmentTime);
        map.put("waitList", waitList);
        return JsonUtils.toString(map);
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }
}
