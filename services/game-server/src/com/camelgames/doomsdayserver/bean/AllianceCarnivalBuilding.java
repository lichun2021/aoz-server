package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.configs.AllianceBuildingConfManager;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "ali_c_b")
public class AllianceCarnivalBuilding extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -2851543003641161353L;
    public static final String EntryTableName = "alliance_carnival_building";

    long allianceId;
    int gid;
    int level = 0;
    long nodeId;
    boolean demolished;
    long battleId;
    long lastAttacker = UserInfo.ADMIN_USER;
    int expiredTime;
    int score;

	transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        allianceId = rs.getLong("alliance_id");
        gid = rs.getInt("gid");
        level = rs.getInt("level");
        nodeId = rs.getLong("node_id");
        demolished = rs.getBoolean("demolished");
        battleId = rs.getLong("battle_id");
        lastAttacker = rs.getLong("last_attacker");
        expiredTime = rs.getInt("expired_time");
        score = rs.getInt("score");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "alliance_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] {  "alliance_id", "gid", "level", "node_id", "demolished", "battle_id",
                 "last_attacker", "expired_time", "score" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { allianceId, gid, level, nodeId, demolished,  this.battleId,
                this.lastAttacker, expiredTime, score};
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
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { allianceId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.allianceId = id;
    }

    @Override
    public long getEntryObjectId() {
        return allianceId;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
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



    public long getLastAttacker() {
        return lastAttacker;
    }

    public AllianceCarnivalBuilding setLastAttacker(long lastAttacker) {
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
    
    public int getScore() {
		return score;
	}

	public void setScore(int score) {
		this.score = score;
	}
	
	public void decScore(int score) {
		this.score = Math.max(0, this.score - score);
	}
    
    public boolean isTakeEffect() {
        if (AllianceBuildingConfManager.getInstance().isHonourBuilding(gid)) {
            return !demolished && nodeId != -1 && (expiredTime == 0 || expiredTime >= Time.nowInt());
        } else {
            return !demolished;
        }
    }
    
}
