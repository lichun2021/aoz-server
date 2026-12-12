package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.AllianceSkillStatus;
import com.camelgames.doomsdayserver.configs.AllianceSkillConf;
import com.camelgames.doomsdayserver.configs.AllianceSkillConfManager;
import com.camelgames.doomsdayserver.configs.AllianceSkillConf.AllianceSkillLevelConf;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "ali_skill")
public class AllianceSkill extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 111182742876138951L;
    long id;
    long allianceId;
    int gid;
    int level;
    int xp;
    int finishTime;
    AllianceSkillStatus status;
    transient Object[] oldColumnValue;
    public final static int NOT_OPEN = -1;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.allianceId = rs.getLong("alliance_id");
        this.gid = rs.getInt("gid");
        this.level = rs.getInt("level");
        this.xp = rs.getInt("xp");
        this.finishTime = rs.getInt("finish_time");
        this.status = IdEnum.get(AllianceSkillStatus.class, rs.getInt("status"));
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "alliance_id", "gid", "level", "xp", "finish_time", "status" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, allianceId, gid, level, xp, finishTime, status.id() };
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
        return new String[] { "xp" };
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
        return "alliance_skill";
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getXp() {
        return xp;
    }

    public void setXp(int xp) {
        this.xp = xp;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.Alliance;
    }

    public int getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(int finishTime) {
        this.finishTime = finishTime;
    }

    public AllianceSkillStatus getStatus() {
        return status;
    }

    public void setStatus(AllianceSkillStatus status) {
        this.status = status;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    private boolean isTimeout() {
        return Time.nowInt() >= finishTime;
    }
    public void setCoolDown(int startTime) {
        AllianceSkillConf skillConf = AllianceSkillConfManager.instance.getSkillConf(this.getGid());
        AllianceSkillLevelConf levelConf = skillConf.getLevelConfig(this.getLevel());
        this.setStatus(AllianceSkillStatus.cd);
        this.setFinishTime(startTime + levelConf.getCoolDownSecond());
    }
    private void setAfterActiveCoolDown() {
        setCoolDown(this.finishTime);
    }

    public void setActive() {
        AllianceSkillConf skillConf = AllianceSkillConfManager.instance.getSkillConf(this.getGid());
        AllianceSkillLevelConf levelConf = skillConf.getLevelConfig(this.getLevel());
        this.setStatus(AllianceSkillStatus.active);
        this.setFinishTime(Time.nowInt() + levelConf.getEffectSecond());
    }

    public void setIdle() {
        this.setStatus(AllianceSkillStatus.idle);
        this.setFinishTime(0);
    }

    public boolean checkStatusChange() {
        boolean isChange = false;
        if (status == AllianceSkillStatus.active) {
            if (this.isTimeout()) {
                this.setAfterActiveCoolDown();
                isChange = true;
            }
        }
        if (status == AllianceSkillStatus.cd) {
            if (isTimeout()) {
                setIdle();
                isChange = true;
            }
        }
        return isChange;
    }
}