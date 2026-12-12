package com.camelgames.doomsdayserver.bean.vicecitywar;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.JsonUtils;
import com.google.common.collect.Maps;

@CacheAnnotation(prefix = "vice_city_c")
public class ViceCityChief extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -4389413621992763106L;

    public static final String EntryTableName = "vice_city_chief";
    public static final String DefaultChiefName = "";
    private long id;
    private long warId;
    private long allianceId;
    private long chiefId;
    private String chiefName = DefaultChiefName;
    private int chiefTime;
    private Map<Integer, Integer> packages = Maps.newHashMap();
    private int startTime;
    private int finishTime;
    private int cityGid;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.warId = rs.getLong("war_id");
        this.allianceId = rs.getLong("alliance_id");
        this.chiefId = rs.getLong("chief_id");
        this.chiefTime = rs.getInt("chief_time");
        this.packages = GameUtility.parseTypeCountStringToMap(rs.getString("packages"));
        this.startTime = rs.getInt("start_time");
        this.finishTime = rs.getInt("finish_time");
        this.cityGid = rs.getInt("city_gid");
        this.chiefName = rs.getString("chief_name");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "war_id", "alliance_id", "chief_id", "chief_name", "packages","start_time", "finish_time" ,"city_gid","chief_time"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, this.warId, this.allianceId, this.chiefId, this.chiefName,
                GameUtility.parseTypeCountMapToString(this.packages), this.startTime, this.finishTime ,this.cityGid, this.chiefTime};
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
        return new String[] { "id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.id };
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

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public long getChiefId() {
        return chiefId;
    }

    public void setChiefId(long chiefId) {
        this.chiefId = chiefId;
    }

    public String getChiefName() {
        return chiefName;
    }

    public void setChiefName(String chiefName) {
        this.chiefName = chiefName;
    }

    public int getChiefTime() {
        return chiefTime;
    }

    public void setChiefTime(int chiefTime) {
        this.chiefTime = chiefTime;
    }

    public Map<Integer, Integer> getPackages() {
        return packages;
    }

    public void setPackages(Map<Integer, Integer> packages) {
        this.packages = packages;
    }

    public int getStartTime() {
        return startTime;
    }

    public void setStartTime(int startTime) {
        this.startTime = startTime;
    }

    public int getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(int finishTime) {
        this.finishTime = finishTime;
    }
    
    public int getCityGid() {
        return cityGid;
    }

    public void setCityGid(int cityGid) {
        this.cityGid = cityGid;
    }

   

    @Override
    public String toString() {
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("id", id);
        map.put("warId", warId);
        map.put("allianceId", allianceId);
        map.put("chiefId", chiefId);
        map.put("chiefName", chiefName);
        map.put("chiefTime", chiefTime);
        map.put("packages", packages);
        map.put("startTime", startTime);
        map.put("finishTime", finishTime);
        map.put("cityGid", cityGid);
        return JsonUtils.toString(map);
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

}
