package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.doomsdayserver.GameUtility;
import com.google.common.collect.Maps;

@CacheAnnotation(prefix = "u_vip")
public class UserVip extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -7120254335691776996L;

    public static final String EntryTableName = "user_vip";

    public static final int NOT_OPEN = -1;

    private long userId;

    private int level;

    private int xp; // 当前经验

    private long lastLoginTime; // 上次登陆时间

    private int loginTimes; // 连续登陆天数

    private int weekCardXp;
    private int weekCardTime;
    private long vipMailTime;
    
    private long weekCardDailyNextRewardTime;
    /* TODO:周卡商店暂不移植，暂无weekcard_shop.xml配置
    private long weekCardShopRefreshTime;
    private Map<Integer, Integer> weekCardShopBuyMap = Maps.newHashMap();
    private boolean weekCardXpRatio = false; // 初次上线时,对积分做乘10操作 
    */
    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.level = rs.getInt("level");
        this.xp = rs.getInt("xp");
        this.lastLoginTime = rs.getLong("last_login_time");
        this.loginTimes = rs.getInt("login_times");
        this.weekCardXp = rs.getInt("weekcard_xp");
        this.weekCardTime = rs.getInt("weekcard_time");
        this.vipMailTime = rs.getLong("vip_mail_time");
        
        this.weekCardDailyNextRewardTime = rs.getLong("weekcard_daily_next_reward_time");
        /*
        this.weekCardShopRefreshTime = rs.getLong("weekcard_shop_refresh_time");
        this.weekCardShopBuyMap = GameUtility.parseTypeCountStringToMap(rs.getString("weekcard_shop_buy_map"));
        this.weekCardXpRatio = rs.getBoolean("weekcard_xp_ratio");
        */
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "level", "xp", "last_login_time", "login_times", "weekcard_xp", "weekcard_time", "vip_mail_time", 
                "weekcard_daily_next_reward_time"
                /* "weekcard_shop_refresh_time", "weekcard_shop_buy_map", , "weekcard_xp_ratio" */
                };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, this.level, this.xp, this.lastLoginTime, this.loginTimes, this.weekCardXp, this.weekCardTime, this.vipMailTime,
                this.weekCardDailyNextRewardTime
                /* this.weekCardShopRefreshTime, GameUtility.parseTypeCountMapToString(weekCardShopBuyMap),  this.weekCardXpRatio */ 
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
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return userId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getXp() {
        return xp;
    }

    public void setXp(int xp) {
        this.xp = xp;
    }

    public long getLastLoginTime() {
        return lastLoginTime;
    }

    public void setLastLoginTime(long lastLoginTime) {
        this.lastLoginTime = lastLoginTime;
    }

    public int getLoginTimes() {
        return loginTimes;
    }

    public void setLoginTimes(int loginTimes) {
        this.loginTimes = loginTimes;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public int getWeekCardXp() {
        return weekCardXp;
    }

    public void setWeekCardXp(int weekCardXp) {
        this.weekCardXp = weekCardXp;
    }

    public int getWeekCardTime() {
        return weekCardTime;
    }

    public void setWeekCardTime(int weekCardTime) {
        this.weekCardTime = weekCardTime;
    }

    public long getVipMailTime() {
        return vipMailTime;
    }

    public void setVipMailTime(long vipMailTime) {
        this.vipMailTime = vipMailTime;
    }

    public long getWeekCardDailyNextRewardTime() {
        return weekCardDailyNextRewardTime;
    }

    public void setWeekCardDailyNextRewardTime(long weekCardDailyNextRewardTime) {
        this.weekCardDailyNextRewardTime = weekCardDailyNextRewardTime;
    }
    /*
    public long getWeekCardShopRefreshTime() {
        return weekCardShopRefreshTime;
    }

    public void setWeekCardShopRefreshTime(long weekCardShopRefreshTime) {
        this.weekCardShopRefreshTime = weekCardShopRefreshTime;
    }

    public Map<Integer, Integer> getWeekCardShopBuyMap() {
        return weekCardShopBuyMap;
    }

    public void setWeekCardShopBuyMap(Map<Integer, Integer> weekCardShopBuyMap) {
        this.weekCardShopBuyMap = weekCardShopBuyMap;
    }

    public boolean isWeekCardXpRatio() {
        return weekCardXpRatio;
    }

    public void setWeekCardXpRatio(boolean weekCardXpRatio) {
        this.weekCardXpRatio = weekCardXpRatio;
    }
    */
}
