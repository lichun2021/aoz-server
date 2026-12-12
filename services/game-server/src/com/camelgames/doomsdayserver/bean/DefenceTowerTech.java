package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.TreeMap;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "dt_t")
public class DefenceTowerTech extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -3849406683714585944L;
    public final static int NOTOPEN = -1;
    //    public final static int NORMAL = 1;
    //    public final static int RESEARCH = 2;
    public final static int DEFAULT_LEVEL = 0;

    long userId;
    //客户端那边有排序需求，这里需要保证使用TreeMap
    TreeMap<Integer, Integer> techs = new TreeMap<Integer, Integer>();
    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.techs = new TreeMap<Integer, Integer>(GameUtility.parseTypeCountStringToMap(rs.getString("techs")));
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
        return "tech_defence_tower";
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

    public void setTechs(TreeMap<Integer, Integer> techs) {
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