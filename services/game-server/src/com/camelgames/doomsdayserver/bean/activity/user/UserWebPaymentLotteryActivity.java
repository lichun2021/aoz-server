package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.google.common.collect.Maps;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

@CacheAnnotation(prefix = "user_web_payment_lottery_activity")
public class UserWebPaymentLotteryActivity extends UserActivityBasic{

    public static final String EntryTableName = "user_web_payment_lottery_activity";
    private static final long serialVersionUID = 4365426897721903851L;

    private int currentPurchaseScore;
    private int currentDrawScore;
    private int currentDrawCount; // 这里currentDrawCount不一定整除currentDrawScore
    private Map<Integer, Integer> drawCount = Maps.newHashMap();

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.currentPurchaseScore = rs.getInt("current_purchase_score");
        this.currentDrawScore = rs.getInt("current_draw_score");
        this.currentDrawCount = rs.getInt("current_draw_count");
        this.drawCount = GameUtility.convertListStringToMap(rs.getString("draw_count"));
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "current_purchase_score", "current_draw_score", "current_draw_count", "draw_count" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { currentPurchaseScore, currentDrawScore, currentDrawCount, GameUtility.convertIntMapToStr(drawCount) };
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
        return new String[] { "current_purchase_score", "current_draw_score", "current_draw_count" };
    }

    public int getCurrentPurchaseScore() {
        return currentPurchaseScore;
    }

    public void setCurrentPurchaseScore(int currentPurchaseScore) {
        this.currentPurchaseScore = currentPurchaseScore;
    }

    public int getCurrentDrawCount() {
        return currentDrawCount;
    }

    public void setCurrentDrawCount(int currentDrawCount) {
        this.currentDrawCount = currentDrawCount;
    }

    public int getCurrentDrawScore() {
        return currentDrawScore;
    }

    public void setCurrentDrawScore(int currentDrawScore) {
        this.currentDrawScore = currentDrawScore;
    }

    public Map<Integer, Integer> getDrawCount() {
        return drawCount;
    }

    public void drawReward(Reward reward) {
        if (drawCount.containsKey(reward.getId())) {
            drawCount.put(reward.getId(), drawCount.get(reward.getId()) + 1);
        } else {
            drawCount.put(reward.getId(), 1);
        }
    }
}
