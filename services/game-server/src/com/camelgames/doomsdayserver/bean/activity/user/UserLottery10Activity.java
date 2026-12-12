package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

@CacheAnnotation(prefix = "user_lottery10_activity_")
public class UserLottery10Activity extends UserActivityBasic {
    private static final long serialVersionUID = -7850917960550868347L;

    public static final String EntryTableName = "user_lottery10_activity";

    private long refreshTime;
    private int refreshNum;
    private int confId;
    private int lotteryNum;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.refreshTime = rs.getLong("refresh_time");
        this.refreshNum = rs.getInt("refresh_num");
        this.confId = rs.getInt("conf_id");
        this.lotteryNum = rs.getInt("lottery_num");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "refresh_time", "refresh_num", "conf_id", "lottery_num" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { this.refreshTime, this.refreshNum, this.confId, this.lotteryNum };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    public long getRefreshTime() {
        return refreshTime;
    }

    public void setRefreshTime(long refreshTime) {
        this.refreshTime = refreshTime;
    }

    public int getRefreshNum() {
        return refreshNum;
    }

    public void setRefreshNum(int refreshNum) {
        this.refreshNum = refreshNum;
    }

    public int getConfId() {
        return confId;
    }

    public void setConfId(int confId) {
        this.confId = confId;
    }

    public int getLotteryNum() {
        return lotteryNum;
    }

    public void setLotteryNum(int lotteryNum) {
        this.lotteryNum = lotteryNum;
    }

}
