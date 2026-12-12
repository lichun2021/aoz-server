package com.camelgames.doomsdayserver.supercycle.bean.centerdb;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.LoggerService;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "super_cycle_match_")
public class SuperCycleMatch extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "super_cycle_match";

    private long id;
    private long weekStartTime;
    private int serverId;
    private String groupId = "";
    private double top3AlliPowerAveg; // 前三联盟平均战力排名*0.1
    private double top10UserPowerAveg; // 个人战力前十的平均战力排名*0.1
    private double top1AlliPower;// 第一联盟的战力排名*0.1
    public int lvl26_29;// 7日活跃玩家等级区间26-29的人数排名*0.1
    public int lvl30_33; // 7日活跃玩家等级区间30-33的人数排名*0.1
    public int lvl34_35; // 7日活跃玩家等级区间34-35的人数排名*0.1
    public int lvl36_38; // 7日活跃玩家等级区间36-38的人数排名*0.15
    public int lvl39_41; // 7日活跃玩家等级区间39-41的人数排名*0.25
	private double winnerRate;
    private int winCount;
    private int loseCount;
    private int lastFight1;
    private int lastFight2;
    private int lastFight3;
    private int lastFight4;
    private double matchScore;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.weekStartTime = rs.getLong("week_start_time");
        this.serverId = rs.getInt("server_id");
        this.groupId = rs.getString("group_id");
        this.top3AlliPowerAveg = rs.getDouble("top3_alli_power_aveg");
        this.top10UserPowerAveg = rs.getDouble("top10_user_power_aveg");
        this.top1AlliPower = rs.getDouble("top1_alli_power");
        this.lvl26_29 = rs.getInt("lvl26_29");
        this.lvl30_33 = rs.getInt("lvl30_33");
        this.lvl34_35 = rs.getInt("lvl34_35");
        this.lvl36_38 = rs.getInt("lvl36_38");
        this.lvl39_41 = rs.getInt("lvl39_41");
        this.winnerRate = rs.getDouble("winner_rate");
        this.winCount = rs.getInt("winner_count");
        this.loseCount = rs.getInt("lose_count");
        this.lastFight1 = rs.getInt("last_fight1");
        this.lastFight2 = rs.getInt("last_fight2");
        this.lastFight3 = rs.getInt("last_fight3");
        this.lastFight4 = rs.getInt("last_fight4");
        this.matchScore = rs.getDouble("match_score");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "week_start_time", "server_id", "group_id", "top3_alli_power_aveg", "top10_user_power_aveg", "top1_alli_power", "lvl26_29", "lvl30_33",
                "lvl34_35", "lvl36_38", "lvl39_41", "winner_rate", "winner_count", "lose_count", "last_fight1", "last_fight2", "last_fight3", "last_fight4", "match_score" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.weekStartTime, this.serverId, this.groupId, this.top3AlliPowerAveg, this.top10UserPowerAveg, this.top1AlliPower, this.lvl26_29, this.lvl30_33,
                this.lvl34_35, this.lvl36_38, this.lvl39_41, this.winnerRate, this.winCount, this.loseCount, this.lastFight1, this.lastFight2, this.lastFight3, this.lastFight4,
                this.matchScore };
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
        return new String[] { "week_start_time" };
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
        return new long[] { this.weekStartTime };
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

    public long getWeekStartTime() {
        return weekStartTime;
    }

    public int getServerId() {
        return serverId;
    }

    public String getGroupId() {
        return groupId;
    }

    public double getTop3AlliPowerAveg() {
        return top3AlliPowerAveg;
    }

    public double getTop10UserPowerAveg() {
        return top10UserPowerAveg;
    }

    public double getTop1AlliPower() {
        return top1AlliPower;
    }

    public int getLvl26_29() {
        return lvl26_29;
    }

    public int getLvl30_33() {
        return lvl30_33;
    }

    public int getLvl34_35() {
        return lvl34_35;
    }

    public double getWinnerRate() {
        return winnerRate;
    }

    public int getWinCount() {
        return winCount;
    }

    public int getLoseCount() {
        return loseCount;
    }

    public double getMatchScore() {
        return matchScore;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setWeekStartTime(long weekStartTime) {
        this.weekStartTime = weekStartTime;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public void setTop3AlliPowerAveg(double top3AlliPowerAveg) {
        this.top3AlliPowerAveg = top3AlliPowerAveg;
    }

    public void setTop10UserPowerAveg(double top10UserPowerAveg) {
        this.top10UserPowerAveg = top10UserPowerAveg;
    }

    public void setTop1AlliPower(double top1AlliPower) {
        this.top1AlliPower = top1AlliPower;
    }

    public void setLvl26_29(int lvl26_29) {
        this.lvl26_29 = lvl26_29;
    }

    public void setLvl30_33(int lvl30_33) {
        this.lvl30_33 = lvl30_33;
    }

    public void setLvl34_35(int lvl34_35) {
        this.lvl34_35 = lvl34_35;
    }
    
    public int getLvl36_38() {
		return lvl36_38;
	}

	public void setLvl36_38(int lvl36_38) {
		this.lvl36_38 = lvl36_38;
	}

    public void setWinnerRate(double winnerRate) {
        this.winnerRate = winnerRate;
    }

    public void setWinCount(int winCount) {
        this.winCount = winCount;
    }

    public void setLoseCount(int loseCount) {
        this.loseCount = loseCount;
    }

    public void setMatchScore(double matchScore) {
        this.matchScore = matchScore;
    }

    public int getLastFight1() {
        return lastFight1;
    }

    public int getLastFight2() {
        return lastFight2;
    }

    public void setLastFight1(int lastFight1) {
        this.lastFight1 = lastFight1;
    }

    public void setLastFight2(int lastFight2) {
        this.lastFight2 = lastFight2;
    }

    public int getLastFight3() {
        return lastFight3;
    }

    public void setLastFight3(int lastFight3) {
        this.lastFight3 = lastFight3;
    }

    public int getLastFight4() {
        return lastFight4;
    }

    public void setLastFight4(int lastFight4) {
        this.lastFight4 = lastFight4;
    }

    public int getLvl39_41() {
        return lvl39_41;
    }

    public void setLvl39_41(int lvl39_41) {
        this.lvl39_41 = lvl39_41;
    }

    // 生态总分计算方式修改
    // a) 前三联盟平均战力排名*0.1
    // b) 个人战力前十的平均战力排名*0.1
    // c) 第一联盟的战力排名*0.1
    // d) 7日活跃玩家等级区间26-29的人数排名*0.1
    // e) 7日活跃玩家等级区间30-33的人数排名*0.1
    // f) 7日活跃玩家等级区间34-35的人数排名*0.1
    // g) 7日活跃玩家等级区间36-38的人数排名*0.15
    // h) 7日活跃玩家等级区间39-41的人数排名*0.25
    public double calcScore(int top3AlliPowerAvegRank, int top10UserPowerAvegRank, int top1AlliPowerRank, int lvl26_29Rank, int lvl30_33Rank, int lvl34_35Rank, int lvl36_38Rank,
                            int lvl39_41Rank) {
    	 this.matchScore = top3AlliPowerAvegRank * 0.1f + top10UserPowerAvegRank * 0.1f + top1AlliPowerRank * 0.1f + lvl26_29Rank * 0.1f + lvl30_33Rank * 0.1f
                         + lvl34_35Rank * 0.1f + lvl36_38Rank * 0.15f + lvl39_41Rank * 0.25f;
         LoggerService.debug("cycle calcScore : top3AlliPowerAveg :{},top10UserPowerAveg:{},top1AlliPower:{},lvl26_29:{},lvl30_33:{},lvl34_35:{},lvl36_38:{},lvl39_41:{}",
                 top3AlliPowerAvegRank,
                 top10UserPowerAvegRank, top1AlliPowerRank, lvl26_29Rank, lvl30_33Rank, lvl34_35Rank, lvl36_38Rank, lvl39_41Rank);
         return this.matchScore;
    }

}
