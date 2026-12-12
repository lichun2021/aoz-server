package com.camelgames.doomsdayserver.survivalwar.bean.centerdb;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "survival_war_flag_user_")
public class SurvivalWarFlagUser extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "survival_war_flag_user";

    private long id;
    private long warId;
    private long userId;
    private long allianceId;
    private int serverId;
    private int seasonId;
    private int roundId;
    private int goal;//杀敌积分
    private int ladderXP;//段位分
    private int inspireScore;//鼓舞积分
    private int itemScore;//使用道具积分
    private int airdropScore;//购买空投积分
    // private long coupon;
    // private long fightDay;

	private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.warId = rs.getLong("war_id");
        this.userId = rs.getLong("user_id");
        this.allianceId = rs.getLong("alliance_id");
        this.serverId = rs.getInt("server_id");
        this.seasonId = rs.getInt("season_id");
        this.roundId = rs.getInt("round_id");
        this.goal = rs.getInt("goal");
        this.ladderXP = rs.getInt("ladder_xp");
        this.inspireScore = rs.getInt("inspire_score");
        this.itemScore = rs.getInt("item_score");
        this.airdropScore = rs.getInt("airdrop_score");
        // this.coupon = rs.getLong("coupon");
        // this.fightDay = rs.getLong("fight_day");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] {
                "id", "war_id", "user_id", "alliance_id", "server_id", "season_id", "round_id", "goal", "ladder_xp", "inspire_score"
        ,"item_score","airdrop_score"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {
                this.id, this.warId, this.userId, this.allianceId, this.serverId, this.seasonId, this.roundId, this.goal,
                this.ladderXP, this.inspireScore, this.itemScore,this.airdropScore
        };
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
        return new String[] {"user_id"};
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] {"goal"};
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] {userId};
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

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public int getSeasonId() {
        return seasonId;
    }

    public void setSeasonId(int seasonId) {
        this.seasonId = seasonId;
    }

    public int getRoundId() {
        return roundId;
    }

    public void setRoundId(int roundId) {
        this.roundId = roundId;
    }

    public int getGoal() {
        return goal;
    }

    public void setGoal(int score) {
        this.goal = score;
    }

    public void addGoal(long addGoal) {
        this.goal += addGoal;
    }

    public int getLadderXP() {
        return ladderXP;
    }

    public void setLadderXP(int ladderXP) {
        this.ladderXP = ladderXP;
    }
    
    public int getItemScore() {
		return itemScore;
	}

	public void setItemScore(int itemScore) {
		this.itemScore = itemScore;
	}
	
	public void addItemScore(int itemScore) {
		this.itemScore += itemScore;
	}


    public int getInspireScore() {
        return inspireScore;
    }

    public void setInspireScore(int inspireScore) {
        this.inspireScore = inspireScore;
    }

    public void addInspireScore(int addScore) {
        this.inspireScore += addScore;
    }
    
    public int getAirdropScore() {
		return airdropScore;
	}

	public void setAirdropScore(int airdropScore) {
		this.airdropScore = airdropScore;
	}
	
	public void addAirdropScore(int airdropScore) {
		this.airdropScore += airdropScore;
	}
    
    public int getTotalScore() {
    	return goal + inspireScore + itemScore + airdropScore;
    }
}
