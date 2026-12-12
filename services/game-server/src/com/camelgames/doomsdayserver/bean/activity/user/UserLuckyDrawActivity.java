package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "UserLuckyDrawActivity_")
public class UserLuckyDrawActivity extends UserActivityBasic {

    private static final long serialVersionUID = 1l;

    public static final String EntryTableName = "user_lucky_draw_activity";

    private List<Integer> itemTypeAndGids;
    private List<Reward> items;
    private List<Integer> takenPos = Lists.newArrayList();
    private List<Integer> specialTakenCount = Lists.newArrayList(); //特殊道具被获取的次数， 格式是 itemGid, count, itemGid, count
    private List<Integer> specialTakenCount2 = Lists.newArrayList(); // 特殊道具池2
    private int totalMultiple = 0; //获得大奖的倍数
    private int totalRound = 0; //获得大奖的轮数
    private int totalItemCount = 0; //总的道具消耗数量
    private int totalMojoItemCount = 0; //总的道具消耗里面直接用mojo购买的数量，因为功能修改已经没有实际意义
    private int totalTakeCount = 0; //总的抽奖次数
    private int totalNormalCount = 0; //总的普通奖项获得次数
    private boolean remindMail = false;
    private int specialPoolId;

    public static final int NORMAL = 0;
    public static final int MULTIPLE = 1;
    public static final int SPECIAL = 2;

    public static final int SPECIAL_POOL_1 = 101;
    public static final int SPECIAL_POOL_2 = 102;

    public static int combine(int type, int gid) {
        return type * 1000 + gid;
    }

    public static int getType(int combineId) {
        return combineId / 1000;
    }

