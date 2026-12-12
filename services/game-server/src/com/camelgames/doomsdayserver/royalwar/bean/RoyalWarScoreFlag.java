package com.camelgames.doomsdayserver.royalwar.bean;

import com.camelgames.doomsdayserver.GameEnums.RoyalWarStatus;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

public abstract class RoyalWarScoreFlag extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 1L;

    protected long id;
    protected long warId;
    protected int serverId;
    protected long fight1Score1; // 第一场阶段1积分
    protected long fight1Score2; // 第一场阶段2积分
    protected long fight1Score3; // 第一场阶段3积分

    protected long fight2Score1; // 第二场阶段1积分
    protected long fight2Score2; // 第二场阶段2积分
    protected long fight2Score3; // 第二场阶段3积分

    protected long fight3Score1; // 第三场阶段1积分
    protected long fight3Score2; // 第三场阶段2积分
    protected long fight3Score3; // 第三场阶段3积分

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.warId = rs.getLong("war_id");
        this.serverId = rs.getInt("server_id");
        this.fight1Score1 = rs.getLong("fight1_score1");
        this.fight1Score2 = rs.getLong("fight1_score2");
        this.fight1Score3 = rs.getLong("fight1_score3");
        this.fight2Score1 = rs.getLong("fight2_score1");
        this.fight2Score2 = rs.getLong("fight2_score2");
        this.fight2Score3 = rs.getLong("fight2_score3");
        this.fight3Score1 = rs.getLong("fight3_score1");
        this.fight3Score2 = rs.getLong("fight3_score2");
        this.fight3Score3 = rs.getLong("fight3_score3");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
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
    public String[] getIncrementColunmNames() {
        return new String[] { "fight1_score1", "fight1_score2", "fight1_score3", "fight2_score1", "fight2_score2", "fight2_score3", "fight3_score1", "fight3_score2", "fight3_score3" };
    }

    @Override
    public boolean isArrayElement() {
        return true;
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

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public long getFight1Score1() {
        return fight1Score1;
    }

    public long getFight1Score2() {
        return fight1Score2;
    }

    public long getFight1Score3() {
        return fight1Score3;
    }

    public void setFight1Score1(long score1) {
        this.fight1Score1 = score1;
    }

    public void setFight1Score2(long score2) {
        this.fight1Score2 = score2;
    }

    public void setFight1Score3(long score3) {
        this.fight1Score3 = score3;
    }

    public long getFight2Score1() {
        return fight2Score1;
    }

    public long getFight2Score2() {
        return fight2Score2;
    }

    public long getFight2Score3() {
        return fight2Score3;
    }

    public void setFight2Score1(long score1) {
        this.fight2Score1 = score1;
    }

    public void setFight2Score2(long score2) {
        this.fight2Score2 = score2;
    }

    public void setFight2Score3(long score3) {
        this.fight2Score3 = score3;
    }

    public long getFight3Score1() {
        return fight3Score1;
    }

    public long getFight3Score2() {
        return fight3Score2;
    }

    public long getFight3Score3() {
        return fight3Score3;
    }

    public void setFight3Score1(long score1) {
        this.fight3Score1 = score1;
    }

    public void setFight3Score2(long score2) {
        this.fight3Score2 = score2;
    }

    public void setFight3Score3(long score3) {
        this.fight3Score3 = score3;
    }

    public void addScore(RoyalWarStatus status, long score) {
        switch (status) {
            case Fight1S1:
                this.fight1Score1 += score;
                break;
            case Fight1S2:
                this.fight1Score2 += score;
                break;
            case Fight1S3:
                this.fight1Score3 += score;
                break;
            case Fight2S1:
                this.fight2Score1 += score;
                break;
            case Fight2S2:
                this.fight2Score2 += score;
                break;
            case Fight2S3:
                this.fight2Score3 += score;
                break;
            case Fight3S1:
                this.fight3Score1 += score;
                break;
            case Fight3S2:
                this.fight3Score2 += score;
                break;
            case Fight3S3:
                this.fight3Score3 += score;
                break;
            default:
                break;
        }
    }

    /**
     *
     * @param status
     * @return 个人按每个阶段重新计算 联盟和王国按照场次计算(阶段总和)
     */
    public long getStatusScore(RoyalWarStatus status) {
        switch (status) {
            case Fight1S1:
                return fight1Score1;
            case Fight1S2:
                return fight1Score2 + fight1Score1;
            case Fight1S3:
                return fight1Score3 + fight1Score2 + fight1Score1;
            case Fight2S1:
                return fight2Score1;
            case Fight2S2:
                return fight2Score2 + fight2Score1;
            case Fight2S3:
                return fight2Score3 + fight2Score2 + fight2Score1;
            case Fight3S1:
                return fight3Score1;
            case Fight3S2:
                return fight3Score2 + fight3Score1;
            case Fight3S3:
                return fight3Score3 + fight3Score2 + fight3Score1;
            default:
                return 0;
        }
    }

    // 获取第一场三个阶段的总分
    public long getFight1Score() {
        return fight1Score1 + fight1Score2 + fight1Score3;
    }

    public long getFight2Score() {
        return fight2Score1 + fight2Score2 + fight2Score3;
    }

    public long getFight3Score() {
        return fight3Score1 + fight3Score2 + fight3Score3;
    }

    public long getRankTotalScore() {
        return getFight1Score() + getFight2Score() + getFight3Score();
    }

    public long getMaxFightScore() {
        return Math.max(Math.max(getFight1Score(), getFight2Score()), getFight3Score());
    }
}
