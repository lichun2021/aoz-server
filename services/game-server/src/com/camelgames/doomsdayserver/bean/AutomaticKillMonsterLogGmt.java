package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAutomaticKMLog;

@CacheAnnotation(prefix = "automatic_kill_monster_log_gmt")
public class AutomaticKillMonsterLogGmt extends EntryObject implements SqlObject {

    public static final String EntryTableName = "automatic_kill_monster_log_gmt";

    private static final long serialVersionUID = -1365494393629855471L;

    private long id;
    private long userId;
    private int autoState;
    private int extState;
    private int battleTime;
    private int monsterLv;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.autoState = rs.getInt("auto_state");
        this.extState = rs.getInt("ext_state");
        this.battleTime = rs.getInt("battle_time");
        this.monsterLv = rs.getInt("monster_lv");

    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "auto_state", "ext_state", "battle_time", "monster_lv" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.autoState, this.extState, this.battleTime, this.monsterLv };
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
        return new String[] { "user_id" };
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
        return new long[] { this.userId };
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

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public int getAutoState() {
        return autoState;
    }

    public void setAutoState(int autoState) {
        this.autoState = autoState;
    }

    public int getExtState() {
        return extState;
    }

    public void setExtState(int extState) {
        this.extState = extState;
    }

    public int getBattleTime() {
        return battleTime;
    }

    public void setBattleTime(int battleTime) {
        this.battleTime = battleTime;
    }

    public int getMonsterLv() {
        return monsterLv;
    }

    public void setMonsterLv(int monsterLv) {
        this.monsterLv = monsterLv;
    }
    
    public ViewAutomaticKMLog creatView() {
        ViewAutomaticKMLog log = new ViewAutomaticKMLog();
        log.autoState = this.autoState;
        log.time = this.battleTime;
        log.monsterLv = this.monsterLv;
        return log;  
    }
    
    public void copy(AutomaticKillMonsterLog akm) {
        this.userId = akm.getUserId();
        this.autoState = akm.getAutoState();
        this.extState = akm.getExtState();
        this.battleTime = akm.getBattleTime();
        this.monsterLv = akm.getMonsterLv();
    }
}
