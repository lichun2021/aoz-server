package com.camelgames.doomsdayserver.bean.oplog;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "operate_alliance_rank_")
public class OperateAllianceRank extends OperateLog {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "operate_alliance_rank";
    
    private long allianceId;
    private int allianceRank;
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        allianceId = rs.getLong("alliance_id");
        allianceRank = rs.getInt("alliance_rank");
    }
    
    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "uid", "date_id", "last_time", "city_level", "alliance_id", "alliance_rank" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, uid, dateId, lastTime, cityLevel, allianceId, allianceRank };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }
    
    public void setAllianceId(long aid) {
        allianceId =  aid;
    }
    
    public void setAllianceRank(int rank) {
        allianceRank = rank;
    }

}
