package com.camelgames.doomsdayserver.crosskingdomwar.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.GameEnums.GameCountryFlag;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "cr_ks")
public class CrossKingdomServer extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "cross_kingdom_server";

    private int id;
    private long kingdomAllianceId;
    private String kingdomName = "";
    private int kingdomFlag = GameCountryFlag.US.id();
    private long kingId;
    private String kingName = "";
    private long kingAlliPower;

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
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "kingdom_alliance_id", "kingdom_name", "kingdom_flag", "king_id", "king_name", "king_alli_power" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.kingdomAllianceId, this.kingdomName, this.kingdomFlag, this.kingId, this.kingName, this.kingAlliPower };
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

    public CrossKingdomServer setId(int id) {
        this.id = id;
        return this;
    }

    public long getKingdomAllianceId() {
        return kingdomAllianceId;
    }

    public CrossKingdomServer setKingdomAllianceId(long kingdomAllianceId) {
        this.kingdomAllianceId = kingdomAllianceId;
        return this;
    }

    public String getKingdomName() {
        return kingdomName;
    }

    public CrossKingdomServer setKingdomName(String kingdomName) {
        this.kingdomName = kingdomName;
        return this;
    }

    public int getKingdomFlag() {
        return kingdomFlag;
    }

    public CrossKingdomServer setKingdomFlag(int kingdomFlag) {
        this.kingdomFlag = kingdomFlag;
        return this;
    }

    public long getKingId() {
        return kingId;
    }

    public CrossKingdomServer setKingId(long kingId) {
        this.kingId = kingId;
        return this;
    }

    public String getKingName() {
        return kingName;
    }

    public CrossKingdomServer setKingName(String kingName) {
        this.kingName = kingName;
        return this;
    }

    public long getKingAlliPower() {
        return kingAlliPower;
    }

    public CrossKingdomServer setKingAlliPower(long kingAlliPower) {
        this.kingAlliPower = kingAlliPower;
        return this;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + id;
        result = prime * result + (int) (kingId ^ (kingId >>> 32));
        result = prime * result + ((kingName == null) ? 0 : kingName.hashCode());
        result = prime * result + (int) (kingdomAllianceId ^ (kingdomAllianceId >>> 32));
        result = prime * result + kingdomFlag;
        result = prime * result + ((kingdomName == null) ? 0 : kingdomName.hashCode());
        result = prime * result + (int) (kingAlliPower ^ (kingAlliPower >>> 32));
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        CrossKingdomServer other = (CrossKingdomServer) obj;
        if (id != other.id)
            return false;
        if (kingId != other.kingId)
            return false;
        if (kingName == null) {
            if (other.kingName != null)
                return false;
        } else if (!kingName.equals(other.kingName))
            return false;
        if (kingdomAllianceId != other.kingdomAllianceId)
            return false;
        if (kingdomFlag != other.kingdomFlag)
            return false;
        if (kingdomName == null) {
            if (other.kingdomName != null)
                return false;
        } else if (!kingdomName.equals(other.kingdomName))
            return false;
        if (kingAlliPower != other.kingAlliPower)
            return false;
        return true;
    }

}
