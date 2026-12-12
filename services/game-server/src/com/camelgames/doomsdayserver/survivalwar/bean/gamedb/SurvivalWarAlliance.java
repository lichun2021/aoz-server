package com.camelgames.doomsdayserver.survivalwar.bean.gamedb;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

public class SurvivalWarAlliance extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "survival_war_alliance";

    private long id;
    private long allianceId;
    private long activityId;
    // 联盟段位分
    private int ladder;
    // 已领取的段位奖励的阶段
    private Set<Integer> ladderStage = new HashSet<>();
    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.allianceId = rs.getLong("alliance_id");
        this.activityId = rs.getLong("activity_id");
        this.ladder = rs.getInt("score");
        this.ladderStage = GameUtility.convertStringToSet(rs.getString("ladder_stage"), Integer.class);
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] {
                "id", "alliance_id", "activity_id", "score", "ladder_stage"
        };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {
                id, allianceId, activityId, ladder, GameUtility.convertListToString(ladderStage)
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
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] {this.allianceId};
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

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getLadder() {
        return ladder;
    }

    public void setLadder(int ladder) {
        this.ladder = ladder;
    }

    public Set<Integer> getLadderStage() {
        return ladderStage;
    }

    public void addLadderStage(int stage) {
        this.ladderStage.add(stage);
    }
}
