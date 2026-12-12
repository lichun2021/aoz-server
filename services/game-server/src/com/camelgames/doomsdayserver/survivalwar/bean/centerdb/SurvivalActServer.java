package com.camelgames.doomsdayserver.survivalwar.bean.centerdb;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@CacheAnnotation(prefix = "survival_act_server_")
public class SurvivalActServer extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "survival_act_server";

    private long id;
    private long actId;
    private int serverId;
    private long initTime;
    private long updateMatchScoreTime;//更新本服联盟匹配分时间
    private List<Long> topAlliances = new ArrayList<>();

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.actId = rs.getLong("act_id");
        this.serverId = rs.getInt("server_id");
        this.initTime = rs.getLong("init_time");
        this.updateMatchScoreTime = rs.getLong("update_match_score_time");
        this.topAlliances = GameUtility.convertStringToList(rs.getString("top_alliances"), Long.class);
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] {"id", "act_id", "server_id", "init_time", "update_match_score_time","top_alliances"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {id, actId, serverId, initTime, updateMatchScoreTime,GameUtility.convertListToString(topAlliances)};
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
        return new String[] {"act_id"};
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
        return new long[] {this.actId};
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

    public long getActId() {
        return actId;
    }

    public void setActId(long actId) {
        this.actId = actId;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public long getInitTime() {
        return initTime;
    }

    public void setInitTime(long initTime) {
        this.initTime = initTime;
    }
    
    public long getUpdateMatchScoreTime() {
		return updateMatchScoreTime;
	}

	public void setUpdateMatchScoreTime(long updateMatchScoreTime) {
		this.updateMatchScoreTime = updateMatchScoreTime;
	}

    public List<Long> getTopAlliances() {
        return topAlliances;
    }

    // 有参赛资格的联盟
    public boolean isSeedAlliance(long allianceId) {
        return topAlliances.contains(allianceId);
    }
}
