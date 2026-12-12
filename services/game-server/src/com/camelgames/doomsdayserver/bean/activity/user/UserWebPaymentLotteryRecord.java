package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWebPaymentLottery;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@CacheAnnotation(prefix = "user_web_payment_lottery_record")
public class UserWebPaymentLotteryRecord extends EntryObject implements SqlObject {

    public static final String EntryTableName = "user_web_payment_lottery_record";
    private static final long serialVersionUID = -6319233001888321721L;

    private long id;
    private long userId;
    private long activityId;
    private int drawCount;
    private List<Integer> drawRewards;
    private boolean jackPotTag;
    private int luckPoint;
    private long drawTimestamp;
    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.activityId = rs.getLong("activity_id");
        this.drawCount = rs.getInt("draw_count");
        this.drawRewards = GameUtility.convertStringToList(rs.getString("draw_rewards"), Integer.class);
        this.luckPoint = rs.getInt("luck_point");
        this.jackPotTag = rs.getBoolean("jack_pot_tag");
        this.drawTimestamp = rs.getLong("draw_timestamp");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "activity_id", "draw_count", "draw_rewards", "luck_point", "jack_pot_tag", "draw_timestamp" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.activityId, this.drawCount, GameUtility.convertListToString(drawRewards), this.luckPoint, this.jackPotTag, this.drawTimestamp };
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
        return true;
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
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getDrawCount() {
        return drawCount;
    }

    public void setDrawCount(int drawCount) {
        this.drawCount = drawCount;
    }

    public List<Integer> getDrawRewards() {
        return drawRewards;
    }

    public void setDrawRewards(List<Integer> drawRewards) {
        this.drawRewards = drawRewards;
    }

    public long getDrawTimestamp() {
        return drawTimestamp;
    }

    public void setDrawTimestamp(long drawTimestamp) {
        this.drawTimestamp = drawTimestamp;
    }

    public boolean isJackPotTag() {
        return jackPotTag;
    }

    public void setJackPotTag(boolean jackPotTag) {
        this.jackPotTag = jackPotTag;
    }

    public int getLuckPoint() {
        return luckPoint;
    }

    public void setLuckPoint(int luckPoint) {
        this.luckPoint = luckPoint;
    }

    public ViewWebPaymentLottery toView() {
        List<Reward> rewards = RewardUtil.fromList(drawRewards);
        ViewWebPaymentLottery view = new ViewWebPaymentLottery();
        view.reward = rewards.get(0);
        view.timestamp = drawTimestamp;
        return view;
    }
}
