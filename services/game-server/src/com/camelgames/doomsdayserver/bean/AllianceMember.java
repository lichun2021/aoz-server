package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.AllianceOfficer;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "am")
public class AllianceMember extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -4505904720404938343L;

    public static final String EntryTableName = "alliance_member";

    private long userId;
    private long allianceId;
    private int rank = ConstantConfig.alliance_member_rank1;
    private int joinTime;
    private AllianceOfficer officer = AllianceOfficer.none;
    private int lastViewAgendaTime = 0;
    
    private transient Object[] oldValues;

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        userId = rs.getLong("user_id");
        allianceId = rs.getLong("alliance_id");
        rank = rs.getInt("member_rank");
        joinTime = rs.getInt("join_time");
        officer = IdEnum.get(AllianceOfficer.class, rs.getInt("officer"));
        this.lastViewAgendaTime = rs.getInt("last_view_agenda_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "alliance_id", "member_rank", "join_time", "officer", "last_view_agenda_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { userId, allianceId, rank, joinTime, officer.id(), lastViewAgendaTime };
    }

    @Override
    public Object[] getOldColumnValue() {
        return oldValues;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldValues = oldColumnValue;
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
        userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return userId;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getJoinTime() {
        return joinTime;
    }

    public void setJoinTime(int joinTime) {
        this.joinTime = joinTime;
    }

   
    public AllianceOfficer getOfficer() {
        return officer;
    }

    public void setOfficer(AllianceOfficer officer) {
        this.officer = officer;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.Alliance;
    }

    public int getLastViewAgendaTime() {
        return lastViewAgendaTime;
    }

    public void setLastViewAgendaTime(int lastViewAgendaTime) {
        this.lastViewAgendaTime = lastViewAgendaTime;
    }

}
