package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

@CacheAnnotation(prefix = "user_equip")
public class UserTech extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -6884505732644060528L;

    private static final String EntryTableName = "user_tech";

    public final static int NOTOPEN = -1;
    public final static int NORMAL = 1;
    public final static int RESEARCH = 2;
    public final static int DEFAULT_LEVEL = 0;

    private long userId;

    /**
     * 科技 Map<GID, Level>
     */
    private Map<Integer, Integer> techs = Maps.newHashMap();

    private List<Long> wears = Lists.newArrayList();

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.techs = GameUtility.parseTypeCountStringToMap(rs.getString("techs"));
        this.wears = GameUtility.convertStringToList(rs.getString("wears"), Long.class);
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "techs", "wears" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, GameUtility.parseTypeCountMapToString(this.techs), GameUtility.convertListToString(this.wears) };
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
        return new long[] { this.userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.userId;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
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

    public List<Long> getWears() {
        return Lists.newArrayList(wears);
    }

    public void setWears(List<Long> wears) {
        this.wears = wears;
    }


    public int getTechLevel(int tech) {
        return this.techs.containsKey(tech) ? this.techs.get(tech) : NOTOPEN;
    }

    public void clearTech() {
        this.techs.clear();
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }
    
    public void clearEquip() {
        this.wears.clear();
    }
    
    public Map<Integer, Integer> getDefaultTechs() {
        return getTechs();
    }

}
