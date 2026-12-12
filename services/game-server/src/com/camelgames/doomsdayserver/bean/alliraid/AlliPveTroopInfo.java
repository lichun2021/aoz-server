package com.camelgames.doomsdayserver.bean.alliraid;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.battlefield.bean.BattleUnit;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

@CacheAnnotation(prefix = "a_pve_tr")
public class AlliPveTroopInfo extends BattleUnit implements Cloneable {

    /**
     * 
     */
    private static final long serialVersionUID = -439853968932881725L;
    public static final String EntryTableName = "alli_pve_troop_basic";

    private long id;

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "user_id" };
    }

    @Override
    public long getBattleUnitId() {
        return id;
    }

    @Override
    protected void processExtraColumns(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");

    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "id" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { id };
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;

    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    public long getId() {
        return id;
    }

    public void clearBuffs() {
        buffs = new ConcurrentHashMap<Integer, Integer>();

    }

    @Override
    public Object clone() {
        try {
            return super.clone();
        } catch (CloneNotSupportedException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

}
