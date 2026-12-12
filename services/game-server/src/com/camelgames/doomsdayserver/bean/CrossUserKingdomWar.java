package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "cukw")
public class CrossUserKingdomWar extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 651233826665048600L;

    private long userId;
    private int serverId;
    private long allianceId;
    private long warId;

    public static String EntryTableName = "cross_kingdom_war";

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        // TODO Auto-generated method stub

    }

    @Override
    public String getEntryObjectIdColunm() {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public String[] getEntryColunms() {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public Object[] getEntryColunmValues() {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public Object[] getOldColumnValue() {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        // TODO Auto-generated method stub

    }

    @Override
    public String[] getSqlOwnerFields() {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public String[] getIncrementColunmNames() {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public boolean isArrayElement() {
        // TODO Auto-generated method stub
        return false;
    }

    @Override
    public long[] getOwners() {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public void setEntryObjectId(long id) {
        // TODO Auto-generated method stub

    }

    @Override
    public long getEntryObjectId() {
        // TODO Auto-generated method stub
        return 0;
    }

    @Override
    public String getEntryTableName() {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

}
