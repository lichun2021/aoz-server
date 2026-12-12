package com.camelgames.doomsdayserver.supercycle.bean.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

import com.alibaba.fastjson.TypeReference;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService.SuperCycleType;
import com.camelgames.doomsdayserver.supercycle.bean.gamedb.SuperCycleBatchOperation;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "super_cycle_war_user_")
public class SuperCycleWarUser extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "super_cycle_war_user";

    public static TypeReference<Map<Integer, Long>> IntLongType = new TypeReference<Map<Integer, Long>>() {
    };

    private long id;
    private long warId;
    private long userId;
    private int serverId; // 冗余字段,近用来标识,不做业务处理

    // 战力
    private long powerScore;
    private boolean powerBox1 = false;
    private boolean powerBox2 = false;
    private boolean powerBox3 = false;
    private boolean powerBox4 = false;
    private boolean powerBox5 = false;
    // 招募
    private long recruitScore;
    private boolean recruitBox1 = false;
    private boolean recruitBox2 = false;
    private boolean recruitBox3 = false;
    private boolean recruitBox4 = false;
    private boolean recruitBox5 = false;
    // 采集
    private long farmScore;
    private boolean farmBox1 = false;
    private boolean farmBox2 = false;
    private boolean farmBox3 = false;
    private boolean farmBox4 = false;
    private boolean farmBox5 = false;
    // 打怪
    private long npcScore;
    private boolean npcBox1 = false;
    private boolean npcBox2 = false;
    private boolean npcBox3 = false;
    private boolean npcBox4 = false;
    private boolean npcBox5 = false;
    // 杀敌
    private long killScore;// 杀敌活动总积分
    private boolean killBox1 = false;
    private boolean killBox2 = false;
    private boolean killBox3 = false;
    private boolean killBox4 = false;
    private boolean killBox5 = false;
    // 最强
    private long totalScore;
    private String userName = "";

    private long carnival1Score;
    private boolean carnival1Box1 = false;
    private boolean carnival1Box2 = false;
    private boolean carnival1Box3 = false;
    private boolean carnival1Box4 = false;
    private boolean carnival1Box5 = false;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        warId = rs.getLong("war_id");
        userId = rs.getLong("user_id");
        serverId = rs.getInt("server_id");
        powerScore = rs.getLong("power_score");
        powerBox1 = rs.getBoolean("power_box1");
        powerBox2 = rs.getBoolean("power_box2");
        powerBox3 = rs.getBoolean("power_box3");
        powerBox4 = rs.getBoolean("power_box4");
        powerBox5 = rs.getBoolean("power_box5");
        recruitScore = rs.getLong("recruit_score");
        recruitBox1 = rs.getBoolean("recruit_box1");
        recruitBox2 = rs.getBoolean("recruit_box2");
        recruitBox3 = rs.getBoolean("recruit_box3");
        recruitBox4 = rs.getBoolean("recruit_box4");
        recruitBox5 = rs.getBoolean("recruit_box5");
        farmScore = rs.getLong("farm_score");
        farmBox1 = rs.getBoolean("farm_box1");
        farmBox2 = rs.getBoolean("farm_box2");
        farmBox3 = rs.getBoolean("farm_box3");
        farmBox4 = rs.getBoolean("farm_box4");
        farmBox5 = rs.getBoolean("farm_box5");
        npcScore = rs.getLong("npc_score");
        npcBox1 = rs.getBoolean("npc_box1");
        npcBox2 = rs.getBoolean("npc_box2");
        npcBox3 = rs.getBoolean("npc_box3");
        npcBox4 = rs.getBoolean("npc_box4");
        npcBox5 = rs.getBoolean("npc_box5");
        killScore = rs.getLong("kill_score");
        killBox1 = rs.getBoolean("kill_box1");
        killBox2 = rs.getBoolean("kill_box2");
        killBox3 = rs.getBoolean("kill_box3");
        killBox4 = rs.getBoolean("kill_box4");
        killBox5 = rs.getBoolean("kill_box5");
        totalScore = rs.getLong("total_score");
        userName = rs.getString("user_name");
        carnival1Score = rs.getLong("carnival1_score");
        carnival1Box1 = rs.getBoolean("carnival1_box1");
        carnival1Box2 = rs.getBoolean("carnival1_box2");
        carnival1Box3 = rs.getBoolean("carnival1_box3");
        carnival1Box4 = rs.getBoolean("carnival1_box4");
        carnival1Box5 = rs.getBoolean("carnival1_box5");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "war_id", "user_id", "server_id", "power_score", "power_box1", "power_box2", "power_box3", "power_box4", "power_box5", "recruit_score", "recruit_box1",
                "recruit_box2", "recruit_box3", "recruit_box4", "recruit_box5", "farm_score", "farm_box1", "farm_box2", "farm_box3", "farm_box4", "farm_box5", "npc_score", "npc_box1", "npc_box2",
                "npc_box3", "npc_box4", "npc_box5", "kill_score", "kill_box1", "kill_box2", "kill_box3", "kill_box4", "kill_box5", "total_score", "user_name", "carnival1_score", "carnival1_box1",
                "carnival1_box2", "carnival1_box3", "carnival1_box4", "carnival1_box5", };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, warId, userId, serverId, powerScore, powerBox1, powerBox2, powerBox3, powerBox4, powerBox5, recruitScore, recruitBox1, recruitBox2, recruitBox3, recruitBox4,
                recruitBox5, farmScore, farmBox1, farmBox2, farmBox3, farmBox4, farmBox5, npcScore, npcBox1, npcBox2, npcBox3, npcBox4, npcBox5, killScore, killBox1, killBox2, killBox3, killBox4,
                killBox5, totalScore, userName, carnival1Score, carnival1Box1, carnival1Box2, carnival1Box3, carnival1Box4, carnival1Box5 };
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
        return new String[] { "power_score", "recruit_score", "farm_score", "npc_score", "kill_score", "total_score", "carnival1_score" };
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

    public long getUserId() {
        return userId;
    }

    public int getServerId() {
        return serverId;
    }

    public long getPowerScore() {
        return powerScore;
    }

    public boolean isPowerBox1() {
        return powerBox1;
    }

    public boolean isPowerBox2() {
        return powerBox2;
    }

    public boolean isPowerBox3() {
        return powerBox3;
    }

    public long getRecruitScore() {
        return recruitScore;
    }

    public boolean isRecruitBox1() {
        return recruitBox1;
    }

    public boolean isRecruitBox2() {
        return recruitBox2;
    }

    public boolean isRecruitBox3() {
        return recruitBox3;
    }

    public long getFarmScore() {
        return farmScore;
    }

    public boolean isFarmBox1() {
        return farmBox1;
    }

    public boolean isFarmBox2() {
        return farmBox2;
    }

    public boolean isFarmBox3() {
        return farmBox3;
    }

    public long getNpcScore() {
        return npcScore;
    }

    public boolean isNpcBox1() {
        return npcBox1;
    }

    public boolean isNpcBox2() {
        return npcBox2;
    }

    public boolean isNpcBox3() {
        return npcBox3;
    }

    public long getKillScore() {
        return killScore;
    }

    public boolean isKillBox1() {
        return killBox1;
    }

    public boolean isKillBox2() {
        return killBox2;
    }

    public boolean isKillBox3() {
        return killBox3;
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

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public void setPowerScore(long powerScore) {
        this.powerScore = powerScore;
    }

    public void setPowerBox1(boolean powerBox1) {
        this.powerBox1 = powerBox1;
    }

    public void setPowerBox2(boolean powerBox2) {
        this.powerBox2 = powerBox2;
    }

    public void setPowerBox3(boolean powerBox3) {
        this.powerBox3 = powerBox3;
    }

    public void setRecruitScore(long recruitScore) {
        this.recruitScore = recruitScore;
    }

    public void setRecruitBox1(boolean recruitBox1) {
        this.recruitBox1 = recruitBox1;
    }

    public void setRecruitBox2(boolean recruitBox2) {
        this.recruitBox2 = recruitBox2;
    }

    public void setRecruitBox3(boolean recruitBox3) {
        this.recruitBox3 = recruitBox3;
    }

    public void setFarmScore(long farmScore) {
        this.farmScore = farmScore;
    }

    public void setFarmBox1(boolean farmBox1) {
        this.farmBox1 = farmBox1;
    }

    public void setFarmBox2(boolean farmBox2) {
        this.farmBox2 = farmBox2;
    }

    public void setFarmBox3(boolean farmBox3) {
        this.farmBox3 = farmBox3;
    }

    public void setNpcScore(long npcScore) {
        this.npcScore = npcScore;
    }

    public void setNpcBox1(boolean npcBox1) {
        this.npcBox1 = npcBox1;
    }

    public void setNpcBox2(boolean npcBox2) {
        this.npcBox2 = npcBox2;
    }

    public void setNpcBox3(boolean npcBox3) {
        this.npcBox3 = npcBox3;
    }

    public void setKillScore(long killScore) {
        this.killScore = killScore;
    }

    public void setKillBox1(boolean killBox1) {
        this.killBox1 = killBox1;
    }

    public void setKillBox2(boolean killBox2) {
        this.killBox2 = killBox2;
    }

    public void setKillBox3(boolean killBox3) {
        this.killBox3 = killBox3;
    }

    public void setTotalScore(long totalScore) {
        this.totalScore = totalScore;
    }

    public long getCarnival1Score() {
        return carnival1Score;
    }

    public boolean isCarnival1Box1() {
        return carnival1Box1;
    }

    public boolean isCarnival1Box2() {
        return carnival1Box2;
    }

    public boolean isCarnival1Box3() {
        return carnival1Box3;
    }

    public boolean isCarnival1Box4() {
        return carnival1Box4;
    }

    public boolean isCarnival1Box5() {
        return carnival1Box5;
    }

    public void setCarnival1Score(long carnival1Score) {
        this.carnival1Score = carnival1Score;
    }

    public void setCarnival1Box1(boolean carnival1Box1) {
        this.carnival1Box1 = carnival1Box1;
    }

    public void setCarnival1Box2(boolean carnival1Box2) {
        this.carnival1Box2 = carnival1Box2;
    }

    public void setCarnival1Box3(boolean carnival1Box3) {
        this.carnival1Box3 = carnival1Box3;
    }

    public void setCarnival1Box4(boolean carnival1Box4) {
        this.carnival1Box4 = carnival1Box4;
    }

    public void setCarnival1Box5(boolean carnival1Box5) {
        this.carnival1Box5 = carnival1Box5;
    }

    public boolean isPowerBox4() {
        return powerBox4;
    }

    public boolean isPowerBox5() {
        return powerBox5;
    }

    public boolean isRecruitBox4() {
        return recruitBox4;
    }

    public boolean isRecruitBox5() {
        return recruitBox5;
    }

    public boolean isFarmBox4() {
        return farmBox4;
    }

    public boolean isFarmBox5() {
        return farmBox5;
    }

    public boolean isNpcBox4() {
        return npcBox4;
    }

    public boolean isNpcBox5() {
        return npcBox5;
    }

    public boolean isKillBox4() {
        return killBox4;
    }

    public boolean isKillBox5() {
        return killBox5;
    }

    public void setPowerBox4(boolean powerBox4) {
        this.powerBox4 = powerBox4;
    }

    public void setPowerBox5(boolean powerBox5) {
        this.powerBox5 = powerBox5;
    }

    public void setRecruitBox4(boolean recruitBox4) {
        this.recruitBox4 = recruitBox4;
    }

    public void setRecruitBox5(boolean recruitBox5) {
        this.recruitBox5 = recruitBox5;
    }

    public void setFarmBox4(boolean farmBox4) {
        this.farmBox4 = farmBox4;
    }

    public void setFarmBox5(boolean farmBox5) {
        this.farmBox5 = farmBox5;
    }

    public void setNpcBox4(boolean npcBox4) {
        this.npcBox4 = npcBox4;
    }

    public void setNpcBox5(boolean npcBox5) {
        this.npcBox5 = npcBox5;
    }

    public void setKillBox4(boolean killBox4) {
        this.killBox4 = killBox4;
    }

    public void setKillBox5(boolean killBox5) {
        this.killBox5 = killBox5;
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
			LoggerService.error("addBatchOperation killScore error user:{},score:{}",o.getUserId(),o.getKillScore());
			opKillScore = 0;
		}
        if(opCarnival1Score >= 0) {
        	this.carnival1Score = Math.max(0, this.carnival1Score + o.getCarnival1Score());
        }else {
        	LoggerService.error("addBatchOperation carnival1Score error user:{},score:{}",o.getUserId(),o.getCarnival1Score());
        	opCarnival1Score = 0; 
		}
        
        this.totalScore = Math.max(0,
                this.totalScore + o.getPowerScore() + o.getRecruitScore() + o.getFarmScore() + o.getNpcScore() + opKillScore + opCarnival1Score);
        this.userName = o.getUserName();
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

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

}
