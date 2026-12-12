package com.camelgames.doomsdayserver.expeditionwar.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.doomsdayserver.GameEnums.GameCountryFlag;

@CacheAnnotation(prefix = "expedition_server_info_")
public class ExpeditionServerInfo extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "expedition_server_info";

    private int id;
    private long kingdomAllianceId;
    private String kingdomName = "";
    private int kingdomFlag = GameCountryFlag.US.id();
    private long kingId;
    private String kingName = "";
    private long kingAlliPower;
    private String shortName;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getInt("id");
        this.kingdomAllianceId = rs.getLong("kingdom_alliance_id");
        this.kingdomName = rs.getString("kingdom_name");
        this.kingdomFlag = rs.getInt("kingdom_flag");
        this.kingId = rs.getLong("king_id");
        this.kingName = rs.getString("king_name");
        this.kingAlliPower = rs.getLong("king_alli_power");
        this.shortName = rs.getString("short_name");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "kingdom_alliance_id", "kingdom_name", "kingdom_flag", "king_id", "king_name", "king_alli_power", "short_name" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.kingdomAllianceId, this.kingdomName, this.kingdomFlag, this.kingId, this.kingName, this.kingAlliPower, this.shortName };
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
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = (int) id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public long getKingdomAllianceId() {
        return kingdomAllianceId;
    }

    public void setKingdomAllianceId(long kingdomAllianceId) {
        this.kingdomAllianceId = kingdomAllianceId;
    }

    public String getKingdomName() {
        return kingdomName;
    }

    public void setKingdomName(String kingdomName) {
        this.kingdomName = kingdomName;
    }

    public int getKingdomFlag() {
        return kingdomFlag;
    }

    public void setKingdomFlag(int kingdomFlag) {
        this.kingdomFlag = kingdomFlag;
    }

    public long getKingId() {
        return kingId;
    }

    public void setKingId(long kingId) {
        this.kingId = kingId;
    }

    public String getKingName() {
        return kingName;
    }

    public void setKingName(String kingName) {
        this.kingName = kingName;
    }

    public long getKingAlliPower() {
        return kingAlliPower;
    }

    public void setKingAlliPower(long kingAlliPower) {
        this.kingAlliPower = kingAlliPower;
    }

    public String getShortName() {
        return shortName;
    }

    public void setShortName(String shortName) {
        this.shortName = shortName;
    }

    public String getKingdomStr() {
        return this.kingdomName.isEmpty() ? "#" + this.id : "#" + this.id + "(" + this.kingdomName + ")";
    }

}