package com.camelgames.doomsdayserver.threekingdom.bean.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "three_kingdom_base_destroy_log")
public class ThreeKingdomBaseDestroyLog extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -1;

    public static final String EntryTableName = "three_kingdom_base_destroy_log";

    private long id;
	private long warId;
    private int type;
    private String attAlliName;
    private int attServerId;
    private String defAlliName;
    private int defServserId;
    private long battleTime;
	private int score;
    private long score2;
    private long score3;
    private String MVPUserName;

	private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.warId = rs.getLong("war_id");
        this.type = rs.getInt("type");
        this.attAlliName = rs.getString("att_alli_name");
        this.attServerId = rs.getInt("att_server_id");
        this.defAlliName = rs.getString("def_alli_name");
        this.defServserId = rs.getInt("def_server_id");
        this.battleTime = rs.getInt("battle_time");
        this.score = rs.getInt("score");
        this.score2 = rs.getLong("score2");
        this.score3 = rs.getLong("score3");
        this.MVPUserName = rs.getString("mvp_user_name");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "war_id", "type", "att_alli_name", "att_server_id", "def_alli_name", "def_server_id", "battle_time", "score", "score2", "score3", "mvp_user_name"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.warId, this.type, this.attAlliName, this.attServerId, this.defAlliName, this.defServserId, this.battleTime, this.score, this.score2, this.score3, this.MVPUserName};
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
        return new String[] { "id" };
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
        return new long[] { this.id };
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

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getAttAlliName() {
		return attAlliName;
	}

	public void setAttAlliName(String attAlliName) {
		this.attAlliName = attAlliName;
	}

	public int getAttServerId() {
		return attServerId;
	}

	public void setAttServerId(int attServerId) {
		this.attServerId = attServerId;
	}

	public String getDefAlliName() {
		return defAlliName;
	}

	public void setDefAlliName(String defAlliName) {
		this.defAlliName = defAlliName;
	}

	public int getDefServserId() {
		return defServserId;
	}

	public void setDefServserId(int defServserId) {
		this.defServserId = defServserId;
	}

	public long getBattleTime() {
		return battleTime;
	}

	public void setBattleTime(long battleTime) {
		this.battleTime = battleTime;
	}

	public int getScore() {
		return score;
	}

	public void setScore(int score) {
		this.score = score;
	}

    public long getScore2() {
        return score2;
    }

    public void setScore2(long score2) {
        this.score2 = score2;
    }

    public long getScore3() {
        return score3;
    }

    public void setScore3(long score3) {
        this.score3 = score3;
    }

    public String getMVPUserName() {
        return MVPUserName;
    }

    public void setMVPUserName(String MVPUserName) {
        this.MVPUserName = MVPUserName;
    }
}