    public static int getGid(int combineId) {
        return combineId % 1000;
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        itemTypeAndGids = GameUtility.splitAsIntegerList(rs.getString("item_types"), ",");
        items = RewardUtil.parseRewardStrWithOriginalLevel(rs.getString("item_data"));
        takenPos = GameUtility.splitAsIntegerList(rs.getString("taken_pos"), ",");
        specialTakenCount = GameUtility.splitAsIntegerList(rs.getString("special_taken_count"), ",");
        specialTakenCount2 = GameUtility.splitAsIntegerList(rs.getString("special2_taken_count"), ",");
        totalMultiple = rs.getInt("total_multiple");
        totalRound = rs.getInt("total_round");
        totalItemCount = rs.getInt("total_item_count");
        totalMojoItemCount = rs.getInt("total_mojo_item_count");
        totalTakeCount = rs.getInt("total_take_count");
        totalNormalCount = rs.getInt("total_normal_count");
        remindMail = rs.getBoolean("remind_mail");
        specialPoolId = rs.getInt("special_pool_id");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "item_types", "item_data", "taken_pos", "special_taken_count", "special2_taken_count", "total_multiple", "total_round", "total_item_count",
                "total_mojo_item_count", "total_take_count", "total_normal_count", "remind_mail", "special_pool_id" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { StringUtils.join(itemTypeAndGids, ","), RewardUtil.toSiconStr(items), StringUtils.join(takenPos, ","),
                StringUtils.join(specialTakenCount, ","), StringUtils.join(specialTakenCount2, ","), totalMultiple, totalRound, totalItemCount, totalMojoItemCount, totalTakeCount, totalNormalCount,
                remindMail, specialPoolId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public void reset(List<Reward> items, List<Integer> itemTypeAndGids, List<Integer> takenPos) {
        this.items = items;
        this.itemTypeAndGids = itemTypeAndGids;
        this.takenPos = takenPos;
        this.specialPoolId = 0;
    }

    public int getItemCount() {
        return this.items.size();
    }

    public Reward getItem(int i) {
        return items.get(i);
    }

    public int getItemType(int i) {
        return getType(itemTypeAndGids.get(i));
    }

    public int getItemConfGid(int i) {
        return getGid(itemTypeAndGids.get(i));
    }

    public boolean hasTaken(int i) {
        return this.takenPos.contains(i);
    }

    public int getCurrentStep() {
        return takenPos.size();
    }

    public boolean hasSpecialItem() {
        for (int i = 0; i < this.itemTypeAndGids.size(); ++i) {
            if (this.getItemType(i) == SPECIAL) {
                return items.get(i).getId() > 0;
            }
        }
        Assertion.isFalse(true, "something wrong! can not find special item! user=%d", this.userId);
        return false;
    }

    public void setSpecialItem(Reward reward) {
        for (int i = 0; i < this.itemTypeAndGids.size(); ++i) {
            if (this.getItemType(i) == SPECIAL) {
                items.remove(i);
                items.add(i, reward);
                return;
            }
        }
        Assertion.isFalse(true, "something wrong! can not find special item! user=%d", this.userId);
    }

    public List<Integer> getPool(int poolId) {
        List<Integer> pool;
        if (poolId == SPECIAL_POOL_1) {
            pool = this.specialTakenCount;
        } else {
            pool = this.specialTakenCount2;
        }
        return pool;
    }

    public void addSpecialTakenCount(int gid, int addCount) {
        addSpecialTakenCount(gid, addCount, this.specialPoolId);
    }

    public void addSpecialTakenCount(int gid, int addCount, int poolId) {
        List<Integer> pool = getPool(poolId);
        int index = findSpecialTakenGidPos(gid, poolId);
        if (index == -1) {
            pool.add(gid);
            pool.add(addCount);
        } else {
            int oldCount = pool.get(index + 1);
            pool.set(index + 1, oldCount + addCount);
        }
    }

    public int getSpecialTakenCount(int gid, int poolId) {
        List<Integer> pool = getPool(poolId);
        int index = findSpecialTakenGidPos(gid, poolId);
        return index != -1 ? pool.get(index + 1) : 0;
    }

    private int findSpecialTakenGidPos(int gid, int poolId) {
        List<Integer> pool = getPool(poolId);
        for (int i = 0; i < pool.size(); i += 2) {
            if (pool.get(i).intValue() == gid) {
                return i;
            }
        }
        return -1;
    }

    public void addTaken(int pos) {
        if (!takenPos.contains(pos)) {
            takenPos.add(pos);
        }
    }

    public int getCurrentMultiple() {
        int multiple = 0;
        for (int pos : this.takenPos) {
            if (this.getItemType(pos) == MULTIPLE) {
                multiple += items.get(pos).getId();
            }
        }
        return multiple == 0 ? 1 : multiple;
    }

    public int getTotalMultiple() {
        return totalMultiple;
    }

    public void setTotalMultiple(int totalMultiple) {
        this.totalMultiple = totalMultiple;
    }

    public int getTotalRound() {
        return totalRound;
    }

    public void setTotalRound(int totalRound) {
        this.totalRound = totalRound;
    }

    public List<Integer> getTakenPos() {
        return takenPos;
    }

    public void setTakenPos(List<Integer> takenPos) {
        this.takenPos = takenPos;
    }

    public int getTotalItemCount() {
        return totalItemCount;
    }

    public void setTotalItemCount(int totalItemCount) {
        this.totalItemCount = totalItemCount;
    }

    public int getTotalMojoItemCount() {
        return totalMojoItemCount;
    }

    public void setTotalMojoItemCount(int totalMojoItemCount) {
        this.totalMojoItemCount = totalMojoItemCount;
    }

    public int getTotalTakeCount() {
        return totalTakeCount;
    }

    public void setTotalTakeCount(int totalTakeCount) {
        this.totalTakeCount = totalTakeCount;
    }

    public int getTotalNormalCount() {
        return totalNormalCount;
    }

    public void setTotalNormalCount(int totalNormalCount) {
        this.totalNormalCount = totalNormalCount;
    }

    public boolean isRemindMail() {
        return remindMail;
    }

    public void setRemindMail(boolean remindMail) {
        this.remindMail = remindMail;
    }

    public int getSpecialPoolId() {
        return specialPoolId;
    }

    public void setSpecialPoolId(int specialPoolId) {
        this.specialPoolId = specialPoolId;
    }
}
