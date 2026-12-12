package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.google.common.collect.Maps;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

@CacheAnnotation(prefix = "user_web_payment_pack_activity")
public class UserWebPaymentPackActivity extends UserActivityBasic {

    public static final String EntryTableName = "user_web_payment_pack_activity";
    private static final long serialVersionUID = 1446210949357911382L;

    private Map<Integer, Integer> buyCount = Maps.newHashMap();

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.buyCount = GameUtility.convertListStringToMap(rs.getString("buy_count"));
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "buy_count" } ;
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { GameUtility.convertIntMapToStr(buyCount) };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public Map<Integer, Integer> getBuyCount() {
        return buyCount;
    }
}
