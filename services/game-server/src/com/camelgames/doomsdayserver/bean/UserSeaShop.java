package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Set;
import java.util.TreeSet;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.SeaShopConfManager;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Sets;

@CacheAnnotation(prefix = "user_sea_s")
public class UserSeaShop extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -7120254335691776996L;

    public static final String EntryTableName = "user_sea_shop";

    private long userId;
    private Set<Integer> shopBuy = Sets.newHashSet();
    private Set<Integer> userBuy = Sets.newHashSet();
    private Set<Integer> shopSell = Sets.newHashSet();
    private Set<Integer> userSell = Sets.newHashSet();
    private Set<Integer> shopExchange = Sets.newHashSet();
    private Set<Integer> userExchange = Sets.newHashSet();
    private long refreshTime;
    private int oldShopExchange; // 优化前，商店只有1个兑换物品，保留此列
    private int resetTimes = 0;
    private long lastResetTime;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        userId = rs.getLong("user_id");
        shopBuy = Sets.newHashSet(GameUtility.convertStringToList(rs.getString("shop_buy"), Integer.class));
        userBuy = Sets.newHashSet(GameUtility.convertStringToList(rs.getString("user_buy"), Integer.class));
        shopSell = Sets.newHashSet(GameUtility.convertStringToList(rs.getString("shop_sell"), Integer.class));
        userSell = Sets.newHashSet(GameUtility.convertStringToList(rs.getString("user_sell"), Integer.class));
        userExchange = Sets.newHashSet(GameUtility.convertStringToList(rs.getString("user_exchange"), Integer.class));
        shopExchange = Sets.newHashSet(GameUtility.convertStringToList(rs.getString("shop_exchange_str"), Integer.class));
        oldShopExchange = rs.getInt("shop_exchange");
        refreshTime = rs.getLong("refresh_time");
        resetTimes = rs.getInt("reset_times");
        lastResetTime = rs.getLong("last_reset_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "shop_buy", "user_buy", "shop_sell", "user_sell", "refresh_time", "reset_times", "last_reset_time","shop_exchange","shop_exchange_str","user_exchange" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, GameUtility.convertListToString(this.shopBuy), GameUtility.convertListToString(this.userBuy), GameUtility.convertListToString(this.shopSell),
                GameUtility.convertListToString(this.userSell), this.refreshTime, this.resetTimes, this.lastResetTime, this.oldShopExchange, GameUtility.convertListToString(this.shopExchange), GameUtility.convertListToString(this.userExchange) };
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

    public Set<Integer> getShopBuy() {
        return new TreeSet<Integer>(shopBuy);
    }

    public Set<Integer> getUserBuy() {
        return Sets.newHashSet(userBuy);
    }

    public Set<Integer> getShopSell() {
        return new TreeSet<Integer>(shopSell);
    }

    public Set<Integer> getUserSell() {
        return Sets.newHashSet(userSell);
    }

    public long getRefreshTime() {
        return refreshTime;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setShopBuy(Set<Integer> shopBuy) {
        this.shopBuy = shopBuy;
    }

    public void setUserBuy(Set<Integer> userBuy) {
        this.userBuy = userBuy;
    }

    public void setShopSell(Set<Integer> shopSell) {
        this.shopSell = shopSell;
    }

    public void setRefreshTime(long refreshTime) {
        this.refreshTime = refreshTime;
    }

    public void setUserSell(Set<Integer> userSell) {
        this.userSell = userSell;
    }

    public boolean needRefresh() {
        return Time.nowLong() - this.refreshTime > GlobalConf.instance.getSeaShopRefreshInterval();
    }

    public synchronized void refresh() {
        this.shopBuy = SeaShopConfManager.randomBuyList();
        this.userBuy = Sets.newHashSet();
        this.shopSell = SeaShopConfManager.randomSellList();
        this.userSell = Sets.newHashSet();
        this.shopExchange = SeaShopConfManager.randomExchangeList();
        this.userExchange = Sets.newHashSet();
        this.refreshTime = Time.nowLong();
    }

    public boolean isBuy(int buyId) {
        return this.userBuy.contains(buyId);
    }

    public boolean isSell(int sellId) {
        return this.userSell.contains(sellId);
    }

    public long getNextRefreshTime() {
        return this.refreshTime + GlobalConf.instance.getSeaShopRefreshInterval();
    }

    public void buy(int buyId) {
        this.userBuy.add(buyId);
    }

    public void sell(int sellId) {
        this.userSell.add(sellId);
    }

    public int getResetTimes() {
        return resetTimes;
    }

    public long getLastResetTime() {
        return lastResetTime;
    }

    public void setResetTimes(int resetTimes) {
        this.resetTimes = resetTimes;
    }

    public void setLastResetTime(long lastResetTime) {
        this.lastResetTime = lastResetTime;
    }

    public boolean needReset() {
        return !Time.isSameDay(Time.nowLong(), this.lastResetTime);
    }

    public void clearResetInfo() {
        this.resetTimes = 0;
        this.lastResetTime = Time.nowLong();
    }

    public void resetShop() {
        this.shopBuy = SeaShopConfManager.randomBuyList();
        this.userBuy = Sets.newHashSet();
        this.shopSell = SeaShopConfManager.randomSellList();
        this.userSell = Sets.newHashSet();
        this.shopExchange = SeaShopConfManager.randomExchangeList();
        this.userExchange = Sets.newHashSet();
        this.resetTimes += 1;
        this.lastResetTime = Time.nowLong();
    }

    public Set<Integer> getShopExchange() {
        return shopExchange;
    }

    public void setShopExchange(Set<Integer> shopExchange) {
        this.shopExchange = shopExchange;
    }

    public Set<Integer> getUserExchange() {
        return userExchange;
    }

    public void setUserExchange(Set<Integer> userExchange) {
        this.userExchange = userExchange;
    }
    public void exchange(int exchangeId) {
        this.userExchange.add(exchangeId);
    }
    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

}
