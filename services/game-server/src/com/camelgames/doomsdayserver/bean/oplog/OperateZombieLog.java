package com.camelgames.doomsdayserver.bean.oplog;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "OperateZombieLog_")
public class OperateZombieLog extends OperateLog {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "operate_zombie_log";

    private int health;
    private int intimacy;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        health = rs.getInt("health");
        intimacy = rs.getInt("intimacy");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "uid", "date_id", "last_time", "city_level", "health", "intimacy" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, uid, dateId, lastTime, this.cityLevel, health, intimacy };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] { "health", "intimacy" };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public void setHealth(int health) {
        this.health = health;
    }
    
    public int getHealth() {
        return health;
    }
    
    public void setIntimacy(int intimacy) {
        this.intimacy = intimacy;
    }
    
    public int getIntimacy() {
        return intimacy;
    }
}
