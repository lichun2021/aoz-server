package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Set;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.MonthCardShopConf;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Sets;

@CacheAnnotation(prefix = "mcard_s")
public class MonthCardShop extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -7120254335691776996L;

    public static final String EntryTableName = "monthcard_shop";

    private long userId;
    private Set<Integer> sell = Sets.newHashSet();
    private Set<Integer> buy = Sets.newHashSet();
    private int refreshTime = Time.nowInt();

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        userId = rs.getLong("user_id");
        sell = Sets.newHashSet(GameUtility.convertStringToList(rs.getString("sell"), Integer.class));
        buy = Sets.newHashSet(GameUtility.convertStringToList(rs.getString("buy"), Integer.class));
        refreshTime = rs.getInt("refresh_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "sell", "buy", "refresh_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, GameUtility.convertListToString(this.sell), GameUtility.convertListToString(this.buy), this.refreshTime };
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

    public int getRefreshTime() {
        return refreshTime;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public Set<Integer> getSell() {
        return Sets.newTreeSet(sell);
    }

    public Set<Integer> getBuy() {
        return Sets.newTreeSet(buy);
    }

    public void setSell(Set<Integer> sell) {
        this.sell = sell;
    }

    public void setBuy(Set<Integer> buy) {
        this.buy = buy;
    }

    public void setRefreshTime(int refreshTime) {
        this.refreshTime = refreshTime;
    }

    public void reset() {
        this.refreshTime = Time.nowInt();
        this.sell.clear();
        this.buy.clear();
        for (int index = 0; index < GlobalConf.instance.getMonthCardShopItems(); index++) {
            RandomElementFactory<Integer> factory = new RandomElementFactory<Integer>();
            for (MonthCardShopConf conf : ConfigManager.getInstance().getMonthCardShopConfMap().values()) {
                if (this.sell.contains(conf.getId()))
                    continue;
                factory.add(conf.getId(), conf.getRate());
            }
            this.sell.add(factory.get());
        }
    }

    public void buy(int id) {
        this.buy.add(id);
    }

    public int getRefreshTimeLeft() {
        long weekStart = Time.startOfWeek(this.refreshTime * Time.Second);
        return (int) ((weekStart + Time.Week) / Time.Second) - Time.nowInt();
    }

}
