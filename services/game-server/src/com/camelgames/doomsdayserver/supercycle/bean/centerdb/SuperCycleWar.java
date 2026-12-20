package com.camelgames.doomsdayserver.supercycle.bean.centerdb;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.bean.activity.common.SuperCycleActivityConf;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService.SuperCycleType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

@CacheAnnotation(prefix = "super_cycle_war_")
public class SuperCycleWar extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "super_cycle_war";

    private long id;
    private long weekStartTime; // 周一
    private long powerStartTime;// 战力
    private long powerEndTime;
    private long recruitStartTime;// 招募
    private long recruitEndTime;
    private long farmStartTime;// 采集
    private long farmEndTime;
    private long npcStartTime;// 打怪
    private long npcEndTime;
    private long killStartTime;// 杀敌
    private long killEndTime;
    private long carnival1StartTime;
    private long carnival1EndTime;

    // 字段不存库,仅用来在游戏服方便标记是否是本服大循环和跨服大循环,size=1本服大循环,size>1跨服大循环
    private Map<Integer, SuperCycleWarRealm> realmMap = Maps.newHashMap();

    private long openingActivityId;
    private String openingConfig;
    private transient SuperCycleActivityConf period;
    private transient Object[] oldColumnValue;

    public void bindPeriod(SuperCycleActivityConf conf) {
        if (openingActivityId != 0 || weekStartTime < conf.getBase().getBeginTime() * 1000L
                || weekStartTime + 7L * 86400000 > conf.getBase().getEndTime() * 1000L) {
            throw new IllegalArgumentException("Cycle outside configuration period");
        }
        openingActivityId = conf.getId();
        openingConfig = conf.getBase().getXml().asXML();
    }

    private transient boolean invalidSnapshot;

    public synchronized SuperCycleActivityConf periodConfig() {
        if (invalidSnapshot || openingActivityId<=0 || openingConfig==null || weekStartTime<=0) return null;
        if (period==null) {
            try {
                ActivityBaseConf base=ActivityBaseConf.snapshot(openingActivityId, ActivityType.SuperCycle,
                        (int)(weekStartTime/1000), (int)((weekStartTime+7L*86400000)/1000),openingConfig);
                period=SuperCycleActivityConf.fromWarSnapshot(base);
            } catch (RuntimeException invalid) {
                invalidSnapshot=true;
                com.camelgames.doomsdayserver.service.LoggerService.error("Invalid cycle snapshot, review warId={}",id);
            }
        }
        return period;
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        openingActivityId = rs.getLong("opening_activity_id");
        openingConfig = rs.getString("opening_config");
        invalidSnapshot=false;
        period = null;
        weekStartTime = rs.getLong("week_start_time");
        powerStartTime = rs.getLong("power_st");
        powerEndTime = rs.getLong("power_et");
        recruitStartTime = rs.getLong("recruit_st");
        recruitEndTime = rs.getLong("recruit_et");
        farmStartTime = rs.getLong("farm_st");
        farmEndTime = rs.getLong("farm_et");
        npcStartTime = rs.getLong("npc_st");
        npcEndTime = rs.getLong("npc_et");
        killStartTime = rs.getLong("kill_st");
        killEndTime = rs.getLong("kill_et");
        carnival1StartTime = rs.getLong("carnival1_st");
        carnival1EndTime = rs.getLong("carnival1_et");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "week_start_time", "power_st", "power_et", "recruit_st", "recruit_et", "farm_st", "farm_et", "npc_st", "npc_et", "kill_st", "kill_et", "carnival1_st",
                "carnival1_et", "opening_activity_id", "opening_config" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, weekStartTime, powerStartTime, powerEndTime, recruitStartTime, recruitEndTime, farmStartTime, farmEndTime, npcStartTime, npcEndTime, killStartTime, killEndTime,
                carnival1StartTime, carnival1EndTime, openingActivityId, openingConfig };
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

    public long getPowerStartTime() {
        return powerStartTime;
    }

    public void setPowerStartTime(long powerStartTime) {
        this.powerStartTime = powerStartTime;
    }

    public long getPowerEndTime() {
        return powerEndTime;
    }

    public void setPowerEndTime(long powerEndTime) {
        this.powerEndTime = powerEndTime;
    }

    public long getRecruitStartTime() {
        return recruitStartTime;
    }

    public void setRecruitStartTime(long recruitStartTime) {
        this.recruitStartTime = recruitStartTime;
    }

    public long getRecruitEndTime() {
        return recruitEndTime;
    }

    public void setRecruitEndTime(long recruitEndTime) {
        this.recruitEndTime = recruitEndTime;
    }

    public long getFarmStartTime() {
        return farmStartTime;
    }

    public void setFarmStartTime(long farmStartTime) {
        this.farmStartTime = farmStartTime;
    }

    public long getFarmEndTime() {
        return farmEndTime;
    }

    public void setFarmEndTime(long farmEndTime) {
        this.farmEndTime = farmEndTime;
    }

    public long getNpcStartTime() {
        return npcStartTime;
    }

    public void setNpcStartTime(long npcStartTime) {
        this.npcStartTime = npcStartTime;
    }

    public long getNpcEndTime() {
        return npcEndTime;
    }

    public void setNpcEndTime(long npcEndTime) {
        this.npcEndTime = npcEndTime;
    }

    public long getKillStartTime() {
        return killStartTime;
    }

    public void setKillStartTime(long killStartTime) {
        this.killStartTime = killStartTime;
    }

    public long getKillEndTime() {
        return killEndTime;
    }

    public void setKillEndTime(long killEndTime) {
        this.killEndTime = killEndTime;
    }

    public long getCarnival1StartTime() {
        return carnival1StartTime;
    }

    public long getCarnival1EndTime() {
        return carnival1EndTime;
    }


    public void setCarnival1StartTime(long carnival1StartTime) {
        this.carnival1StartTime = carnival1StartTime;
    }

    public void setCarnival1EndTime(long carnival1EndTime) {
        this.carnival1EndTime = carnival1EndTime;
    }

    public Map<Integer, SuperCycleWarRealm> getRealmMap() {
        return realmMap;
    }

    public void setRealmMap(Map<Integer, SuperCycleWarRealm> realmMap) {
        this.realmMap = realmMap;
    }

    public void addRealm(SuperCycleWarRealm realm) {
        this.realmMap.put(realm.getServerId(), realm);
    }

    public boolean isPowerEvent() {
        return this.powerStartTime <= Time.nowLong() && Time.nowLong() <= this.powerEndTime;
    }

    public boolean isRecruitEvent() {
        return this.recruitStartTime <= Time.nowLong() && Time.nowLong() <= this.recruitEndTime;
    }

    public boolean isFarmEvent() {
        return this.farmStartTime <= Time.nowLong() && Time.nowLong() <= this.farmEndTime;
    }

    public boolean isNpcEvent() {
        return this.npcStartTime <= Time.nowLong() && Time.nowLong() <= this.npcEndTime;
    }

    public boolean isKillEvent() {
        return this.killStartTime <= Time.nowLong() && Time.nowLong() <= this.killEndTime;
    }

    public boolean isCarnival1Event() {
        return this.carnival1StartTime <= Time.nowLong() && Time.nowLong() <= this.carnival1EndTime;
    }

    public int getStageCurNum() {
        int curNum = 0;
        curNum += (powerStartTime > 0 && powerStartTime <= Time.nowLong() ? 1 : 0);
        curNum += (recruitStartTime > 0 && recruitStartTime <= Time.nowLong() ? 1 : 0);
        curNum += (farmStartTime > 0 && farmStartTime <= Time.nowLong() ? 1 : 0);
        curNum += (npcStartTime > 0 && npcStartTime <= Time.nowLong() ? 1 : 0);
        curNum += (killStartTime > 0 && killStartTime <= Time.nowLong() ? 1 : 0);
        curNum += (carnival1StartTime > 0 && carnival1StartTime <= Time.nowLong() ? 1 : 0);
        return curNum;
    }

    public int getStageTotalNum() {
        int totalNum = 0;
        totalNum += (powerStartTime > 0 ? 1 : 0);
        totalNum += (recruitStartTime > 0 ? 1 : 0);
        totalNum += (farmStartTime > 0 ? 1 : 0);
        totalNum += (npcStartTime > 0 ? 1 : 0);
        totalNum += (killStartTime > 0 ? 1 : 0);
        totalNum += (carnival1StartTime > 0 ? 1 : 0);
        return totalNum;
    }

    public String getStageStr() {
        return " " + getStageCurNum() + "/" + getStageTotalNum() + " ";
    }

    public long getMaxEndTime() {
        List<Long> list = Lists.newArrayList();
        list.add(this.powerStartTime);
        list.add(this.powerEndTime);
        list.add(this.recruitStartTime);
        list.add(this.recruitEndTime);
        list.add(this.farmStartTime);
        list.add(this.farmEndTime);
        list.add(this.npcStartTime);
        list.add(this.npcEndTime);
        list.add(this.killStartTime);
        list.add(this.killEndTime);
        list.add(this.carnival1StartTime);
        list.add(this.carnival1EndTime);
        return GameUtility.maxLong(list);
    }

    public SuperCycleType getCurType() {
        if (this.isPowerEvent()) {
            return SuperCycleType.power_score;
        } else if (this.isRecruitEvent()) {
            return SuperCycleType.recruit_score;
        } else if (this.isNpcEvent()) {
            return SuperCycleType.npc_score;
        } else if (this.isFarmEvent()) {
            return SuperCycleType.farm_score;
        } else if (this.isKillEvent()) {
            return SuperCycleType.kill_score;
        } else if (this.isCarnival1Event()) {
            return SuperCycleType.carnival1_score;
        }
        return null;
    }

    public long[] getCurStageInterval() {
        SuperCycleType t = this.getCurType();
        if (t != null) {
            switch (t) {
            case power_score:
                return new long[] { this.powerStartTime, this.powerEndTime };
            case recruit_score:
                return new long[] { this.recruitStartTime, this.recruitEndTime };
            case npc_score:
                return new long[] { this.npcStartTime, this.npcEndTime };
            case farm_score:
                return new long[] { this.farmStartTime, this.farmEndTime };
            case kill_score:
                return new long[] { this.killStartTime, this.killEndTime };
            case carnival1_score:
                return new long[] { this.carnival1StartTime, this.carnival1EndTime };
            }
        }
        return new long[] { weekStartTime, weekStartTime + Time.Week };
    }

}
