package com.camelgames.doomsdayserver.royalwar.bean;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.RoyalWarStagePassOut;
import com.camelgames.doomsdayserver.GameEnums.RoyalWarStatus;
import com.camelgames.storage.CacheAnnotation;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "royal_war_flag_user")
public class RoyalWarFlagUser extends RoyalWarScoreFlag {
    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "royal_war_flag_user";

    protected long userId;
    protected int battleField;
    protected long coupons1; // 第一场点券
    protected long coupons2; // 第二场点券
    protected long coupons3; // 第三场点券

    protected RoyalWarStagePassOut fight1Pass = RoyalWarStagePassOut.NotJoin; // 第一场
    // 详见枚举类
    protected RoyalWarStagePassOut fight2Pass = RoyalWarStagePassOut.NotJoin; // 第二场
    protected RoyalWarStagePassOut fight3Pass = RoyalWarStagePassOut.NotJoin; // 第三场

    protected long occupyScore;
    protected long occupyScore2;
    protected long occupyScore3;
    protected int joinReward;


    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.userId = rs.getLong("user_id");
        this.battleField = rs.getInt("battle_field");
        this.coupons1 = rs.getLong("coupons1");
        this.coupons2 = rs.getLong("coupons2");
        this.coupons3 = rs.getLong("coupons3");
        this.fight1Pass = IdEnum.get(RoyalWarStagePassOut.class, rs.getInt("fight1_pass"));
        this.fight2Pass = IdEnum.get(RoyalWarStagePassOut.class, rs.getInt("fight2_pass"));
        this.fight3Pass = IdEnum.get(RoyalWarStagePassOut.class, rs.getInt("fight3_pass"));
        this.occupyScore = rs.getLong("occupy_score");
        this.occupyScore2 = rs.getLong("occupy_score2");
        this.occupyScore3 = rs.getLong("occupy_score3");
        this.joinReward = rs.getInt("join_reward");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "war_id", "server_id", "fight1_score1", "fight1_score2", "fight1_score3", "fight2_score1", "fight2_score2", "fight2_score3", "fight3_score1", "fight3_score2",
                "fight3_score3", "user_id", "battle_field", "coupons1", "coupons2", "coupons3", "fight1_pass", "fight2_pass", "fight3_pass", "occupy_score", "occupy_score2", "occupy_score3",
                "join_reward" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.warId, this.serverId, this.fight1Score1, this.fight1Score2, this.fight1Score3, this.fight2Score1, this.fight2Score2, this.fight2Score3, this.fight3Score1,
                this.fight3Score2, this.fight3Score3, this.userId, this.battleField, this.coupons1, this.coupons2, this.coupons3, this.fight1Pass.id(), this.fight2Pass.id(), this.fight3Pass.id(), this.occupyScore,
                this.occupyScore2, this.occupyScore3, this.joinReward };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] { "fight1_score1", "fight1_score2", "fight1_score3", "fight2_score1", "fight2_score2", "fight2_score3", "fight3_score1", "fight3_score2", "fight3_score3", "occupy_score",
                "occupy_score2", "occupy_score3", "battle_field" };
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "user_id" };
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.userId };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void addOccupyScore(int score, RoyalWarStatus status) {
        switch (status) {
            case Fight1S3:
                this.occupyScore += score;
                break;
            case Fight2S3:
                this.occupyScore2 += score;
                break;
            case Fight3S3:
                this.occupyScore3 += score;
                break;
            default:
                break;
        }

    }

    public long getCoupons(RoyalWarStatus status) {
        long coupons = 0;
        switch (status) {
            case Fight1S1:
            case Fight1S2:
            case Fight1S3:
                coupons = coupons1;
                break;
            case Fight2S1:
            case Fight2S2:
            case Fight2S3:
                coupons = coupons2;
                break;
            case Fight3S1:
            case Fight3S2:
            case Fight3S3:
                coupons = coupons3;
                break;
            default:
                break;
        }

        return coupons;
    }

    public void addCoupons(RoyalWarStatus status, long coupons) {
        switch (status) {
            case Fight1S1:
            case Fight1S2:
            case Fight1S3:
                coupons1 += coupons;
                break;
            case Fight2S1:
            case Fight2S2:
            case Fight2S3:
                coupons2 += coupons;
                break;
            case Fight3S1:
            case Fight3S2:
            case Fight3S3:
                coupons3 += coupons;
                break;
            default:
                break;
        }
    }

    public RoyalWarStagePassOut getPassOutStatus(RoyalWarStatus status) {
        RoyalWarStagePassOut passOut = RoyalWarStagePassOut.NotJoin;
        switch (status) {
            case Fight1S1:
            case Fight1S2:
            case Fight1S3:
                passOut = fight1Pass;
                break;
            case Fight2S1:
            case Fight2S2:
            case Fight2S3:
                passOut = fight2Pass;
                break;
            case Fight3S1:
            case Fight3S2:
            case Fight3S3:
                passOut = fight3Pass;
                break;
            default:
                break;
        }
        return passOut;
    }

    /**
     * 设置当前阶段的晋级情况 只在变化时修改
     *
     * @param status
     */
    public void setPassOutStatus(RoyalWarStatus status) {

        switch (status) {
            case Fight1S1:
                fight1Pass = RoyalWarStagePassOut.Join1;
                break;
            case Fight1S2:
                fight1Pass = RoyalWarStagePassOut.Join2;
                break;
            case Fight1S3:
                fight1Pass = RoyalWarStagePassOut.Join3;
                break;
            case Fight2S1:
                fight2Pass = RoyalWarStagePassOut.Join1;
                break;
            case Fight2S2:
                fight2Pass = RoyalWarStagePassOut.Join2;
                break;
            case Fight2S3:
                fight2Pass = RoyalWarStagePassOut.Join3;
                break;
            case Fight3S1:
                fight3Pass = RoyalWarStagePassOut.Join1;
                break;
            case Fight3S2:
                fight3Pass = RoyalWarStagePassOut.Join2;
                break;
            case Fight3S3:
                fight3Pass = RoyalWarStagePassOut.Join3;
                break;
            default:
                break;
        }
    }

    /**
     *
     * @param status
     *            只用来判断当前阶段是否晋级
     * @return -1:未参加 0:淘汰 1:晋级
     */
    public int getUpState(RoyalWarStatus status) {
        int isPassOut = -1;
        switch (status) {
            case Fight1S1:
                isPassOut = fight1Pass == RoyalWarStagePassOut.NotJoin ? -1 : (fight1Pass.id() == RoyalWarStagePassOut.Join1.id() ? 1 : 0);
                break;
            case Fight1S2:
                isPassOut = fight1Pass == RoyalWarStagePassOut.NotJoin ? -1 : (fight1Pass.id() == RoyalWarStagePassOut.Join2.id() ? 1 : 0);
                break;
            case Fight1S3:
            case Wait2:
                isPassOut = fight1Pass == RoyalWarStagePassOut.NotJoin ? -1 : (fight1Pass.id() == RoyalWarStagePassOut.Join3.id() ? 1 : 0);
                break;
            case Fight2S1:
                isPassOut = fight2Pass == RoyalWarStagePassOut.NotJoin ? -1 : (fight2Pass.id() == RoyalWarStagePassOut.Join1.id() ? 1 : 0);
                break;
            case Fight2S2:
                isPassOut = fight2Pass == RoyalWarStagePassOut.NotJoin ? -1 : (fight2Pass.id() == RoyalWarStagePassOut.Join2.id() ? 1 : 0);
                break;
            case Fight2S3:
            case Wait3:
                isPassOut = fight2Pass == RoyalWarStagePassOut.NotJoin ? -1 : (fight2Pass.id() == RoyalWarStagePassOut.Join3.id() ? 1 : 0);
                break;
            case Fight3S1:
                isPassOut = fight3Pass == RoyalWarStagePassOut.NotJoin ? -1 : (fight3Pass.id() == RoyalWarStagePassOut.Join1.id() ? 1 : 0);
                break;
            case Fight3S2:
                isPassOut = fight3Pass == RoyalWarStagePassOut.NotJoin ? -1 : (fight3Pass.id() == RoyalWarStagePassOut.Join2.id() ? 1 : 0);
                break;
            case Fight3S3:
            case Finish:
                isPassOut = fight3Pass == RoyalWarStagePassOut.NotJoin ? -1 : (fight3Pass.id() == RoyalWarStagePassOut.Join3.id() ? 1 : 0);
                break;
            default:
                break;
        }

        return isPassOut;

    }

    public long getStatusScore(RoyalWarStatus status) {
        switch (status) {
            case Fight1S1:
                return fight1Score1;
            case Fight1S2:
                return fight1Score1 + fight1Score2;
            case Fight1S3:
                return fight1Score1 + fight1Score2 + fight1Score3 + occupyScore;
            case Fight2S1:
                return fight2Score1;
            case Fight2S2:
                return fight2Score1 + fight2Score2;
            case Fight2S3:
                return fight2Score1 + fight2Score2 + fight2Score3 + occupyScore2;
            case Fight3S1:
                return fight3Score1;
            case Fight3S2:
                return fight3Score1 + fight3Score2;
            case Fight3S3:
                return fight3Score1 + fight3Score2 + fight3Score3 + occupyScore3;
            default:
                return 0;
        }
    }

    public long getCurStatusRankScore(RoyalWarStatus status) {
        if (RoyalWarStatus.inFight1Status(status)) {
            return (fight1Pass == RoyalWarStagePassOut.NotJoin ? 0L : (fight1Pass == RoyalWarStagePassOut.Join1 ? fight1Score1 : fight1Pass == RoyalWarStagePassOut.Join2 ? fight1Score2 : fight1Score3 + occupyScore));
        } else if (RoyalWarStatus.inFight2Status(status)) {
            return (fight2Pass == RoyalWarStagePassOut.NotJoin ? 0L : (fight2Pass == RoyalWarStagePassOut.Join1 ? fight2Score1 : fight2Pass == RoyalWarStagePassOut.Join2 ? fight2Score2 : fight2Score3 + occupyScore2));
        } else if (RoyalWarStatus.inFight3Status(status)) {
            return (fight3Pass == RoyalWarStagePassOut.NotJoin ? 0L : (fight3Pass == RoyalWarStagePassOut.Join1 ? fight3Score1 : fight3Pass == RoyalWarStagePassOut.Join2 ? fight3Score2 : fight3Score3 + occupyScore3));
        }

        return 0;
    }

    public RoyalWarStagePassOut getFight1StagePassOut() {
        return fight1Pass;
    }

    public RoyalWarStagePassOut getFight2StagePassOut() {
        return fight2Pass;
    }

    public RoyalWarStagePassOut getFight3StagePassOut() {
        return fight3Pass;
    }

    @Override
    public long getFight1Score3() {
        return fight1Score3 + occupyScore;
    }

    @Override
    public long getFight2Score3() {
        return fight2Score3 + occupyScore2;
    }

    @Override
    public long getFight3Score3() {
        return fight3Score3 + occupyScore3;
    }

    public int getBattleField() {
        return battleField;
    }

    public void setBattleField(int battleField) {
        this.battleField = battleField;
    }

    public boolean isJoinReward(int fight) {
        return joinReward >= fight;
    }

    public void setJoinReward(int joinReward) {
        this.joinReward = joinReward;
    }
}
