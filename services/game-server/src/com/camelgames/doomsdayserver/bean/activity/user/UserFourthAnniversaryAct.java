package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "u_f_a_")
public class UserFourthAnniversaryAct extends UserActivityBasic {

    private static final long serialVersionUID = -3516906809433689878L;

    public static final String EntryTableName = "user_fourth_anniversary";

    // 0:未分享年报,1:已分享
    private int shareAnnals;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.shareAnnals = rs.getInt("share_annals");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "share_annals"};
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { shareAnnals };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getShareAnnals() {
        return shareAnnals;
    }

    public void setShareAnnals(int shareAnnals) {
        this.shareAnnals = shareAnnals;
    }
}
