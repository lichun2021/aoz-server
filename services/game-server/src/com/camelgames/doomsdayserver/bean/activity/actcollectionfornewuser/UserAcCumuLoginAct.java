package com.camelgames.doomsdayserver.bean.activity.actcollectionfornewuser;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "user_ac_cumu_login_act")
public class UserAcCumuLoginAct extends EntryObject implements SqlObject {

    private static final transient String EntryTableName = "user_ac_cumu_login_act";
    private static final long serialVersionUID = 3504667828984742966L;

    private long id;

    private long userId;
    private long activityId;

    private long enterTime;

    /**
     * 登录的免费当前秒级时间戳
     */
    private int freeLoginTime;


    /**
     * 登录的购买对应当前秒级时间戳
     */
    private int paiedLoginTime;
    /**
     * 累积登录的总天数
     */
    private int cumuDays;

    /**
     * 免费领奖状态数据
     */
    private int freeCumuDays;

    /**
     * 购买状态
     */
    private int buyStatus;


    /**
     * 免费领奖状态
     */
    private int takeFreeRewardStaus;

    /**
     * 购买后的领奖状态
     */
    private int takePaidRewardStaus;
    private int start;
    private int end;

    private int takrFreeEnd;
    private int canBuyEnd;
    private int canTakePaidRwsEnd;



    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.activityId = rs.getLong("activity_id");
        this.enterTime = rs.getLong("enter_time");
        this.takeFreeRewardStaus = rs.getInt("take_free_reward_status");
        this.freeLoginTime = rs.getInt("free_login_time");
        this.paiedLoginTime = rs.getInt("paied_login_time");
        this.cumuDays = rs.getInt("cumu_days");
        this.takePaidRewardStaus = rs.getInt("take_paid_reward_status");
        this.buyStatus = rs.getInt("buy_status");
        this.freeCumuDays = rs.getInt("free_cumu_days");
        this.start = rs.getInt("start");
        this.end = rs.getInt("end");
        this.takrFreeEnd = rs.getInt("take_free_end");
        this.canBuyEnd = rs.getInt("can_buy_end");
        this.canTakePaidRwsEnd = rs.getInt("can_take_paid_rwd_end");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"id", "user_id", "activity_id", "enter_time", "free_login_time", "paied_login_time", "cumu_days", "buy_status",
                "take_free_reward_status", "take_paid_reward_status", "free_cumu_days","start", "end", "take_free_end","can_buy_end", "can_take_paid_rwd_end"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{this.id, this.userId, this.activityId, this.enterTime, this.freeLoginTime, this.paiedLoginTime, this.cumuDays, this.buyStatus,
                this.takeFreeRewardStaus, takePaidRewardStaus, freeCumuDays, this.start, this.end, this.takrFreeEnd, this.canBuyEnd, this.canTakePaidRwsEnd};
    }

    @Override
    public Object[] getOldColumnValue() {
        return this.oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[]{"user_id"};
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[]{this.userId};
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getFreeLoginTime() {
        return freeLoginTime;
    }

    public void setFreeLoginTime(int freeLoginTime) {
        this.freeLoginTime = freeLoginTime;
    }

    public int getCumuDays() {
        return cumuDays;
    }

    public void setCumuDays(int cumuDays) {
        this.cumuDays = cumuDays;
    }

    public int getBuyStatus() {
        return buyStatus;
    }

    public void setBuyStatus(int buyStatus) {
        this.buyStatus = buyStatus;
    }

    public int getTakeFreeRewardStaus() {
        return takeFreeRewardStaus;
    }

    public void setTakeFreeRewardStaus(int takeFreeRewardStaus) {
        this.takeFreeRewardStaus = takeFreeRewardStaus;
    }

    public int getTakePaidRewardStaus() {
        return takePaidRewardStaus;
    }

    public void setTakePaidRewardStaus(int takePaidRewardStaus) {
        this.takePaidRewardStaus = takePaidRewardStaus;
    }

    public int getFreeCumuDays() {
        return freeCumuDays;
    }

    public void setFreeCumuDays(int freeCumuDays) {
        this.freeCumuDays = freeCumuDays;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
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

    public long getEnterTime() {
        return enterTime;
    }

    public void setEnterTime(long enterTime) {
        this.enterTime = enterTime;
    }

    public int getPaiedLoginTime() {
        return paiedLoginTime;
    }

    public void setPaiedLoginTime(int paiedLoginTime) {
        this.paiedLoginTime = paiedLoginTime;
    }

    public int getStart() {
        return start;
    }

    public void setStart(int start) {
        this.start = start;
    }

    public int getEnd() {
        return end;
    }

    public void setEnd(int end) {
        this.end = end;
    }

    public int getTakrFreeEnd() {
        return takrFreeEnd;
    }

    public void setTakrFreeEnd(int takrFreeEnd) {
        this.takrFreeEnd = takrFreeEnd;
    }

    public int getCanBuyEnd() {
        return canBuyEnd;
    }

    public void setCanBuyEnd(int canBuyEnd) {
        this.canBuyEnd = canBuyEnd;
    }

    public int getCanTakePaidRwsEnd() {
        return canTakePaidRwsEnd;
    }

    public void setCanTakePaidRwsEnd(int canTakePaidRwsEnd) {
        this.canTakePaidRwsEnd = canTakePaidRwsEnd;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

}
