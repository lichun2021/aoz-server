package com.camelgames.doomsdayserver.supercarnival.centerdb;

import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "super_carnival_war_rob_alli")
public class SuperCarnivalWarRobAlli extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "super_carnival_war_rob_alli";

    private long id;
    private long warId;
    private int serverId;
    private long allianceId;
    private int rank;
	private long score;
    private long startAttackTime;
    private String alliName = "";

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.warId = rs.getLong("war_id");
        this.serverId = rs.getInt("server_id");
        this.allianceId = rs.getLong("alliance_id");
        this.rank = rs.getInt("rank");
        this.score = rs.getLong("score");
        this.startAttackTime = rs.getLong("start_attack_time");
        alliName = rs.getString("alli_name");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "war_id", "server_id", "alliance_id", "`rank`","score", "start_attack_time", "alli_name" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.warId, this.serverId, this.allianceId, this.rank,this.score, this.startAttackTime, this.alliName };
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
        return new String[] { "war_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] { "score" };
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.warId };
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

    public long getWarId() {
        return warId;
    }

    public int getServerId() {
        return serverId;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public long getScore() {
        return score;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }
    
    public int getRank() {
		return rank;
	}

	public void setRank(int rank) {
		this.rank = rank;
	}

    public void setScore(long score) {
        this.score = score;
    }

    public void addScore(long addScore) {
        this.score += addScore;
    }

    public String getAlliName() {
        return alliName;
    }

    public void setAlliName(String alliName) {
        this.alliName = alliName;
    }

    public long getStartAttackTime() {
        return startAttackTime;
    }

    public void setStartAttackTime(long startAttackTime) {
        this.startAttackTime = startAttackTime;
    }

    public boolean canInBattle(long time) {
        int battleHour = GlobalConf.instance.getKeDayBattleTime();
        if (rank >= 4) {
            return true;
        } else {
            if (startAttackTime > 0) {
                if (Time.isSameDay(time, startAttackTime)) {
                    if (time > startAttackTime) {
                        return startAttackTime + battleHour * Time.Hour >= time;
                    } else {
                        return time + Time.Day <= startAttackTime + battleHour * Time.Hour;
                    }
                }
                return false;
            } else {
                return Time.isSameDay(time, time - Time.Day + battleHour * Time.Hour);
            }
        }
    }

    public boolean isLocalRealm() {
        return this.serverId == ConstantConfig.server_id;
    }

}