package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.EndlessShopConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "user_endless_shop")
public class UserEndlessShop extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -7120254335691772296L;

    public static final String EntryTableName = "user_endless_shop";

    private long userId;
    private List<Integer> shopItemGids = Lists.newArrayList();

    private List<Integer> shopItemBuyCounts = Lists.newArrayList();
    private long lastResetTime;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        userId = rs.getLong("user_id");
        shopItemGids = GameUtility.convertStringToList(rs.getString("shop_item_gids"), Integer.class);
        shopItemBuyCounts = GameUtility.convertStringToList(rs.getString("shop_item_buy_counts"), Integer.class);
        lastResetTime = rs.getLong("last_reset_time");
    }
    
    public int getGidBuysCount(int itemId){
        int count = 0;
        for(int i = 0; i < shopItemGids.size(); i++){
            if(shopItemGids.get(i) == itemId){
                count = shopItemBuyCounts.get(i);
                break;
            }
        }
        return count;
    }
    
    public void addItemBuyCount(int itemId,int count){
        for(int i = 0; i < shopItemGids.size(); i++){
            if(shopItemGids.get(i) == itemId){
                shopItemBuyCounts.set(i, shopItemBuyCounts.get(i) + count);
                break;
            }
        }
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "shop_item_gids", "shop_item_buy_counts", "last_reset_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, GameUtility.convertListToString(this.shopItemGids), GameUtility.convertListToString(this.shopItemBuyCounts), this.lastResetTime };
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
    
    public List<Integer> getShopItemGids() {
        return shopItemGids;
    }

    public void setShopItemGids(List<Integer> shopItemGids) {
        this.shopItemGids = shopItemGids;
    }

    public List<Integer> getShopItemBuyCounts() {
        return shopItemBuyCounts;
    }

    public void setShopItemBuyCounts(List<Integer> shopItemBuyCounts) {
        this.shopItemBuyCounts = shopItemBuyCounts;
    }

    public long getLastResetTime() {
        return lastResetTime;
    }

    public void setLastResetTime(long lastResetTime) {
        this.lastResetTime = lastResetTime;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }
    
    public boolean needRefresh(){
        return Time.nowLong() - this.lastResetTime > GlobalConf.instance.getEndlessShopRefreshInterval();
    }
    
    /**
     * 检查一下玩家数据和配置的道具数量是否一致，不一致则刷新
     */
    public boolean checkShopItemCount() {
        Map<Integer, EndlessShopConf> shopConfMap = ConfigManager.getInstance().getEndlessShopConfMap();
        if (shopConfMap == null || shopItemGids.size() == shopConfMap.size()) {
            return false;
        }
        shopItemGids.clear();
        shopItemBuyCounts.clear();
        for (int gid : shopConfMap.keySet()) {
            shopItemGids.add(gid);
            shopItemBuyCounts.add(0);
        }
        this.lastResetTime = Time.startOfDay(Time.nowLong());
        return true;
    }
    
    public void refresh(){
        if(needRefresh()){
            for(int i = 0; i< shopItemBuyCounts.size(); i++){
                shopItemBuyCounts.set(i, 0);
            }
        }
        this.lastResetTime = Time.startOfDay(Time.nowLong());
    }

}
