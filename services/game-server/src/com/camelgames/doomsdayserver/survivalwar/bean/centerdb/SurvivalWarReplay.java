package com.camelgames.doomsdayserver.survivalwar.bean.centerdb;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.survivalwar.replay.SurvivalReplayEvent;
import com.camelgames.doomsdayserver.survivalwar.replay.SurvivalWarReplayBattleNode;
import com.camelgames.doomsdayserver.survivalwar.replay.SurvivalWarReplayInitAlli;
import com.camelgames.doomsdayserver.survivalwar.replay.SurvivalWarReplayInitNode;
import com.camelgames.doomsdayserver.survivalwar.replay.SurvivalWarReplayInitUser;
import com.camelgames.doomsdayserver.survivalwar.replay.SurvivalWarReplayOccupyNode;
import com.camelgames.doomsdayserver.survivalwar.replay.SurvivalWarReplayScore;
import com.camelgames.doomsdayserver.survivalwar.replay.SurvivalWarReplayTroop;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "survival_war_replay_")
public class SurvivalWarReplay extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "survival_war_replay";

    private static final TypeReference<SurvivalWarReplayInitAlli> INIT_ALLI_TYPE = new TypeReference<SurvivalWarReplayInitAlli>() {
    };
    private static final TypeReference<SurvivalWarReplayInitNode> INIT_NODE_TYPE = new TypeReference<SurvivalWarReplayInitNode>() {
    };
    private static final TypeReference<SurvivalWarReplayOccupyNode> OCCUPY_NODE_TYPE = new TypeReference<SurvivalWarReplayOccupyNode>() {
    };
    private static final TypeReference<SurvivalWarReplayBattleNode> BATTLE_NODE_TYPE = new TypeReference<SurvivalWarReplayBattleNode>() {
    };
    private static final TypeReference<SurvivalWarReplayTroop> TROOP_TYPE = new TypeReference<SurvivalWarReplayTroop>() {
    };
    private static final TypeReference<SurvivalWarReplayInitUser> INIT_USER_TYPE = new TypeReference<SurvivalWarReplayInitUser>() {
    };

    private static final TypeReference<SurvivalWarReplayScore> SCORE_TYPE = new TypeReference<SurvivalWarReplayScore>() {
    };

    private long id;
    private long warId;
    private long eventTime = Time.nowLong();
    private SurvivalReplayEvent eventType;
    private String eventDetail = "";

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.warId = rs.getLong("war_id");
        this.eventTime = rs.getLong("event_time");
        this.eventType = IdEnum.get(SurvivalReplayEvent.class, rs.getInt("event_type"));
        this.eventDetail = rs.getString("event_detail");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "war_id", "event_time", "event_type", "event_detail" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.warId, this.eventTime, this.eventType.id(), this.eventDetail };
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
        return new String[] { "id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { id };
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
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public long getWarId() {
        return warId;
    }

    public long getEventTime() {
        return eventTime;
    }

    public SurvivalReplayEvent getEventType() {
        return eventType;
    }

    public String getEventDetail() {
        return eventDetail;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public void setEventTime(long eventTime) {
        this.eventTime = eventTime;
    }

    public void setEventType(SurvivalReplayEvent eventType) {
        this.eventType = eventType;
    }

    public void setEventDetail(String eventDetail) {
        this.eventDetail = eventDetail;
    }

    public Object getDetailInfo() {
        switch (this.eventType) {
            case InitAlli:
                return JSON.parseObject(this.eventDetail, INIT_ALLI_TYPE);
            case InitNode:
                return JSON.parseObject(this.eventDetail, INIT_NODE_TYPE);
            case OccupyNode:
                return JSON.parseObject(this.eventDetail, OCCUPY_NODE_TYPE);
            case BattleNode:
                return JSON.parseObject(this.eventDetail, BATTLE_NODE_TYPE);
            case InitUser:
                return JSON.parseObject(this.eventDetail, INIT_USER_TYPE);
            case Troop:
                return JSON.parseObject(this.eventDetail, TROOP_TYPE);
            case Score:
                return JSON.parseObject(this.eventDetail, SCORE_TYPE);
        }
        return null;
    }
}
