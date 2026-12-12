package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.configs.AllianceBuildingConfManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "alib")
public class AllianceBuildingInfo extends BurnableBuilding implements SqlObject {
    private static final long serialVersionUID = -2851543003641161353L;
    public static final String EntryTableName = "alliance_building";

    long id;
    long allianceId;
    int gid;
    int level = 0;
    long nodeId;
    boolean demolished;
    int rebuildCdFinishTime;
    long battleId;
    long globalStateId;
    long lastAttacker = UserInfo.ADMIN_USER;
    int expiredTime;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        id = rs.getLong("id");
        allianceId = rs.getLong("alliance_id");
        gid = rs.getInt("gid");
        level = rs.getInt("level");
        nodeId = rs.getLong("node_id");
        demolished = rs.getBoolean("demolished");
        rebuildCdFinishTime = rs.getInt("rebuild_cd");
        battleId = rs.getLong("battle_id");
        globalStateId = rs.getLong("in_alliance_boss");
        lastAttacker = rs.getLong("last_attacker");
        expiredTime = rs.getInt("expired_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "alliance_id", "gid", "level", "node_id", "demolished", "rebuild_cd", "start_burn_time", "finish_burn_time", "start_recover_time", "hp", "burning", "battle_id",
                "recovering", "in_alliance_boss", "last_attacker", "expired_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, allianceId, gid, level, nodeId, demolished, rebuildCdFinishTime, startBurnTime, finishBurnTime, startRecoverTime, hp, burning, this.battleId, this.recovering,
                globalStateId, this.lastAttacker, expiredTime };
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
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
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

    public long getNodeId() {
        return nodeId;
    }

    public void setNodeId(long nodeId) {
        this.nodeId = nodeId;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public void setDemolished(boolean demolished) {
        this.demolished = demolished;
    }

    public boolean isDemolished() {
        return demolished;
    }

    public boolean isConstructing() {
        return !isDemolished() && this.getRebuildCdLeftTime() > 0;
    }

    public int getRebuildCdFinishTime() {
        return rebuildCdFinishTime;
    }

    public void setRebuildCdFinishTime(int rebuildCdFinishTime) {
        this.rebuildCdFinishTime = rebuildCdFinishTime;
    }

    public void clearAttackers() {
        this.lastAttacker = UserInfo.ADMIN_USER;
        this.battleId = 0;
    }

    public long getBattleId() {
        return battleId;
    }

    public void setBattleId(long battleId) {
        this.battleId = battleId;
    }

    public int getRebuildCdLeftTime() {
        return Math.max(0, (int) (rebuildCdFinishTime - Time.nowInt()));
    }

    public int maxHp() {
        return AllianceBuildingConfManager.getInstance().getAllianceBuildingConf(gid).getHp();
    }

    public boolean isBurnTo0() {
        boolean toZero = false;
        if (!this.isDemolished() && this.isBurning()) {
            int burntime = Math.max(this.getFinishBurnTime() - Time.nowInt(), 0);
            if (this.getHp() <= burntime * GlobalConf.instance.getBuildingHpBurnSpeed() / 3600) {
                toZero = true;
            }
        }
        return toZero;
    }

    public boolean isHpLow() {
        return this.maxHp() * 0.2d > this.getHp();
    }

    @Override
    public int getHp() {
        if (isFlagInAllianceBoss()) {
            int currentHp = hp;
            if (burning) {
                long temp = ((long) (Math.min(Time.nowInt(), finishBurnTime) - startBurnTime)) * GlobalConf.instance.getAllianceBossAttackFlagDamagePerHour();
                currentHp = (int) Math.floor(hp - temp / 3600.0f);
            }
            return currentHp;
        } else {
            return super.getHp();
        }
    }

    public boolean isFlagInAllianceBoss() {
        return globalStateId > 0 && gid == GlobalType.mapAllianceFlag.id();
    }

    public void setGlobalStateId(long globalStateId) {
        LoggerService.trace("id:{},bossOpen:{}", id, globalStateId);
        this.globalStateId = globalStateId;
    }

    public void resetRecovering() {
        this.recovering = false;
    }

    //测试方法，在不改变建筑状态的前提下修改建筑的hp,请只用于测试
    public void testSetBuildingHp(int hp) {
        Assertion.isTrue(hp >= 0 && hp <= this.maxHp(), "hp error!hp=%d", hp);
        startRecoverTime = startBurnTime = finishBurnTime = Time.nowInt();
        this.hp = hp;
    }

    public long getGlobalStateId() {
        return globalStateId;
    }

    public long getLastAttacker() {
        return lastAttacker;
    }

    public AllianceBuildingInfo setLastAttacker(long lastAttacker) {
        this.lastAttacker = lastAttacker;
        return this;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.Alliance;
    }

    public int getExpiredTime() {
        return expiredTime;
    }

    public void setExpiredTime(int expiredTime) {
        this.expiredTime = expiredTime;
    }
    
    public boolean isTakeEffect() {
        if (AllianceBuildingConfManager.getInstance().isHonourBuilding(gid)) {
            return !demolished && nodeId != -1 && (expiredTime == 0 || expiredTime >= Time.nowInt());
        } else {
            return !demolished;
        }
    }
    
}
