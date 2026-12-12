package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "user_open_custom_activity")
public class UserOpenCustomActivity extends UserActivityBasic {
    private static final long serialVersionUID = -7850917960550868347L;

    public static final String EntryTableName = "user_open_custom_activity";

    private int pack; // 礼包gid
    private int gid; // 单份奖励gid
    private int level; // 单份奖励等级
    private int count; // 单份奖励数量
    private int cur; // 玩家选取的份数
    private int max; // 单份数量限制
    private int total; // 总数量限制
    private int rewardTime; // 发送奖励时间

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.pack = rs.getInt("pack");
        this.gid = rs.getInt("gid");
        this.level = rs.getInt("level");
        this.count = rs.getInt("count");
        this.cur = rs.getInt("cur");
        this.max = rs.getInt("max");
        this.total = rs.getInt("total");
        this.rewardTime = rs.getInt("reward_time");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "activity_id", "enter_time", "pack", "gid", "level", "count", "cur", "max", "total", "reward_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, activityId, enterTime, pack, gid, level, count, cur, max, total, rewardTime };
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
    protected String[] getExtraColumns() {
        return null;
    }

    @Override
    protected Object[] getExtraValues() {
        return null;
    }

    public int getPack() {
        return pack;
    }

    public int getGid() {
        return gid;
    }

    public int getLevel() {
        return level;
    }

    public int getCount() {
        return count;
    }

    public int getRewardTime() {
        return rewardTime;
    }

    public void setPack(int pack) {
        this.pack = pack;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public void setRewardTime(int rewardTime) {
        this.rewardTime = rewardTime;
    }

    public int getCur() {
        return cur;
    }

    public void setCur(int cur) {
        this.cur = cur;
    }

    public int getMax() {
        return max;
    }

    public void setMax(int max) {
        this.max = max;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public Reward getReward() {
        return new Reward(gid, level, count * cur);
    }

    public List<Integer> getShowList() {
        List<Integer> list = Lists.newArrayList();
        list.add(gid);
        list.add(level);
        list.add(count);
        list.add(max);
        return list;
    }

    public boolean hasRewarded() {
        return this.rewardTime > 0;
    }

}
