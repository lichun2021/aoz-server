package com.camelgames.doomsdayserver.race.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

@CacheAnnotation(prefix = "avs_troop")
public class AlliVsTroop extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -1974645456762962887L;

    public static final String EntryTableName = "allivs_troop";

    private long id;
    private long userId;
    private long allianceId;
    private long warId;
    private Map<Integer, Integer> soldiers = Maps.newHashMap();
    private List<Integer> techs = Lists.newArrayList();
    private long joinTime = Time.nowLong();
    private boolean battled; // 是否参加过战斗
    private int serverId;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.allianceId = rs.getLong("alliance_id");
        this.warId = rs.getLong("war_id");
        this.soldiers = GameUtility.parseTypeCountStringToMap(rs.getString("soldiers"));
        this.techs = GameUtility.convertStringToList(rs.getString("techs"), Integer.class);
        this.joinTime = rs.getLong("join_time");
        this.battled = rs.getBoolean("battled");
        this.serverId = rs.getInt("server_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "alliance_id", "war_id", "soldiers", "techs", "join_time", "battled", "server_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.allianceId, this.warId, GameUtility.parseTypeCountMapToString(this.soldiers), GameUtility.convertListToString(this.techs), this.joinTime,
                this.battled, this.serverId };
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

    public long getUserId() {
        return userId;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public long getWarId() {
        return warId;
    }

    public Map<Integer, Integer> getSoldiers() {
        return Maps.newHashMap(soldiers);
    }

    public List<Integer> getTechs() {
        return Lists.newArrayList(techs);
    }

    public long getJoinTime() {
        return joinTime;
    }

    public AlliVsTroop setId(long id) {
        this.id = id;
        return this;
    }

    public AlliVsTroop setUserId(long userId) {
        this.userId = userId;
        return this;
    }

    public AlliVsTroop setAllianceId(long allianceId) {
        this.allianceId = allianceId;
        return this;
    }

    public AlliVsTroop setWarId(long warId) {
        this.warId = warId;
        return this;
    }

    public AlliVsTroop setSoldiers(Map<Integer, Integer> soldiers) {
        this.soldiers = soldiers;
        return this;
    }

    public AlliVsTroop setTechs(List<Integer> techs) {
        this.techs = techs;
        return this;
    }

    public AlliVsTroop setJoinTime(long joinTime) {
        this.joinTime = joinTime;
        return this;
    }

    public boolean isBattled() {
        return battled;
    }

    public AlliVsTroop setBattled(boolean battled) {
        this.battled = battled;
        return this;
    }

    public int getServerId() {
        return serverId;
    }

    public AlliVsTroop setServerId(int serverId) {
        this.serverId = serverId;
        return this;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

}
