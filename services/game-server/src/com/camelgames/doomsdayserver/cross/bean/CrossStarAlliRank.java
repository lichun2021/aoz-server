package com.camelgames.doomsdayserver.cross.bean;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "cross_star_alli_rank")
public class CrossStarAlliRank extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 3241557392531025889L;
    public transient final static String EntryTableName = "cross_star_alli_rank";

    private long id;
    private long alliId;
    private String alliName = "";
    private String alliShortName = "";
    private String flag = "";
    private long score;
    private int serverId;
    private int starId;
    private String chiefName = "";
    private int rankType;
    private int honorBuildingGid;
    private int honorBuildingExpireTime;
    private String flagIconBox = "";

    private transient Object[] oldColumnValue;

    private static String nonNull(String value) {
        return value == null ? "" : value;
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.alliId = rs.getLong("alli_id");
        this.alliName = nonNull(rs.getString("alli_name"));
        this.alliShortName = nonNull(rs.getString("alli_short_name"));
        this.flag = nonNull(rs.getString("flag"));
        this.score = rs.getLong("score");
        this.serverId = rs.getInt("server_id");
        this.starId = rs.getInt("star_id");
        this.chiefName = nonNull(rs.getString("chief_name"));
        this.rankType = rs.getInt("rank_type");
        this.honorBuildingGid = rs.getInt("honor_building_gid");
        this.honorBuildingExpireTime = rs.getInt("honor_building_expire_time");
        this.flagIconBox = nonNull(rs.getString("flag_icon_box"));
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "alli_id", "alli_name", "alli_short_name", "flag", "score", "server_id", "star_id",
                "chief_name", "rank_type", "honor_building_gid", "honor_building_expire_time", "flag_icon_box" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, alliId, nonNull(alliName), nonNull(alliShortName), nonNull(flag), score, serverId,
                starId, nonNull(chiefName), rankType, honorBuildingGid, honorBuildingExpireTime, nonNull(flagIconBox) };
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

    public long getAlliId() {
        return alliId;
    }

    public void setAlliId(long alliId) {
        this.alliId = alliId;
    }

    public String getAlliName() {
        return alliName;
    }

    public void setAlliName(String alliName) {
        this.alliName = nonNull(alliName);
    }

    public String getAlliShortName() {
        return alliShortName;
    }

    public void setAlliShortName(String alliShortName) {
        this.alliShortName = nonNull(alliShortName);
    }

    public String getFlag() {
        return flag;
    }

    public void setFlag(String flag) {
        this.flag = nonNull(flag);
    }

    public long getScore() {
        return score;
    }

    public void setScore(long score) {
        this.score = score;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public int getStarId() {
        return starId;
    }

    public void setStarId(int starId) {
        this.starId = starId;
    }

    public String getChiefName() {
        return chiefName;
    }

    public void setChiefName(String chiefName) {
        this.chiefName = nonNull(chiefName);
    }

    public int getRankType() {
        return rankType;
    }

    public void setRankType(int rankType) {
        this.rankType = rankType;
    }

    public int getHonorBuildingGid() {
        return honorBuildingGid;
    }
    
    public void setHonorBuildingGid(int gid) {
        honorBuildingGid = gid;
    }
    
    public int getHonorBuildingExpireTime() {
        return honorBuildingExpireTime;
    }
    
    public void setHonorBuildingExpireTime(int t) {
        honorBuildingExpireTime = t;
    }

    public String getFlagIconBox() {
        return flagIconBox;
    }

    public void setFlagIconBox(String flagIconBox) {
        this.flagIconBox = nonNull(flagIconBox);
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

}
