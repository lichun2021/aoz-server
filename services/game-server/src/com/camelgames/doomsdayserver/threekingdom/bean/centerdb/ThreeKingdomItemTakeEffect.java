package com.camelgames.doomsdayserver.threekingdom.bean.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "three_kingdom_item_take_effect")
public class ThreeKingdomItemTakeEffect extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -1914645456762962888L;

    public static final String EntryTableName = "three_kingdom_item_take_effect";

    private long id;
    private long userId;
    private long actId;
    private long effectTime;//生效时间
    private int serverId;
    private int status;//当前阶段
	private int gid;
    private int score;
    private int complete;//是否执行完成 1是完成
    private long warId;
    private int attkServerId;
	private String attkAllianceName;
    private String attkAllianceShortName;

	private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.actId = rs.getLong("act_id");
        this.effectTime = rs.getLong("effect_time");
        this.serverId = rs.getInt("server_id");
        this.status = rs.getInt("status");
        this.gid = rs.getInt("gid");
        this.score = rs.getInt("score");
        this.complete = rs.getInt("complete");
        this.warId = rs.getLong("warid");
        this.attkServerId = rs.getInt("attk_server_id");
        this.attkAllianceName = rs.getString("attk_alli_name");
        this.attkAllianceShortName = rs.getString("attk_alli_short_name");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "act_id", "effect_time", "server_id", "status", "gid", "score","complete","warid","attk_server_id","attk_alli_name","attk_alli_short_name"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.actId, this.effectTime, this.serverId, this.status, this.gid, this.score,this.complete , this.warId,this.attkServerId,this.attkAllianceName,this.attkAllianceShortName};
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
    
    public long getActId() {
		return actId;
	}

	public void setActId(long actId) {
		this.actId = actId;
	}

	public long getEffectTime() {
		return effectTime;
	}

	public void setEffectTime(long effectTime) {
		this.effectTime = effectTime;
	}

	public int getServerId() {
		return serverId;
	}

	public void setServerId(int serverId) {
		this.serverId = serverId;
	}


	public int getGid() {
		return gid;
	}

	public void setGid(int gid) {
		this.gid = gid;
	}

	public int getScore() {
		return score;
	}

	public void setScore(int score) {
		this.score = score;
	}

	public int getComplete() {
		return complete;
	}

	public void setComplete(int complete) {
		this.complete = complete;
	}

	public void setId(long id) {
		this.id = id;
	}

	public void setUserId(long userId) {
		this.userId = userId;
	}
	
	public int getStatus() {
		return status;
	}

	public void setStatus(int status) {
		this.status = status;
	}
	
	public long getWarId() {
		return warId;
	}

	public void setWarId(long warId) {
		this.warId = warId;
	}
	
	public int getAttkServerId() {
		return attkServerId;
	}

	public void setAttkServerId(int attkServerId) {
		this.attkServerId = attkServerId;
	}

	public String getAttkAllianceName() {
		return attkAllianceName;
	}

	public void setAttkAllianceName(String attkAllianceName) {
		this.attkAllianceName = attkAllianceName;
	}

	public String getAttkAllianceShortName() {
		return attkAllianceShortName;
	}

	public void setAttkAllianceShortName(String attkAllianceShortName) {
		this.attkAllianceShortName = attkAllianceShortName;
	}

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public ThreeKingdomItemTakeEffect(long actId, long userId, long effectTime, int serverId,int status,int gid,int score,long warid) {
        this.userId = userId;
        this.actId = actId;
        this.effectTime = effectTime;
        this.serverId = serverId;
        this.status = status;
        this.gid = gid;
        this.score = score;
        this.warId = warid;
    }

    public ThreeKingdomItemTakeEffect() {

    }
}