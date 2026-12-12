package com.camelgames.doomsdayserver.supercarnival.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

@CacheAnnotation(prefix = "super_carnival_war_")
public class SuperCarnivalWar extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "super_carnival_war";

    private long id;
    private long weekStartTime; // 周一
    private long startTime;
    private long finishTime;
    private boolean independent = false; //是否是独立于超级大循环的跨服激战
    private boolean seizeHall = false;//是否包含主殿争夺玩法

    // 字段不存库,仅用来在游戏服方便标记是否是本服大循环和跨服大循环,size=1本服大循环,size>1跨服大循环
    private Map<Integer, SuperCarnivalWarRealm> realmMap = Maps.newHashMap();

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        weekStartTime = rs.getLong("week_start_time");
        startTime = rs.getLong("start_time");
        finishTime = rs.getLong("finish_time");
        independent = rs.getBoolean("independent");
        seizeHall = rs.getBoolean("seize_hall");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "week_start_time", "start_time", "finish_time", "independent", "seize_hall" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, weekStartTime, startTime, finishTime, independent, seizeHall };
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
        return new String[] { "week_start_time" };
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
        return new long[] { this.weekStartTime };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getWeekStartTime() {
        return weekStartTime;
    }

    public void setWeekStartTime(long weekStartTime) {
        this.weekStartTime = weekStartTime;
    }

    public long getStartTime() {
        return startTime;
    }

    public long getFinishTime() {
        return finishTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public void setFinishTime(long finishTime) {
        this.finishTime = finishTime;
    }

    public Map<Integer, SuperCarnivalWarRealm> getRealmMap() {
        return realmMap;
    }

    public void setRealmMap(Map<Integer, SuperCarnivalWarRealm> realmMap) {
        this.realmMap = realmMap;
    }

    public void addRealm(SuperCarnivalWarRealm realm) {
        this.realmMap.put(realm.getServerId(), realm);
    }

    public boolean isWaitting() {
        return Time.nowLong() <= this.startTime;
    }

    public boolean isFight() {
        return this.startTime <= Time.nowLong() && Time.nowLong() <= this.finishTime;
    }

    public boolean isFinish() {
        return this.finishTime < Time.nowLong();
    }

    public boolean isInMinBattleSvr() {
        return GameUtility.min(this.realmMap.keySet()) == ConstantConfig.server_id;
    }

    public boolean isIndependent() {
        return independent;
    }

    public void setIndependent(boolean independent) {
        this.independent = independent;
    }
    
    public boolean isSeizeHall() {
		return seizeHall;
	}

	public void setSeizeHall(boolean seizeHall) {
		this.seizeHall = seizeHall;
	}

}
