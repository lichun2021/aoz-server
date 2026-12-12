package com.camelgames.doomsdayserver.supercycle.bean.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService.SuperCycleType;
import com.camelgames.doomsdayserver.supercycle.bean.gamedb.SuperCycleBatchOperation;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "super_cycle_war_alli_")
public class SuperCycleWarAlli extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "super_cycle_war_alli";

    private long id;
    private long warId;
    private long allianceId;
    private int serverId;
    private long powerScore;// 战力
    private long recruitScore;// 招募
    private long farmScore;// 采集
    private long npcScore;// 打怪
    private long killScore;// 杀敌
    private long totalScore;// 最强
    private String alliName = "";
    private long carnival1Score;
    private long carnivalRobScore;//争夺殿增加积分
	private long carnivalLostScore;//争夺殿损失积分

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        warId = rs.getLong("war_id");
        allianceId = rs.getLong("alliance_id");
        serverId = rs.getInt("server_id");
        powerScore = rs.getLong("power_score");
        recruitScore = rs.getLong("recruit_score");
        farmScore = rs.getLong("farm_score");
        npcScore = rs.getLong("npc_score");
        killScore = rs.getLong("kill_score");
        totalScore = rs.getLong("total_score");
        alliName = rs.getString("alli_name");
        carnival1Score = rs.getLong("carnival1_score");
        carnivalRobScore = rs.getLong("carnival_rob_score");
        carnivalLostScore = rs.getLong("carnival_lost_score");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "war_id", "alliance_id", "server_id", "power_score", "recruit_score", "farm_score", "npc_score", "kill_score",
                "total_score", "alli_name", "carnival1_score","carnival_rob_score", "carnival_lost_score" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, warId, allianceId, serverId, powerScore, recruitScore, farmScore, npcScore, killScore, totalScore, alliName, carnival1Score,  carnivalRobScore, carnivalLostScore };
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
        return new String[] { "power_score", "recruit_score", "farm_score", "npc_score", "kill_score", "total_score", "carnival1_score", "carnival_rob_score", "carnival_lost_score" };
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

    public long getAllianceId() {
        return allianceId;
    }

    public int getServerId() {
        return serverId;
    }

    public long getPowerScore() {
        return powerScore;
    }

    public long getRecruitScore() {
        return recruitScore;
    }

    public long getFarmScore() {
        return farmScore;
    }

    public long getNpcScore() {
        return npcScore;
    }

    public long getKillScore() {
        return killScore;
    }

    public long getTotalScore() {
        return totalScore;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public void setPowerScore(long powerScore) {
        this.powerScore = powerScore;
    }

    public void setRecruitScore(long recruitScore) {
        this.recruitScore = recruitScore;
    }

    public void setFarmScore(long farmScore) {
        this.farmScore = farmScore;
    }

    public void setNpcScore(long npcScore) {
        this.npcScore = npcScore;
    }

    public void setKillScore(long killScore) {
        this.killScore = killScore;
    }

    public void setTotalScore(long totalScore) {
        this.totalScore = totalScore;
    }

    public String getAlliName() {
        return alliName;
    }

    public void setAlliName(String alliName) {
        this.alliName = alliName;
    }

    public long getCarnival1Score() {
        return carnival1Score;
    }


    public void setCarnival1Score(long carnival1Score) {
        this.carnival1Score = carnival1Score;
    }
    
    public long getCarnivalRobScore() {
		return carnivalRobScore;
	}

	public void setCarnivalRobScore(long carnivalRobScore) {
		this.carnivalRobScore = carnivalRobScore;
	}

	public long getCarnivalLostScore() {
		return carnivalLostScore;
	}

	public void setCarnivalLostScore(long carnivalLostScore) {
		this.carnivalLostScore = carnivalLostScore;
	}


    public void addBatchOperation(SuperCycleBatchOperation o) {
        this.serverId = o.getServerId();
        this.powerScore = Math.max(0, this.powerScore + o.getPowerScore());
        this.recruitScore = Math.max(0, this.recruitScore + o.getRecruitScore());
        this.farmScore = Math.max(0, this.farmScore + o.getFarmScore());
        this.npcScore = Math.max(0, this.npcScore + o.getNpcScore());
        
        long opKillScore =  o.getKillScore();
        long opCarnival1Score = o.getCarnival1Score();
        if(opKillScore >= 0) {
        	this.killScore = Math.max(0, this.killScore + o.getKillScore());
        }else {
			LoggerService.error("addBatchOperation killScore error alli:{},score:{}",o.getAllianceId(),o.getKillScore());
			opKillScore = 0;
		}
        if(opCarnival1Score >= 0) {
        	this.carnival1Score = Math.max(0, this.carnival1Score + o.getCarnival1Score());
        }else {
        	LoggerService.error("addBatchOperation carnival1Score error alli:{},score:{}",o.getAllianceId(),o.getCarnival1Score());
        	opCarnival1Score = 0; 
		}
        this.carnivalRobScore = Math.max(0, this.carnivalRobScore + o.getCarnivalRobScore());
        this.carnivalLostScore = Math.max(0, this.carnivalLostScore + o.getCarnivalLostScore());
        this.totalScore = Math.max(0,
                this.totalScore + o.getPowerScore() + o.getRecruitScore() + o.getFarmScore() + o.getNpcScore() + opKillScore + opCarnival1Score + o.getCarnivalRobScore() - o.getCarnivalLostScore());
        this.alliName = o.getAlliName();
    }

    public long getStageScore(SuperCycleType type) {
        if (type == SuperCycleType.power_score) {
            return this.powerScore;
        } else if (type == SuperCycleType.recruit_score) {
            return this.recruitScore;
        } else if (type == SuperCycleType.farm_score) {
            return this.farmScore;
        } else if (type == SuperCycleType.npc_score) {
            return this.npcScore;
        } else if (type == SuperCycleType.kill_score) {
            return this.killScore;
        } else if (type == SuperCycleType.carnival1_score) {
            return this.carnival1Score;
        }
        return 0;
    }
}
