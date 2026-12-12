package com.camelgames.doomsdayserver.bean.activity.dungeonexplorer;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;

/**
 * @Title: UserDungeonPayDetail
 * @ClassName: com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.UserDungeonPayDetail.java
 * @Description: 地牢购买支付详情内容
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-01-14
 */
@CacheAnnotation(prefix = "dungeon_pay_detail_")
public class UserDungeonPayDetail extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -8676967137880018432L;

    public static final String ENTRY_TABLE = "user_dungeon_pay_detail";
    long id;
    long userId;
    int paymentType;
    int gid;
    int state;
    List<Integer> commonRewards;
    List<Integer> buffData;
    // 刷新次数
    private int refreshBuffTimes;

    int lastUpdateSecond;


    transient Object[] oldColumnValue;

    public UserDungeonPayDetail() {
    }

    public UserDungeonPayDetail(long userId) {
        this.userId = userId;
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        userId = rs.getLong("user_id");
        gid = rs.getInt("gid");
        state = rs.getInt("state");
        commonRewards = GameUtility.convertStringToList(rs.getString("reward"), Integer.class);
        buffData = GameUtility.convertStringToList(rs.getString("buff_data"), Integer.class);
        refreshBuffTimes = rs.getInt("refresh_buff_times");
        paymentType = rs.getInt("payment_type");
        lastUpdateSecond = rs.getInt("last_update_second");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"id", "user_id", "gid", "state", "reward", "buff_data", "payment_type", "last_update_second", "refresh_buff_times" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{id, userId, gid, state, GameUtility.convertListToString(commonRewards), GameUtility.convertListToString(buffData), paymentType,
                lastUpdateSecond, refreshBuffTimes};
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
        return new String[]{"user_id"};
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public String getEntryTableName() {
        return ENTRY_TABLE;
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[]{userId};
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


    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }


    public int getState() {
        return state;
    }

    public void setState(int state) {
        this.state = state;
    }

    public int getPaymentType() {
        return paymentType;
    }

    public void setPaymentType(int paymentType) {
        this.paymentType = paymentType;
    }

    public int getLastUpdateSecond() {
        return lastUpdateSecond;
    }

    public void setLastUpdateSecond(int lastUpdateSecond) {
        this.lastUpdateSecond = lastUpdateSecond;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public List<Integer> getBuffData() {
        return buffData;
    }

    public void setBuffData(List<Integer> buffData) {
        this.buffData = buffData;
    }

    public List<Integer> getCommonRewards() {
        return commonRewards;
    }

    public void setCommonRewards(List<Integer> commonRewards) {
        this.commonRewards = commonRewards;
    }

    public List<Reward> getCommonRewardList() {
        List<Reward> rewardList = Lists.newArrayList();
        int size = commonRewards.size();
        Reward r = null;
        for (int i = 0; i < size; i += 3) {
            r = new Reward(this.commonRewards.get(i), this.commonRewards.get(i + 1), this.commonRewards.get(i + 2));
            rewardList.add(r);
        }
        return rewardList;
    }

    public int getRefreshBuffTimes() {
        return refreshBuffTimes;
    }

    public void setRefreshBuffTimes(int refreshBuffTimes) {
        this.refreshBuffTimes = refreshBuffTimes;
    }
    
    public void addRefreshBuffTimes(int add) {
        this.refreshBuffTimes += add;
    }
}