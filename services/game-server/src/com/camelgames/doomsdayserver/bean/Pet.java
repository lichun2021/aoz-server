package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.PetStatus;
import com.camelgames.doomsdayserver.configs.PetAdvanceConf;
import com.camelgames.doomsdayserver.configs.PetConfManager;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "pet")
public class Pet extends EntryObject implements SqlObject {

    /**
     * 
     */
    private static final long serialVersionUID = 3721732620851985498L;
    long userId;
    String name;
    int gid;
    PetStatus status;
    int xp;
    int advanceLevel = 0;
    int finishTime;
    int stamina;
    int lastUpdateStaminaTime;
    long troopId;
    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        userId = rs.getLong("user_id");
        name = rs.getString("name");
        gid = rs.getInt("gid");
        advanceLevel = rs.getInt("advance_level");
        status = IdEnum.get(PetStatus.class, rs.getInt("status"));
        xp = rs.getInt("xp");
        finishTime = rs.getInt("finish_time");
        stamina = rs.getInt("stamina");
        lastUpdateStaminaTime = rs.getInt("last_update_stamina_time");
        troopId = rs.getLong("troop_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "name", "gid", "advance_level", "status", "xp", "finish_time", "stamina", "last_update_stamina_time", "troop_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, name, gid,  advanceLevel, status.id(), xp, finishTime, stamina, lastUpdateStaminaTime, troopId };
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
        return "pet";
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return userId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    @Override
    public String toString() {
        return String.format("");
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public PetStatus getStatus() {
        return status;
    }

    public void setStatus(PetStatus status) {
        this.status = status;
    }

    public int getXp() {
        return xp;
    }

    public void setXp(int xp) {
        this.xp = xp;
    }

    public int getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(int finishTime) {
        this.finishTime = finishTime;
    }

    public int getStamina() {
        return stamina;
    }

    public void setStamina(int stamina) {
        this.stamina = stamina;
    }

    public int getAdvanceLevel() {
        return advanceLevel;
    }

    public void setAdvanceLevel(int advanceLevel) {
        this.advanceLevel = advanceLevel;
    }

    public int getLastUpdateStaminaTime() {
        return lastUpdateStaminaTime;
    }

    public void setLastUpdateStaminaTime(int lastUpdateStaminaTime) {
        this.lastUpdateStaminaTime = lastUpdateStaminaTime;
    }

    public boolean isIdle() {
        return troopId == 0;
    }

    public long getTroopId() {
        return troopId;
    }

    public void setTroopId(long troopId) {
        this.troopId = troopId;
    }

    public void setIdle() {
        this.troopId = 0;
    }

    public List<Integer> getPetActiveSkillGids() {
        WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(gid);
        
        PetAdvanceConf advanceConf = PetConfManager.getInstance().getPetAdvanceLevelConf(warriorConf.getWtype(), getAdvanceLevel());
        return advanceConf.getActivateSkill();
    }
}