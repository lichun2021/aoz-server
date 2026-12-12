package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

@CacheAnnotation(prefix = "UserAuctionActivity_")
public class UserAuctionActivity extends UserActivityBasic {

    private static final long serialVersionUID = 1l;

    public static final String EntryTableName = "user_auction_activity";
    
    private long auctionItemId;
    private int price;
    private int priceTime;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.auctionItemId = rs.getLong("auction_itemid");
        this.price = rs.getInt("price");
        this.priceTime = rs.getInt("price_time");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "auction_itemid", "price", "price_time"};
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { auctionItemId, price, priceTime};
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }
    
    public long getAuctionItemId() {
        return auctionItemId;
    }

    public void setAuctionItemId(long auctionItemId) {
        this.auctionItemId = auctionItemId;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public int getPriceTime() {
        return priceTime;
    }

    public void setPriceTime(int priceTime) {
        this.priceTime = priceTime;
    }

}
