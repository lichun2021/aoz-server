package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

@CacheAnnotation(prefix = "u_f_a_b")
public class UserFifthAnniversaryBpAct extends UserActivityBasic {


    private static final long serialVersionUID = 7663262172370279811L;
    public static final String EntryTableName = "user_fifth_anniversary_bp";

    private boolean unlockPayment;
    private boolean refund;
    private Map<Integer, Integer> bpState = Maps.newHashMap();
    private Map<Integer, Integer> paymentBpState = Maps.newHashMap();
    private int currentDay;
    private int costSignDay;
    private long lastLoginTime;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.unlockPayment = rs.getBoolean("unlock_payment");
        this.refund = rs.getBoolean("refund");
        this.bpState = GameUtility.convertListStringToMap(rs.getString("bp_status"));
        this.paymentBpState = GameUtility.convertListStringToMap(rs.getString("payment_bp_state"));
        this.currentDay = rs.getInt("current_day");
        this.costSignDay = rs.getInt("cost_sign_day");
        this.lastLoginTime = rs.getLong("last_login_time");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "unlock_payment", "refund", "bp_status", "payment_bp_state", "current_day", "cost_sign_day", "last_login_time" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { this.unlockPayment, this.refund, GameUtility.convertIntMapToStr(this.bpState), GameUtility.convertIntMapToStr(this.paymentBpState), this.currentDay, this.costSignDay, this.lastLoginTime };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public boolean isUnlockPayment() {
        return unlockPayment;
    }

    public void setUnlockPayment(boolean unlockPayment) {
        this.unlockPayment = unlockPayment;
    }

    public boolean isRefund() {
        return refund;
    }

    public void setRefund(boolean refund) {
        this.refund = refund;
    }

    public int getCurrentDay() {
        return currentDay;
    }

    public void setCurrentDay(int currentDay) {
        this.currentDay = currentDay;
    }

    public long getLastLoginTime() {
        return lastLoginTime;
    }

    public void setLastLoginTime(long lastLoginTime) {
        this.lastLoginTime = lastLoginTime;
    }

    public Map<Integer, Integer> getBpState() {
        return bpState;
    }

    public Map<Integer, Integer> getPaymentBpState() {
        return paymentBpState;
    }

    public void refund() {
        this.unlockPayment = false;
        this.refund = true;
        this.paymentBpState = Maps.newHashMap();
    }

    public void unlockPayment() {
        this.unlockPayment = true;
        this.bpState.forEach((k, v) -> {
            if (v == GameEnums.ActivityTaskStatus.finished.id() || v == GameEnums.ActivityTaskStatus.rewarded.id()) {
                paymentBpState.put(k, GameEnums.ActivityTaskStatus.finished.id());
            }
        });
    }

    public int getRewardState(int day) {
        return bpState.containsKey(day) ? bpState.get(day) : GameEnums.ActivityTaskStatus.unfinished.id();
    }

    public int getPaymentRewardState(int day) {
        return paymentBpState.containsKey(day) ? paymentBpState.get(day) : GameEnums.ActivityTaskStatus.unfinished.id();
    }

    public void rewardDay(int day) {
        this.bpState.put(day, GameEnums.ActivityTaskStatus.rewarded.id());
    }

    public void rewardPaymentDay(int day) {
        this.paymentBpState.put(day, GameEnums.ActivityTaskStatus.rewarded.id());
    }

    public void addCostSignDay() {
        this.costSignDay++;
    }

    public boolean haveRewards() {
        int count = currentDay;
        while (count > 0) {
            if (getRewardState(count) == GameEnums.ActivityTaskStatus.finished.id() || getPaymentRewardState(count) == GameEnums.ActivityTaskStatus.finished.id()) {
                return true;
            }
            count--;
        }
        return false;
    }

    public void reset() {
        this.currentDay = 1;
        this.lastLoginTime = Time.nowLong();
        this.bpState = Maps.newHashMap();
        this.paymentBpState = Maps.newHashMap();
        this.bpState.put(1, GameEnums.ActivityTaskStatus.finished.id());
    }

    public void moveToNextDay() {
        this.currentDay += 1;
        this.lastLoginTime -= Time.Day;
        this.bpState.put(currentDay, GameEnums.ActivityTaskStatus.finished.id());
        if (unlockPayment) {
            this.paymentBpState.put(currentDay, GameEnums.ActivityTaskStatus.finished.id());
        }
    }
}
