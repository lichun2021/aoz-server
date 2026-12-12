package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

@CacheAnnotation(prefix = "u_h_l_act")
public class UserHeroLotteryActivity extends UserActivityBasic {

    private static final long serialVersionUID = 5547533415056167279L;

    public static final String EntryTableName = "user_hero_lottery_activity";

    private int coin;
    private int freeCoin;
    private int coinDay;
    private long dailyResetTime;
    private int count;
    private Set<Integer> stages = new HashSet<>();

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.coin = rs.getInt("coin");
        this.freeCoin = rs.getInt("free_coin");
        this.coinDay = rs.getInt("coin_day");
        this.dailyResetTime = rs.getLong("daily_reset_time");
        this.count = rs.getInt("count");
        this.stages = GameUtility.convertStringToSet(rs.getString("stage"), Integer.TYPE);
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] {
                "coin", "free_coin", "coin_day", "daily_reset_time", "count", "stage"
        };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] {
                this.coin, this.freeCoin, this.coinDay, this.dailyResetTime, this.count, GameUtility.convertListToString(this.stages)
        };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getCoin() {
        return coin;
    }

    public void setCoin(int coin) {
        this.coin = coin;
    }

    public int getFreeCoin() {
        return freeCoin;
    }

    public void setFreeCoin(int freeCoin) {
        this.freeCoin = freeCoin;
    }

    public int getCoinDay() {
        return coinDay;
    }

    public void setCoinDay(int coinDay) {
        this.coinDay = coinDay;
    }

    public long getDailyResetTime() {
        return dailyResetTime;
    }

    public void setDailyResetTime(long dailyResetTime) {
        this.dailyResetTime = dailyResetTime;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public Set<Integer> getStages() {
        return stages;
    }

    public void addStage(int stage) {
        this.stages.add(stage);
    }
}
