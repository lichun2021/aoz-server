package com.camelgames.doomsdayserver.bean.oplog;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "operate_troop_log_")
public class OperateTroopLog extends OperateLog {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "operate_troop_log";

    private long losePower;
    private long raisePower;
    private long loseTroop;
    private long woundTroop;
    private long addTroop;
    
    private long dead1;
    private long dead2;
    private long dead3;
    private long dead4;
    private long dead5;
    private long dead6;
    private long dead7;
    private long dead8;
    private long dead9;
    private long dead10;
    private long dead11;
    private long dead12;
    private long dead13;
    
    private long wound1;
    private long wound2;
    private long wound3;
    private long wound4;
    private long wound5;
    private long wound6;
    private long wound7;
    private long wound8;
    private long wound9;
    private long wound10;
    private long wound11;
    private long wound12;
    private long wound13;
    
    private long allianceId;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        losePower = rs.getLong("losePower");
        raisePower = rs.getLong("raisePower");
        loseTroop = rs.getLong("loseTroop");
        woundTroop = rs.getLong("woundTroop");
        addTroop = rs.getLong("addTroop");
        dead1 = rs.getLong("dead1");
        dead2 = rs.getLong("dead2");
        dead3 = rs.getLong("dead3");
        dead4 = rs.getLong("dead4");
        dead5 = rs.getLong("dead5");
        dead6 = rs.getLong("dead6");
        dead7 = rs.getLong("dead7");
        dead8 = rs.getLong("dead8");
        dead9 = rs.getLong("dead9");
        dead10 = rs.getLong("dead10");
        dead11 = rs.getLong("dead11");
        dead12 = rs.getLong("dead12");
        dead13 = rs.getLong("dead13");
        
