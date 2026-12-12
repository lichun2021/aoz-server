package com.camelgames.doomsdayserver.bean;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

@CacheAnnotation(prefix = "sw_u_score_")
public class SurvivalWarUserScore extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "survival_war_user_score";

    private long id;
    private long userId;
    private long activityId;
    private int seasonId;
    private int roundId;
    private long warId;
    // 本轮充值活动币的数量
    private int coin;
    // 充值累计宝箱的领取状态
    private Set<Integer> stage = new HashSet<>();
    // 补发标记
    private int mail;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.activityId = rs.getLong("activity_id");
        this.seasonId = rs.getInt("season_id");
        this.roundId = rs.getInt("round_id");
        this.warId = rs.getLong("war_id");
        this.coin = rs.getInt("coin");
        this.stage = GameUtility.convertStringToSet(rs.getString("stage"), Integer.class);
        this.mail = rs.getInt("mail");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] {
                "id", "user_id", "activity_id", "season_id", "round_id", "war_id", "coin", "stage", "mail"
        };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {
                id, userId, activityId, seasonId, roundId, warId, coin, GameUtility.convertListToString(stage), mail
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
        return new long[] {this.userId};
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

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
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

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public int getCoin() {
        return coin;
    }

    public void setCoin(int coin) {
        this.coin = coin;
    }

    public void addCoin(int coin) {
        this.coin += coin;
    }

    public Set<Integer> getStage() {
        return stage;
    }

    public void addStage(int stage) {
        this.stage.add(stage);
    }

    public int getMail() {
        return mail;
    }

    public boolean isMail() {
        return mail > 0;
    }

    public void setMail(int mail) {
        this.mail = mail;
    }

}
