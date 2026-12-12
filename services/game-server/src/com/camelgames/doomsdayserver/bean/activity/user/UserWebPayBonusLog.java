package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.google.common.collect.Lists;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@CacheAnnotation(prefix = "u_wpb_l")
public class UserWebPayBonusLog extends UserActivityBasic {
    private static final long serialVersionUID = 6321705644673539713L;
    public static final String EntryTableName = "user_webpay_bonus_log";

    private List<Integer> paid = Lists.newArrayList();

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        paid = GameUtility.convertStringToList(rs.getString("paid"), Integer.class);
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "paid" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { GameUtility.convertListToString(paid) };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public List<Integer> getPaid() {
        return paid;
    }

    public void addPaid(int gid) {
        this.paid.add(gid);
    }
}