        wound1 = rs.getLong("wound1");
        wound2 = rs.getLong("wound2");
        wound3 = rs.getLong("wound3");
        wound4 = rs.getLong("wound4");
        wound5 = rs.getLong("wound5");
        wound6 = rs.getLong("wound6");
        wound7 = rs.getLong("wound7");
        wound8 = rs.getLong("wound8");
        wound9 = rs.getLong("wound9");
        wound10 = rs.getLong("wound10");
        wound11 = rs.getLong("wound11");
        wound12 = rs.getLong("wound12");
        wound13 = rs.getLong("wound13");
        allianceId = rs.getLong("alliance_id");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "uid", "date_id", "last_time", "city_level", "losePower", "raisePower", "loseTroop", "woundTroop", "addTroop",
                "dead1", "dead2", "dead3", "dead4", "dead5", "dead6", "dead7", "dead8", "dead9", "dead10", "dead11", "dead12", "dead13",
                "wound1", "wound2", "wound3", "wound4", "wound5", "wound6", "wound7", "wound8", "wound9", "wound10", "wound11", "wound12", "wound13",
                "alliance_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, uid, dateId, lastTime, this.cityLevel, losePower, raisePower, loseTroop, woundTroop, addTroop, 
                dead1, dead2, dead3, dead4, dead5, dead6, dead7, dead8, dead9, dead10, dead11, dead12, dead13,
                wound1, wound2, wound3, wound4, wound5, wound6, wound7, wound8, wound9, wound10, wound11, wound12, wound13,
                allianceId };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] { "losePower", "raisePower", "loseTroop", "woundTroop", "addTroop",
                "dead1", "dead2", "dead3", "dead4", "dead5", "dead6", "dead7", "dead8", "dead9", "dead10", "dead11", "dead12", "dead13",
                "wound1", "wound2", "wound3", "wound4", "wound5", "wound6", "wound7", "wound8", "wound9", "wound10", "wound11", "wound12", "wound13" };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getLosePower() {
        return losePower;
    }

    public void setLosePower(long losePower) {
        this.losePower = losePower;
    }

    public long getRaisePower() {
        return raisePower;
    }

    public void setRaisePower(long raisePower) {
        this.raisePower = raisePower;
    }

    public long getLoseTroop() {
        return loseTroop;
    }

    public void setLoseTroop(long loseTroop) {
        this.loseTroop = loseTroop;
    }

    public long getWoundTroop() {
        return woundTroop;
    }

    public void setWoundTroop(long woundTroop) {
        this.woundTroop = woundTroop;
    }

    public long getAddTroop() {
        return addTroop;
    }

    public void setAddTroop(long addTroop) {
        this.addTroop = addTroop;
    }

    public long getDead1() {
        return dead1;
    }

    public void setDead1(long dead1) {
        this.dead1 = dead1;
    }

    public long getDead2() {
        return dead2;
    }

    public void setDead2(long dead2) {
        this.dead2 = dead2;
    }

    public long getDead3() {
        return dead3;
    }

    public void setDead3(long dead3) {
        this.dead3 = dead3;
    }

    public long getDead4() {
        return dead4;
    }

    public void setDead4(long dead4) {
        this.dead4 = dead4;
    }

    public long getDead5() {
        return dead5;
    }

    public void setDead5(long dead5) {
        this.dead5 = dead5;
    }

    public long getDead6() {
        return dead6;
    }

    public void setDead6(long dead6) {
        this.dead6 = dead6;
    }

    public long getDead7() {
        return dead7;
    }

    public void setDead7(long dead7) {
        this.dead7 = dead7;
    }

    public long getDead8() {
        return dead8;
    }

    public void setDead8(long dead8) {
        this.dead8 = dead8;
    }

    public long getDead9() {
        return dead9;
    }

    public void setDead9(long dead9) {
        this.dead9 = dead9;
    }

    public long getDead10() {
        return dead10;
    }

    public void setDead10(long dead10) {
        this.dead10 = dead10;
    }

    public long getDead11() {
        return dead11;
    }

    public void setDead11(long dead11) {
        this.dead11 = dead11;
    }

    public long getWound1() {
        return wound1;
    }

    public void setWound1(long wound1) {
        this.wound1 = wound1;
    }

    public long getWound2() {
        return wound2;
    }

    public void setWound2(long wound2) {
        this.wound2 = wound2;
    }

    public long getWound3() {
        return wound3;
    }

    public void setWound3(long wound3) {
        this.wound3 = wound3;
    }

    public long getWound4() {
        return wound4;
    }

    public void setWound4(long wound4) {
        this.wound4 = wound4;
    }

    public long getWound5() {
        return wound5;
    }

    public void setWound5(long wound5) {
        this.wound5 = wound5;
    }

    public long getWound6() {
        return wound6;
    }

    public void setWound6(long wound6) {
        this.wound6 = wound6;
    }

    public long getWound7() {
        return wound7;
    }

    public void setWound7(long wound7) {
        this.wound7 = wound7;
    }

    public long getWound8() {
        return wound8;
    }

    public void setWound8(long wound8) {
        this.wound8 = wound8;
    }

    public long getWound9() {
        return wound9;
    }

    public void setWound9(long wound9) {
        this.wound9 = wound9;
    }

    public long getWound10() {
        return wound10;
    }

    public void setWound10(long wound10) {
        this.wound10 = wound10;
    }

    public long getWound11() {
        return wound11;
    }

    public void setWound11(long wound11) {
        this.wound11 = wound11;
    }

    public void logAddTroop(Map<Integer, Integer> addMap, long allianceId) {
        this.raisePower += WarriorConfManager.getInstance().getWarriorPower(addMap);
        for (int n : addMap.values()) {
            this.addTroop += n;
        }
        this.lastTime = Time.nowInt();
        this.allianceId = allianceId;
    }

    public void logBattleTroop(Map<Integer, Integer> deathMap, Map<Integer, Integer> woundMap, long allianceId) {
        this.losePower += WarriorConfManager.getInstance().getWarriorPower(deathMap);
        for (Entry<Integer, Integer> ent : deathMap.entrySet()) {
            int gid = ent.getKey();
            int count = ent.getValue();
            WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(gid);
            if (conf != null) {
                switch (conf.getLevel()) {
                case 0:
                    this.dead1 += count;
                    break;
                case 1:
                    this.dead2 += count;
                    break;
                case 2:
                    this.dead3 += count;
                    break;
                case 3:
                    this.dead4 += count;
                    break;
                case 4:
                    this.dead5 += count;
                    break;
                case 5:
                    this.dead6 += count;
                    break;
                case 6:
                    this.dead7 += count;
                    break;
                case 7:
                    this.dead8 += count;
                    break;
                case 8:
                    this.dead9 += count;
                    break;
                case 9:
                    this.dead10 += count;
                    break;
                case 10:
                    this.dead11 += count;
                    break;
                case 11:
                    this.dead12 += count;
                    break;
                case 12:
                    this.dead13 += count;
                    break;
                default:
                    break;
                }
            }
            this.loseTroop += count;
        }
        for (Entry<Integer, Integer> ent : woundMap.entrySet()) {
            int gid = ent.getKey();
            int count = ent.getValue();
            WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(gid);
            if (conf != null) {
                switch (conf.getLevel()) {
                case 0:
                    this.wound1 += count;
                    break;
                case 1:
                    this.wound2 += count;
                    break;
                case 2:
                    this.wound3 += count;
                    break;
                case 3:
                    this.wound4 += count;
                    break;
                case 4:
                    this.wound5 += count;
                    break;
                case 5:
                    this.wound6 += count;
                    break;
                case 6:
                    this.wound7 += count;
                    break;
                case 7:
                    this.wound8 += count;
                    break;
                case 8:
                    this.wound9 += count;
                    break;
                case 9:
                    this.wound10 += count;
                    break;
                case 10:
                    this.wound11 += count;
                    break;
                case 11:
                    this.wound12 += count;
                    break;
                case 12:
                    this.wound13 += count;
                    break;
                default:
                    break;
                }
            }
            this.woundTroop += count;
        }
        this.lastTime = Time.nowInt();
        this.allianceId = allianceId;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

}