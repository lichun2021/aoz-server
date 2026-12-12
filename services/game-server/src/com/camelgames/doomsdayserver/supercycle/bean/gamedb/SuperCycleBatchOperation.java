package com.camelgames.doomsdayserver.supercycle.bean.gamedb;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.UUID;

import com.alibaba.fastjson.TypeReference;
import com.camelgames.doomsdayserver.service.OperateLogService;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService.SuperCycleType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "super_cycle_war_batch_operation_")
public class SuperCycleBatchOperation extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "super_cycle_war_batch_operation";

    public static TypeReference<Map<Integer, Long>> IntLongType = new TypeReference<Map<Integer, Long>>() {
    };

    private long id;
    private long userId;
    private long warId;
    private long allianceId;
    private int serverId;
    private int cityLvl;
    private long powerScore; // 战力
    private long recruitScore;// 招募
    private long farmScore;// 采集
    private long npcScore;// 打怪
    private long killScore;// 杀敌
    private String userName = "";
    private String alliName = "";
    private long carnival1Score;
    private String uuidStr = "";
    private int uuidTime;
    private long carnivalRobScore;//争夺殿增加积分
	private long carnivalLostScore;//争夺殿损失积分

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        warId = rs.getLong("war_id");
        userId = rs.getLong("user_id");
        allianceId = rs.getLong("alliance_id");
        serverId = rs.getInt("server_id");
        cityLvl = rs.getInt("city_lvl");
        powerScore = rs.getLong("power_score");
        recruitScore = rs.getLong("recruit_score");
        farmScore = rs.getLong("farm_score");
        npcScore = rs.getLong("npc_score");
        killScore = rs.getLong("kill_score");
        userName = rs.getString("user_name");
        alliName = rs.getString("alli_name");
        carnival1Score = rs.getLong("carnival1_score");
        this.uuidStr = rs.getString("uuid_s");
        this.uuidTime = rs.getInt("uuid_t");
        this.carnivalRobScore = rs.getLong("carnival_rob_score");
        this.carnivalLostScore = rs.getLong("carnival_lost_score");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "alliance_id", "server_id", "war_id", "city_lvl", "power_score", "recruit_score", "farm_score", "npc_score", "kill_score", "user_name", "alli_name",
                "carnival1_score", "uuid_s", "uuid_t","carnival_rob_score", "carnival_lost_score"  };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, allianceId, serverId, warId, cityLvl, powerScore, recruitScore, farmScore, npcScore, killScore, userName, alliName,
                carnival1Score, this.uuidStr, this.uuidTime, this.carnivalRobScore, this.carnivalLostScore };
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
    public OwnerType getOwnerType() {
        return OwnerType.User;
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

    public long getUserId() {
        return userId;
    }

    public long getWarId() {
        return warId;
    }

    public int getCityLvl() {
        return cityLvl;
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

    public void setId(long id) {
        this.id = id;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public void setCityLvl(int cityLvl) {
        this.cityLvl = cityLvl;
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

    public long getAllianceId() {
        return allianceId;
    }

    public int getServerId() {
        return serverId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public void addScore(SuperCycleType type, long score, String userName, String alliName) {
        if (type == SuperCycleType.power_score) {
            this.powerScore = score;
        } else if (type == SuperCycleType.recruit_score) {
            this.recruitScore = score;
        } else if (type == SuperCycleType.farm_score) {
            this.farmScore = score;
        } else if (type == SuperCycleType.npc_score) {
            this.npcScore = score;
        } else if (type == SuperCycleType.kill_score) {
            this.killScore = score;
        } else if (type == SuperCycleType.carnival1_score) {
            this.carnival1Score = score;
        }else if(type == SuperCycleType.carnival_rob_score) {
        	this.carnivalRobScore = score;
        }else if(type == SuperCycleType.carnival_lost_score) {
        	this.carnivalLostScore = score;
        }
        this.userName = userName;
        this.alliName = alliName;
        this.uuidStr = UUID.randomUUID().toString();
        this.uuidTime = OperateLogService.instance.getDateId(Time.nowLong());
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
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

    public String getUuidStr() {
        return uuidStr;
    }

    public void setUuidStr(String uuidStr) {
        this.uuidStr = uuidStr;
    }

    public int getUuidTime() {
        return uuidTime;
    }

    public void setUuidTime(int uuidTime) {
        this.uuidTime = uuidTime;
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

}