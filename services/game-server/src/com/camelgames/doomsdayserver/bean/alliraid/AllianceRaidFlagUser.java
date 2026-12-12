package com.camelgames.doomsdayserver.bean.alliraid;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Maps;

@CacheAnnotation(prefix = "alli_r_f_u")
public class AllianceRaidFlagUser extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "alliance_raid_flag_user";

    private long id;
    private long warId;
    private long userId;
    private long allianceId;
    private boolean protect;
    private boolean settle;
    private Map<Integer, Integer> killMap = Maps.newHashMap();
    private int winCount;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.warId = rs.getLong("war_id");
        this.userId = rs.getLong("user_id");
        this.allianceId = rs.getLong("alliance_id");
        this.protect = rs.getBoolean("protect");
        this.settle = rs.getBoolean("settle");
        this.killMap = GameUtility.parseTypeCountStringToMap(rs.getString("kill_map"));
        this.winCount = rs.getInt("win_count");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "war_id", "user_id", "alliance_id", "protect", "settle", "kill_map", "win_count" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.warId, this.userId, this.allianceId, this.protect, this.settle, GameUtility.parseTypeCountMapToString(this.killMap), this.winCount };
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

    public long getWarId() {
        return warId;
    }

    public long getUserId() {
        return userId;
    }

    public boolean isProtect() {
        return protect;
    }

    public boolean isSettle() {
        return settle;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setProtect(boolean protect) {
        this.protect = protect;
    }

    public void setSettle(boolean settle) {
        this.settle = settle;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public Map<Integer, Integer> getKillMap() {
        return Maps.newHashMap(killMap);
    }

    public void setKillMap(Map<Integer, Integer> killMap) {
        this.killMap = killMap;
    }

    public int getWinCount() {
        return winCount;
    }

    public void setWinCount(int winCount) {
        this.winCount = winCount;
    }

    public void addKillSolider(Map<Integer, Integer> map) {
        if (map == null) {
            return;
        }
        for (Integer gid : map.keySet()) {
            if (!killMap.containsKey(gid)) {
                killMap.put(gid, map.get(gid));
            } else {
                killMap.put(gid, killMap.get(gid) + map.get(gid));
            }
        }
    }

    public void addWinCount() {
        this.winCount++;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }
}
