package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "veh_t")
public class VehicleTech extends EntryObject implements SqlObject {
    public final static int NOTOPEN = -1;
    //    public final static int NORMAL = 1;
    //    public final static int RESEARCH = 2;
    public final static int DEFAULT_LEVEL = 0;
    private static final long serialVersionUID = -6884505732644060528L;

    long userId;
    Map<Integer, Integer> techs = new HashMap<Integer, Integer>();
    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.techs = GameUtility.parseTypeCountStringToMap(rs.getString("techs"));
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "techs" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { userId, GameUtility.parseTypeCountMapToString(techs) };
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
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;

    }

    @Override
    public long getEntryObjectId() {
        return userId;
    }

    @Override
    public String getEntryTableName() {
        return "tech_vehicle";
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public Map<Integer, Integer> getTechs() {
        return techs;
    }

    public void setTechs(Map<Integer, Integer> techs) {
        this.techs = techs;
    }

    public int getLevel(int gid) {
        if (techs.containsKey(gid)) {
            return techs.get(gid);
        } else {
            return NOTOPEN;
        }
    }

    public void setLevel(int gid, int level) {
        techs.put(gid, level);
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }
}