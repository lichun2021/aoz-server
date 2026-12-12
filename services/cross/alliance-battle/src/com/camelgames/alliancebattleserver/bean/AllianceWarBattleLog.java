package com.camelgames.alliancebattleserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "AllianceWarBattleLog_")
public class AllianceWarBattleLog extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "alliance_war_battle_log";

    private long id;
    private long userId;
    private long warId;
    private long wound;
    private long kill;
    private long createTime = Time.nowLong();
    
    private long allianceId;
  
    private long wound_1_3;
    private long wound_4_6;
    private long wound_7_9;
    private long wound_10;
    
    private long kill_1_3;
    private long kill_4_6;
    private long kill_7_9;
    private long kill_10;
    

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.warId = rs.getLong("war_id");
        this.wound = rs.getLong("wound");
        this.kill = rs.getLong("kill_count");
        this.createTime = rs.getLong("create_time");
        
        this.allianceId = rs.getLong("alliance_id");
        this.wound_1_3 = rs.getLong("wound_1_3");
        this.wound_4_6 = rs.getLong("wound_4_6");
        this.wound_7_9 = rs.getLong("wound_7_9");
        this.wound_10 = rs.getLong("wound_10");
        
        this.kill_1_3 = rs.getLong("kill_1_3");
        this.kill_4_6 = rs.getLong("kill_4_6");
        this.kill_7_9 = rs.getLong("kill_7_9");
        this.kill_10 = rs.getLong("kill_10");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "war_id", "wound", "kill_count", "create_time","alliance_id","wound_1_3","wound_4_6",
                "wound_7_9","wound_10", "kill_1_3","kill_4_6","kill_7_9","kill_10"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.warId, this.wound, this.kill, this.createTime,
                this.allianceId,this.wound_1_3,this.wound_4_6,this.wound_7_9,this.wound_10,this.kill_1_3,this.kill_4_6,this.kill_7_9,this.kill_10};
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
        return new String[] { "user_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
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

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public long getWound() {
        return wound;
    }

    public void setWound(long wound) {
        this.wound = wound;
    }

    public long getKill() {
        return kill;
    }

    public void setKill(long kill) {
        this.kill = kill;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }
    
    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public long getWound_1_3() {
        return wound_1_3;
    }

    public void setWound_1_3(long wound_1_3) {
        this.wound_1_3 = wound_1_3;
    }

    public long getWound_4_6() {
        return wound_4_6;
    }

    public void setWound_4_6(long wound_4_6) {
        this.wound_4_6 = wound_4_6;
    }

    public long getWound_7_9() {
        return wound_7_9;
    }

    public void setWound_7_9(long wound_7_9) {
        this.wound_7_9 = wound_7_9;
    }

    public long getWound_10() {
        return wound_10;
    }

    public void setWound_10(long wound_10) {
        this.wound_10 = wound_10;
    }

    public long getKill_1_3() {
        return kill_1_3;
    }

    public void setKill_1_3(long kill_1_3) {
        this.kill_1_3 = kill_1_3;
    }

    public long getKill_4_6() {
        return kill_4_6;
    }

    public void setKill_4_6(long kill_4_6) {
        this.kill_4_6 = kill_4_6;
    }

    public long getKill_7_9() {
        return kill_7_9;
    }

    public void setKill_7_9(long kill_7_9) {
        this.kill_7_9 = kill_7_9;
    }

    public long getKill_10() {
        return kill_10;
    }

    public void setKill_10(long kill_10) {
        this.kill_10 = kill_10;
    }


}