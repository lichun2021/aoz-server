package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.AllianceLogCategory;
import com.camelgames.doomsdayserver.GameEnums.AllianceLogType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceLog;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "a_l_i")
public class AllianceLogItem extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 7961542675022020576L;

    public static final String EntryTableName = "alliance_log";

    public static List<AllianceLogType> AutoShareTypes = Lists.newArrayList();

    static {
        AutoShareTypes.add(AllianceLogType.eventAllianceLeave);
        AutoShareTypes.add(AllianceLogType.eventAllianceKick);
        AutoShareTypes.add(AllianceLogType.eventAllianceChiefChange);
        AutoShareTypes.add(AllianceLogType.eventAllianceRankChange);
        AutoShareTypes.add(AllianceLogType.eventStartPortableGateConstruct);
        AutoShareTypes.add(AllianceLogType.eventFinishPortableGateConstruct);
        AutoShareTypes.add(AllianceLogType.eventDemolishPortableGate);
        AutoShareTypes.add(AllianceLogType.eventDefencePortableTowerFailed);
        AutoShareTypes.add(AllianceLogType.eventAppointmentAllianceOffice);
    }

    long id;
    long allianceId;
    int time;
    AllianceLogType type;
    int intValue1;
    int intValue2;
    int intValue3;
    int intValue4;
    long longValue1;
    long longValue2;
    String stringValue1;
    String stringValue2;
    String stringValue3;
    String stringValue4;
    boolean boolValue1;
    long playBackId; // 战斗录像ID,如果是战斗
    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        allianceId = rs.getLong("alliance_id");
        time = rs.getInt("time");
        type = IdEnum.get(AllianceLogType.class, rs.getInt("type"));
        intValue1 = rs.getInt("int_value1");
        intValue2 = rs.getInt("int_value2");
        intValue3 = rs.getInt("int_value3");
        intValue4 = rs.getInt("int_value4");
        longValue1 = rs.getLong("long_value1");
        longValue2 = rs.getLong("long_value2");
        stringValue1 = rs.getString("string_value1");
        stringValue2 = rs.getString("string_value2");
        stringValue3 = rs.getString("string_value3");
        stringValue4 = rs.getString("string_value4");
        boolValue1 = rs.getBoolean("bool_value1");
        playBackId = rs.getLong("play_back_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "alliance_id", "time", "type", "int_value1", "int_value2", "int_value3", "int_value4", "long_value1", "long_value2", "string_value1", "string_value2",
                "string_value3", "string_value4", "bool_value1", "play_back_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, allianceId, time, type.id(), intValue1, intValue2, intValue3, intValue4, longValue1, longValue2, stringValue1, stringValue2, stringValue3, stringValue4, boolValue1,
                playBackId };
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
        return null;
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

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public static String getCacheKey(long allianceId, long id) {
        CacheAnnotation annotation = AllianceLogItem.class.getAnnotation(CacheAnnotation.class);
        String key = annotation.prefix() + allianceId + "" + id;
        return key;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public int getIntValue1() {
        return intValue1;
    }

    public void setIntValue1(int intValue1) {
        this.intValue1 = intValue1;
    }

    public int getIntValue2() {
        return intValue2;
    }

    public void setIntValue2(int intValue2) {
        this.intValue2 = intValue2;
    }

    public long getLongValue1() {
        return longValue1;
    }

    public void setLongValue1(long longValue1) {
        this.longValue1 = longValue1;
    }

    public long getLongValue2() {
        return longValue2;
    }

    public void setLongValue2(long longValue2) {
        this.longValue2 = longValue2;
    }

    public String getStringValue1() {
        return stringValue1;
    }

    public void setStringValue1(String stringValue1) {
        this.stringValue1 = stringValue1;
    }

    public String getStringValue2() {
        return stringValue2;
    }

    public void setStringValue2(String stringValue2) {
        this.stringValue2 = stringValue2;
    }

    public AllianceLogType getType() {
        return type;
    }

    public void setType(AllianceLogType type) {
        this.type = type;
    }

    public AllianceLogCategory getCategory() {
        return type.getCategory();
    }

    public int getIntValue3() {
        return intValue3;
    }

    public void setIntValue3(int intValue3) {
        this.intValue3 = intValue3;
    }

    public int getIntValue4() {
        return intValue4;
    }

    public void setIntValue4(int intValue4) {
        this.intValue4 = intValue4;
    }

    public String getStringValue3() {
        return stringValue3;
    }

    public void setStringValue3(String stringValue3) {
        this.stringValue3 = stringValue3;
    }

    public String getStringValue4() {
        return stringValue4;
    }

    public void setStringValue4(String stringValue4) {
        this.stringValue4 = stringValue4;
    }

    public ViewAllianceLog toView() {
        ViewAllianceLog log = new ViewAllianceLog();
        log.id = id;
        log.type = type;
        log.time = time;
        if (this.intValue1 != 0)
            log.intValue1 = this.intValue1;
        if (this.intValue2 != 0)
            log.intValue2 = this.intValue2;
        if (this.intValue3 != 0)
            log.intValue3 = this.intValue3;
        if (this.intValue4 != 0)
            log.intValue4 = this.intValue4;
        if (this.longValue1 != 0)
            log.longValue1 = this.longValue1;
        if (this.longValue2 != 0)
            log.longValue2 = this.longValue2;
        if (this.stringValue1 != null)
            log.stringValue1 = this.stringValue1;
        if (this.stringValue2 != null)
            log.stringValue2 = this.stringValue2;
        if (this.stringValue3 != null)
            log.stringValue3 = this.stringValue3;
        if (this.stringValue4 != null)
            log.stringValue4 = this.stringValue4;
        if (this.boolValue1)
            log.boolValue1 = this.boolValue1;
        log.playBackId = this.playBackId;
        return log;
    }

    public int getTime() {
        return time;
    }

    public void setTime(int time) {
        this.time = time;
    }

    public boolean isBoolValue1() {
        return boolValue1;
    }

    public void setBoolValue1(boolean boolValue1) {
        this.boolValue1 = boolValue1;
    }

    public long getPlayBackId() {
        return playBackId;
    }

    public void setPlayBackId(long playBackId) {
        this.playBackId = playBackId;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.Alliance;
    }

}
