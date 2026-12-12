package com.camelgames.doomsdayserver.supercycle.bean.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.supercycle.bean.gamedb.SuperCycleBatchOperation;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "super_cycle_war_realm_")
public class SuperCycleWarRealm extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "super_cycle_war_realm";

    private long id;
    private long warId;
    private int serverId;
    private long powerScore;// 战力
    private boolean powerReward = false;
    private long recruitScore;// 招募
    private boolean recruitReward;
    private long farmScore;// 采集
    private boolean farmReward = false;
    private long npcScore;// 打怪
    private boolean npcReward;
    private long killScore;// 杀敌
    private boolean killReward;
    private long totalScore;// 最强
    private boolean totalReward;
    private boolean spaceWarTicket; // 免费发放时空门票
    private long carnival1Score;
    private boolean carnival1Reward;
    private long carnivalRobScore;//争夺殿增加积分
	private long carnivalLostScore;//争夺殿损失积分

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        warId = rs.getLong("war_id");
        serverId = rs.getInt("server_id");
        powerScore = rs.getLong("power_score");
        powerReward = rs.getBoolean("power_reward");
        recruitScore = rs.getLong("recruit_score");
        recruitReward = rs.getBoolean("recruit_reward");
        farmScore = rs.getLong("farm_score");
        farmReward = rs.getBoolean("farm_reward");
        npcScore = rs.getLong("npc_score");
        npcReward = rs.getBoolean("npc_reward");
        killScore = rs.getLong("kill_score");
        killReward = rs.getBoolean("kill_reward");
        totalScore = rs.getLong("total_score");
        totalReward = rs.getBoolean("total_reward");
        spaceWarTicket = rs.getBoolean("space_war_ticket");
        carnival1Score = rs.getLong("carnival1_score");
        carnival1Reward = rs.getBoolean("carnival1_reward");
        carnivalRobScore = rs.getLong("carnival_rob_score");
        carnivalLostScore = rs.getLong("carnival_lost_score");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "war_id", "server_id", "power_score", "power_reward", "recruit_score", "recruit_reward", "farm_score", "farm_reward", "npc_score", "npc_reward", "kill_score",
                "kill_reward", "total_score", "total_reward", "space_war_ticket", "carnival1_score", "carnival1_reward","carnival_rob_score", "carnival_lost_score" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, warId, serverId, powerScore, powerReward, recruitScore, recruitReward, farmScore, farmReward, npcScore, npcReward, killScore, killReward, totalScore, totalReward,
                spaceWarTicket, carnival1Score, carnival1Reward, carnivalRobScore, carnivalLostScore };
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
        return new String[] { "power_score", "recruit_score", "farm_score", "npc_score", "kill_score", "total_score", "space_war_free_ticket", "carnival1_score", "carnival_rob_score", "carnival_lost_score" };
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

    public long getPowerScore() {
        return powerScore;
    }

    public boolean isPowerReward() {
        return powerReward;
    }

    public long getRecruitScore() {
        return recruitScore;
    }

    public boolean isRecruitReward() {
        return recruitReward;
    }

    public long getFarmScore() {
        return farmScore;
    }

    public boolean isFarmReward() {
        return farmReward;
    }

    public long getNpcScore() {
        return npcScore;
    }

    public boolean isNpcReward() {
        return npcReward;
    }

    public long getKillScore() {
        return killScore;
    }

    public boolean isKillReward() {
        return killReward;
    }

    public long getTotalScore() {
        return totalScore;
    }

    public boolean isTotalReward() {
        return totalReward;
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

    public void setPowerScore(long powerScore) {
        this.powerScore = powerScore;
    }

    public void setPowerReward(boolean powerReward) {
        this.powerReward = powerReward;
    }

    public void setRecruitScore(long recruitScore) {
        this.recruitScore = recruitScore;
    }

    public void setRecruitReward(boolean recruitReward) {
        this.recruitReward = recruitReward;
    }

    public void setFarmScore(long farmScore) {
        this.farmScore = farmScore;
    }

    public void setFarmReward(boolean farmReward) {
        this.farmReward = farmReward;
    }

    public void setNpcScore(long npcScore) {
        this.npcScore = npcScore;
    }

    public void setNpcReward(boolean npcReward) {
        this.npcReward = npcReward;
    }

    public void setKillScore(long killScore) {
        this.killScore = killScore;
    }

    public void setKillReward(boolean killReward) {
        this.killReward = killReward;
    }

    public void setTotalScore(long totalScore) {
        this.totalScore = totalScore;
    }

    public void setTotalReward(boolean totalReward) {
        this.totalReward = totalReward;
    }

    public boolean isSpaceWarTicket() {
        return spaceWarTicket;
    }

    public void setSpaceWarTicket(boolean spaceWarTicket) {
        this.spaceWarTicket = spaceWarTicket;
    }

    public long getCarnival1Score() {
        return carnival1Score;
    }

    public boolean isCarnival1Reward() {
        return carnival1Reward;
    }

    public void setCarnival1Score(long carnival1Score) {
        this.carnival1Score = carnival1Score;
    }

    public void setCarnival1Reward(boolean carnival1Reward) {
        this.carnival1Reward = carnival1Reward;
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
        this.powerScore = Math.max(0, this.powerScore + o.getPowerScore());
        this.recruitScore = Math.max(0, this.recruitScore + o.getRecruitScore());
        this.farmScore = Math.max(0, this.farmScore + o.getFarmScore());
        this.npcScore = Math.max(0, this.npcScore + o.getNpcScore());
        
        long opKillScore =  o.getKillScore();
        long opCarnival1Score = o.getCarnival1Score();
        if(opKillScore >= 0) {
        	this.killScore = Math.max(0, this.killScore + o.getKillScore());
        }else {
			LoggerService.error("addBatchOperation killScore error server:{},score:{}",o.getServerId(),o.getKillScore());
			opKillScore = 0;
		}
        if(opCarnival1Score >= 0) {
        	this.carnival1Score = Math.max(0, this.carnival1Score + o.getCarnival1Score());
        }else {
        	LoggerService.error("addBatchOperation carnival1Score error server:{},score:{}",o.getServerId(),o.getCarnival1Score());
        	opCarnival1Score = 0; 
		}
        
        this.killScore = Math.max(0, this.killScore + o.getKillScore());
        this.carnival1Score = Math.max(0, this.carnival1Score + o.getCarnival1Score());
        
        this.carnivalRobScore = Math.max(0, this.carnivalRobScore + o.getCarnivalRobScore());
        this.carnivalLostScore = Math.max(0, this.carnivalLostScore + o.getCarnivalLostScore());
        this.totalScore = Math.max(0,
                this.totalScore + o.getPowerScore() + o.getRecruitScore() + o.getFarmScore() + o.getNpcScore() + opKillScore + opCarnival1Score + o.getCarnivalRobScore() - o.getCarnivalLostScore());
    }

}
