package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.Random;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.TowerDefenceConfManager;
import com.camelgames.doomsdayserver.configs.TowerDefenceItemConf;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

@CacheAnnotation(prefix = "user_endless_ord_shop")
public class UserEndlessOrdnanceShop extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -7120254335691772296L;

    public static final String EntryTableName = "user_endless_ordnance_shop";

    private long userId;
    private Map<Integer,Integer> shopItems = Maps.newHashMap();
    private Map<Integer,Integer> shopItemNums = Maps.newHashMap();
    private Map<Integer,Integer> itemDiscount = Maps.newHashMap();
    
    private Map<Integer,Integer> userBuyItems = Maps.newHashMap();
    private int refreshIndex;
    private long lastResetTime;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        userId = rs.getLong("user_id");
        shopItems = GameUtility.convertListStringToMap(rs.getString("shop_items"));
        shopItemNums = GameUtility.convertListStringToMap(rs.getString("shop_item_nums"));
        itemDiscount = GameUtility.convertListStringToMap(rs.getString("item_discount"));
        userBuyItems = GameUtility.convertListStringToMap(rs.getString("user_buy_items"));
        refreshIndex = rs.getInt("refresh_index");
        lastResetTime = rs.getLong("last_reset_time");
    }
    
    public boolean needRefresh(){
        return !Time.isSameDay(Time.nowLong(), this.lastResetTime);
    }
    
    public void refresh(int index){
        this.shopItems.clear();
        this.shopItemNums.clear();
        this.itemDiscount.clear();
        Random rand = new Random();
        int ran = rand.nextInt(3)+6;//随机6--8个
        int count = 0;
        int i = 0;
        while(i < ran){
            if(count > 15){
                break;
            }
            int id = TowerDefenceConfManager.getInstance().randomItem(index);
            TowerDefenceItemConf conf = TowerDefenceConfManager.getInstance().getTowerDefenceItemConf(id);
            if(conf != null){
                this.shopItems.put(i, id);
                this.shopItemNums.put(i, 1);
                int discount = TowerDefenceConfManager.getInstance().randomDiscount(id);
                this.itemDiscount.put(i, discount);
                i++;
            }
            count++;
        }
    }
    
    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "shop_items", "shop_item_nums", "item_discount", "user_buy_items", "refresh_index", "last_reset_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, GameUtility.convertIntMapToStr(this.shopItems), GameUtility.convertIntMapToStr(this.shopItemNums),
                GameUtility.convertIntMapToStr(this.itemDiscount), GameUtility.convertIntMapToStr(userBuyItems),this.refreshIndex,this.lastResetTime };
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

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }
    
    public long getUserId() {
        return userId;
    }
    
    public void setUserId(long userId) {
        this.userId = userId;
    }

    public Map<Integer, Integer> getShopItems() {
        if(shopItems == null){
            shopItems = Maps.newHashMap();
        }
        return shopItems;
    }

    public void setShopItems(Map<Integer, Integer> shopItems) {
        this.shopItems = shopItems;
    }

    public Map<Integer,Integer> getUserBuyItems() {
        if(userBuyItems == null){
            userBuyItems = Maps.newHashMap();
        }
        return userBuyItems;
    }

    public void setUserBuyItems(Map<Integer,Integer> userBuyItems) {
        this.userBuyItems = userBuyItems;
    }

    public int getRefreshIndex() {
        return refreshIndex;
    }

    public void setRefreshIndex(int refreshIndex) {
        this.refreshIndex = refreshIndex;
    }
    
    public long getLastResetTime() {
        return lastResetTime;
    }

    public void setLastResetTime(long lastResetTime) {
        this.lastResetTime = lastResetTime;
    }

    public Map<Integer,Integer> getItemDiscount() {
        return itemDiscount;
    }

    public void setItemDiscount(Map<Integer,Integer> itemDiscount) {
        this.itemDiscount = itemDiscount;
    }

    public Map<Integer,Integer> getShopItemNums() {
        return shopItemNums;
    }

    public void setShopItemNums(Map<Integer,Integer> shopItemNums) {
        this.shopItemNums = shopItemNums;
    }

}
