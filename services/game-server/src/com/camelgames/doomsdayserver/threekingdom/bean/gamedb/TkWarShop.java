package com.camelgames.doomsdayserver.threekingdom.bean.gamedb;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.valleywar.GvgItemConf;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "tk_war_shop")
public class TkWarShop extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "three_kingdom_war_shop";
    
    private long userId;
    private List<Integer> items = Lists.newArrayList();
    private List<Integer> count = Lists.newArrayList();
    private List<Integer> discount = Lists.newArrayList();
    private int refreshCount;
    private int lastRefreshTime;
    
    transient Object[] oldColumnValue;
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        userId = rs.getLong("user_id");
        List<Integer> shopItems = GameUtility.convertStringToList(rs.getString("shop_items"), Integer.class);
        for (int i = 0; i < shopItems.size(); i += 3) {
            items.add(shopItems.get(i));
            count.add(shopItems.get(i + 1));
            discount.add(shopItems.get(i + 2));
        }
        refreshCount = rs.getInt("refresh_count");
        lastRefreshTime = rs.getInt("last_refresh_time");
    }

    public boolean needRefresh(){
        return !Time.isSameDay(Time.nowLong(), lastRefreshTime * Time.Second);
    }
    
    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "shop_items", "refresh_count", "last_refresh_time" };
    }
    
    private List<Integer> getShopItems() {
        List<Integer> ret = Lists.newArrayList();
        for (int i = 0; i < items.size(); i++) {
            ret.add(items.get(i));
            ret.add(count.get(i));
            ret.add(discount.get(i));
        }
        return ret;
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { userId, GameUtility.convertListToString(getShopItems()), refreshCount, lastRefreshTime };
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
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return userId;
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

    public List<Integer> getItems() {
        return items;
    }

    public void setItems(List<Integer> items) {
        this.items = items;
    }

    public List<Integer> getCount() {
        return count;
    }

    public void setCount(List<Integer> count) {
        this.count = count;
    }

    public List<Integer> getDiscount() {
        return discount;
    }

    public void setDiscount(List<Integer> discount) {
        this.discount = discount;
    }

    public int getRefreshCount() {
        return refreshCount;
    }

    public void setRefreshCount(int refreshCount) {
        this.refreshCount = refreshCount;
    }

    public int getLastRefreshTime() {
        return lastRefreshTime;
    }

    public void setLastRefreshTime(int lastRefreshTime) {
        this.lastRefreshTime = lastRefreshTime;
    }

    public void refresh() {
        List<GvgItemConf> confs = ConfigManager.getInstance().getGvgItemConfs();
        this.items.clear();
        this.count.clear();
        this.discount.clear();
        RandomElementFactory<GvgItemConf> fac = new RandomElementFactory<>();
        for (GvgItemConf conf : confs) {
            int weight = conf.getShopWeight().get(Math.min(refreshCount, conf.getShopWeight().size() - 1));
            fac.add(conf, weight);
        }
        for (int i = 0; i < 3; i++) {
            GvgItemConf conf = fac.get();
            this.items.add(conf.getGid());
            this.count.add(1);
            RandomElementFactory<Integer> discountFac = new RandomElementFactory<>();
            for (int j = 0; j < conf.getShopDiscount().size(); j += 2) {
                int dis = conf.getShopDiscount().get(j);
                int weight = conf.getShopDiscount().get(j + 1);
                discountFac.add(dis, weight);
            }
            this.discount.add(discountFac.get());
        }
        this.lastRefreshTime = Time.nowInt();
    }
}
