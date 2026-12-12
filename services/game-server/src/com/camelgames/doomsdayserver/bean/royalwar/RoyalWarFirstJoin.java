package com.camelgames.doomsdayserver.bean.royalwar;

import com.camelgames.doomsdayserver.GameEnums.RoyalWarStatus;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "royal_war_first_join_")
public class RoyalWarFirstJoin extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -7120254335691776996L;

    public static final String EntryTableName = "royal_war_first_join";

    private long id;
    private long userId;
    private long warId;
    private boolean joinedF1;

    private boolean joinedF2;

    private boolean joinedF3;

    private boolean stage1Reward;
    private boolean stage2Reward;
    private boolean stage3Reward;
    private boolean stage4Reward;
    private boolean stage5Reward;
    private boolean stage6Reward;
    private boolean stage7Reward;
    private boolean stage8Reward;
    private boolean stage9Reward;
    private int mapSuperUserEndTime;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.warId = rs.getLong("war_id");
        this.joinedF1 = rs.getBoolean("joined_f1");
        this.joinedF2 = rs.getBoolean("joined_f2");
        this.joinedF3 = rs.getBoolean("joined_f3");
        this.stage1Reward = rs.getBoolean("stage_reward1");
        this.stage2Reward = rs.getBoolean("stage_reward2");
        this.stage3Reward = rs.getBoolean("stage_reward3");
        this.stage4Reward = rs.getBoolean("stage_reward4");
        this.stage5Reward = rs.getBoolean("stage_reward5");
        this.stage6Reward = rs.getBoolean("stage_reward6");
        this.stage7Reward = rs.getBoolean("stage_reward7");
        this.stage8Reward = rs.getBoolean("stage_reward8");
        this.stage9Reward = rs.getBoolean("stage_reward9");
        this.mapSuperUserEndTime = rs.getInt("map_super_user_end_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "war_id", "joined_f1", "joined_f2", "joined_f3", "stage_reward1", "stage_reward2", "stage_reward3", "stage_reward4",
                "stage_reward5", "stage_reward6", "stage_reward7", "stage_reward8", "stage_reward9", "map_super_user_end_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.warId, this.joinedF1, this.joinedF2, this.joinedF3, this.stage1Reward, this.stage2Reward, this.stage3Reward,
                this.stage4Reward, this.stage5Reward, this.stage6Reward, this.stage7Reward, this.stage8Reward, this.stage9Reward, mapSuperUserEndTime };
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
    public String getEntryTableName() {
        return EntryTableName;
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
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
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

    public void setId(long id) {
        this.id = id;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public void setFirstJoin(RoyalWarStatus status) {
        switch (status) {
            case Fight1S1:
                joinedF1 = true;
                break;
            case Fight2S1:
                joinedF2 = true;
                break;
            case Fight3S1:
                joinedF3 = true;
                break;
            default:
                break;
        }
    }

    public void setStageReward(RoyalWarStatus status) {
        switch (status) {
            case Fight1S1:
                stage1Reward = true;
                break;
            case Fight2S1:
                stage4Reward = true;
                break;
            case Fight3S1:
                stage7Reward = true;
                break;
            case Fight1S2:
                stage2Reward = true;
                break;
            case Fight2S2:
                stage5Reward = true;
                break;
            case Fight3S2:
                stage8Reward = true;
                break;
            case Fight1S3:
                stage3Reward = true;
                break;
            case Fight2S3:
                stage6Reward = true;
                break;
            case Fight3S3:
                stage9Reward = true;
                break;
            default:
                break;
        }
    }

    public boolean isStageReward(RoyalWarStatus status) {
        switch (status) {
            case Fight1S1:
                return stage1Reward;
            case Fight2S1:
                return stage4Reward;
            case Fight3S1:
                return stage7Reward;
            case Fight1S2:
                return stage2Reward;
            case Fight2S2:
                return stage5Reward;
            case Fight3S2:
                return stage8Reward;
            case Fight1S3:
                return stage3Reward;
            case Fight2S3:
                return stage6Reward;
            case Fight3S3:
                return stage9Reward;
            default:
                return false;
        }
    }

    public boolean isFirstJoin(RoyalWarStatus status) {
        boolean firstJoin = false;
        switch (status) {
            case Fight1S1:
            case Fight1S2:
            case Fight1S3:
                firstJoin = !joinedF1;
                break;
            case Fight2S1:
            case Fight2S2:
            case Fight2S3:
                firstJoin = !joinedF2;
                break;
            case Fight3S1:
            case Fight3S2:
            case Fight3S3:
                firstJoin = !joinedF3;
                break;
            default:
                break;
        }

        return firstJoin;
    }

    /**
     *
     * @return
     */
    public int getJoinFightCount() {
        int joinCount = 0;
        if (joinedF1) {
            joinCount++;
        }
        if (joinedF2) {
            joinCount++;
        }
        if (joinedF3) {
            joinCount++;
        }
        return joinCount;
    }

    /**
     * 本场第一次进入
     * @param status
     * @return
     */
    public boolean isFirstJoinFight(RoyalWarStatus status) {
        if (RoyalWarStatus.inFight1Status(status)) {
            return joinedF1;
        }
        if (RoyalWarStatus.inFight2Status(status)) {
            return joinedF2;
        }
        if (RoyalWarStatus.inFight3Status(status)) {
            return joinedF3;
        }
        return true;
    }

    public int getMapSuperUserEndTime() {
        return mapSuperUserEndTime;
    }

    public void setMapSuperUserEndTime(int mapSuperUserEndTime) {
        this.mapSuperUserEndTime = mapSuperUserEndTime;
    }
}
