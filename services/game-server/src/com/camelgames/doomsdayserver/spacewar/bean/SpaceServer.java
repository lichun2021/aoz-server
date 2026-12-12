package com.camelgames.doomsdayserver.spacewar.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.GameEnums.GameCountryFlag;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "space_svr")
public class SpaceServer extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "space_server";

    private int id;
    private long kingdomAllianceId;
    private String kingdomName = "";
    private int kingdomFlag = GameCountryFlag.US.id();
    private long kingId;
    private String kingName = "";
    private long kingAlliPower;
    private long top100;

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
        this.top100 = rs.getLong("top100");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "kingdom_alliance_id", "kingdom_name", "kingdom_flag", "king_id", "king_name", "king_alli_power", "top100" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.kingdomAllianceId, this.kingdomName, this.kingdomFlag, this.kingId, this.kingName, this.kingAlliPower,
                this.top100 };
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

    public long getTop100() {
        return top100;
    }

    public void setTop100(long top100) {
        this.top100 = top100;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + id;
        result = prime * result + (int) (kingAlliPower ^ (kingAlliPower >>> 32));
        result = prime * result + (int) (kingId ^ (kingId >>> 32));
        result = prime * result + ((kingName == null) ? 0 : kingName.hashCode());
        result = prime * result + (int) (kingdomAllianceId ^ (kingdomAllianceId >>> 32));
        result = prime * result + kingdomFlag;
        result = prime * result + ((kingdomName == null) ? 0 : kingdomName.hashCode());
        result = prime * result + (int) (top100 ^ (top100 >>> 32));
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
        SpaceServer other = (SpaceServer) obj;
        if (id != other.id)
            return false;
        if (kingAlliPower != other.kingAlliPower)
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
        if (top100 != other.top100)
            return false;
        return true;
    }

}