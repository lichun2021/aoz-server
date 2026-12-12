package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.google.common.collect.Sets;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Set;

@CacheAnnotation(prefix = "user_web_payment_invitation_activity")
public class UserWebPaymentInvitationActivity extends UserActivityBasic {

    private static final long serialVersionUID = -1736677912964623685L;
    private int currentPoint;
    private Set<Integer> rewardPoint = Sets.newHashSet();

    public static final String EntryTableName = "user_web_payment_invitation_activity";

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.currentPoint = rs.getInt("current_point");
        this.rewardPoint =  GameUtility.convertStringToSet(rs.getString("reward_point"), Integer.class);
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "current_point", "reward_point" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { this.currentPoint, GameUtility.convertListToString(this.rewardPoint) };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] { "current_point" };
    }

    public int getCurrentPoint() {
        return currentPoint;
    }

    public void setCurrentPoint(int currentPoint) {
        this.currentPoint = currentPoint;
    }

    public void addRewardPoint(Set<Integer> rewards) {
        rewardPoint.addAll(rewards);
    }
}
