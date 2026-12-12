package com.camelgames.doomsdayserver.survivalwar.bean.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "survival_war_user_ladder_")
public class SurvivalWarUserLadder extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "survival_war_user_ladder";

    private long id;
    private long activityId;
	private long allianceId;
	private long userId;
	private int serverId;
	private int beforeLadderXp;//段位分增加之前积分
    private int ladderXp; // 赛季积分
    private int seasonIdx;//赛季
	private long rewardTime; // 赛季奖励发送时间
	private int goal;//杀敌积分
	private int inspireScore;//鼓舞积分
	private int itemScore;//道具积分
	private int airdropScore;//空投积分

	private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.activityId = rs.getLong("activity_id");
        this.allianceId = rs.getLong("alliance_id");
        this.userId = rs.getLong("user_id");
        this.serverId = rs.getInt("server_id");
        this.beforeLadderXp = rs.getInt("before_ladder_xp");
        this.ladderXp = rs.getInt("ladder_xp");
        this.seasonIdx = rs.getInt("season_idx");
        this.rewardTime = rs.getLong("reward_time");
        this.goal = rs.getInt("goal");
        this.inspireScore = rs.getInt("inspire_score");
        this.itemScore = rs.getInt("item_score");
        this.airdropScore = rs.getInt("airdrop_score");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "alliance_id", "user_id","activity_id", "server_id","before_ladder_xp", "ladder_xp", "season_idx","reward_time","goal","inspire_score","item_score","airdrop_score"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.allianceId, this.userId, this.activityId, this.serverId, this.beforeLadderXp,this.ladderXp, this.seasonIdx, this.rewardTime,this.goal,this.inspireScore,this.itemScore,this.airdropScore };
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
        return new long[] { userId };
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

    public long getActivityId() {
		return activityId;
	}

	public void setActivityId(long activityId) {
		this.activityId = activityId;
	}

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public long getUserId() {
		return userId;
	}

	public void setUserId(long userId) {
		this.userId = userId;
	}

    public long getRewardTime() {
        return rewardTime;
    }

    public void setRewardTime(long rewardTime) {
        this.rewardTime = rewardTime;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public int getLadderXp() {
        return ladderXp;
    }
    
    public int getBeforeLadderXp() {
		return beforeLadderXp;
	}

	public void setBeforeLadderXp(int beforeLadderXp) {
		this.beforeLadderXp = beforeLadderXp;
	}

    public void setLadderXp(int ladderXp) {
        this.ladderXp = ladderXp;
    }
    
    public void addLadderXp(int addXP) {
		this.ladderXp += addXP;
	}

    public int getSeasonIdx() {
		return seasonIdx;
	}

	public void setSeasonIdx(int seasonIdx) {
		this.seasonIdx = seasonIdx;
	}
	
	public int getGoal() {
		return goal;
	}

	public void setGoal(int goal) {
		this.goal = goal;
	}

	public int getInspireScore() {
		return inspireScore;
	}

	public void setInspireScore(int inspireScore) {
		this.inspireScore = inspireScore;
	}

	public int getItemScore() {
		return itemScore;
	}

	public void setItemScore(int itemScore) {
		this.itemScore = itemScore;
	}
	
	public int getAirdropScore() {
		return airdropScore;
	}

	public void setAirdropScore(int airdropScore) {
		this.airdropScore = airdropScore;
	}
	
	public int getTotalScore() {
    	return goal + inspireScore + itemScore + airdropScore;
	}
	
}
