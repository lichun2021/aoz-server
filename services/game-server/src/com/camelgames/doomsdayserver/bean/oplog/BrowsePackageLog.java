package com.camelgames.doomsdayserver.bean.oplog;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

/**
 * 用户浏览月卡/基金(已有queryFund)/礼包打点，凡是与付费相关的都关联一个浏览打点。[新增付费项的时候，也同步增加打点];
 * 记录格式：user_id type(按payment_record表的type类型对应) 类型（主动浏览/被动弹出)
 * timestamp(系统处理时间，和log表记录类似)
 */
@CacheAnnotation(prefix = "browse_package_log")
public class BrowsePackageLog extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -4505904720404938343L;

    public static final String EntryTableName = "browse_package_log";

    private long id;
    private long userId;
    private int gid; // 礼包id
    private int actType;// 活动礼包类型
    private int active;// 1:主动浏览 0: 被动弹出
    private long nowTime = Time.nowLong();// 系统处理时间
    private int openTime;// 打开页面时间
    private int closeTime;// 关闭页面时间
    private int dataTime = GameUtility.getDateId(Time.nowLong()); // yyyyMMdd
    private int times;// 时间差,表示玩家本次浏览的时长，单位是秒

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.gid = rs.getInt("gid");
        this.actType = rs.getInt("act_type");
        this.active = rs.getInt("active");
        this.nowTime = rs.getLong("now_time");
        this.openTime = rs.getInt("open_time");
        this.closeTime = rs.getInt("close_time");
        this.dataTime = rs.getInt("data_time");
        this.times = rs.getInt("times");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "gid", "act_type", "active", "now_time", "open_time", "close_time", "data_time", "times" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, gid, actType, active, nowTime, openTime, closeTime, dataTime, closeTime - openTime };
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
        return new String[] { "user_id" };
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.userId };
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
        return this.id;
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

    public int getType() {
        return actType;
    }

    public void setType(int type) {
        this.actType = type;
    }

    public int getActive() {
        return active;
    }

    public void setActive(int active) {
        this.active = active;
    }

    public long getTimestamp() {
        return nowTime;
    }

    public void setTimestamp(long timestamp) {
        this.nowTime = timestamp;
    }

    public int getOpenTime() {
        return openTime;
    }

    public void setOpenTime(int openTime) {
        this.openTime = openTime;
    }

    public int getCloseTime() {
        return closeTime;
    }

    public void setCloseTime(int closeTime) {
        this.closeTime = closeTime;
    }

    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }
    
    public int getTimes() {
        return times;
    }

    public void setTimes(int times) {
        this.times = times;
    }

    @Override
    public String[] getIncrementColunmNames() {

        return null;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

}
