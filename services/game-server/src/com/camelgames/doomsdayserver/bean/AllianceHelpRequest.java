package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.HelpRequestType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "hr")
public class AllianceHelpRequest extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -8430154654138217943L;

    long id;
    long allianceId;
    long userId;
    HelpRequestType type = HelpRequestType.construct;
    long buildingId;
    int buildingGid;
    int value1;
    int value2;
    int totalCount;
    int helpedCount;
    List<Long> helpers = Lists.newArrayList();

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        allianceId = rs.getInt("alliance_id");
        userId = rs.getInt("user_id");
        type = IdEnum.get(HelpRequestType.class, rs.getInt("type"));
        buildingId = rs.getLong("building_id");
        buildingGid = rs.getInt("building_gid");
        value1 = rs.getInt("value1");
        value2 = rs.getInt("value2");
        helpedCount = rs.getInt("helped_count");
        totalCount = rs.getInt("total_count");
        helpers.addAll(GameUtility.convertStringToList(rs.getString("helpers"), Long.class));
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "type", "building_gid", "helped_count", "total_count", "alliance_id", "building_id", "value1", "value2", "helpers" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, type.id(), buildingGid, helpedCount, totalCount, allianceId, buildingId, value1, value2, GameUtility.convertListToString(helpers) };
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
        return new String[] { "alliance_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] { "helped_count" };

    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { allianceId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public HelpRequestType getType() {
        return type;
    }

    public void setType(HelpRequestType type) {
        this.type = type;
    }

    public long getBuildingId() {
        return buildingId;
    }

    public void setBuildingId(long buildingId) {
        this.buildingId = buildingId;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }

    public int getHelpedCount() {
        return helpedCount;
    }

    public void setHelpedCount(int helpedCount) {
        this.helpedCount = helpedCount;
    }

    @Override
    public String getEntryTableName() {
        return "help_request";
    }

    public int getValue1() {
        return value1;
    }

    public void setValue1(int value1) {
        this.value1 = value1;
    }

    public int getValue2() {
        return value2;
    }

    public void setValue2(int value2) {
        this.value2 = value2;
    }

    public List<Long> getHelpers() {
        return Collections.unmodifiableList(helpers);
    }

    public boolean isHelped(long userId) {
        return helpers.contains(userId);
    }

    public void addHelper(long userId) {
        helpers.add(userId);
    }

    public boolean canHelp(long userId) {
        return helpedCount < totalCount && !isHelped(userId) && this.userId != userId;
    }

    public int getBuildingGid() {
        return buildingGid;
    }

    public void setBuildingGid(int buildingGid) {
        this.buildingGid = buildingGid;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.Alliance;
    }
}
