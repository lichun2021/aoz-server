package com.camelgames.doomsdayserver.bean.allibattle;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.AlliBattleCostStatus;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "a_b_cost_i")
public class AlliBattleCostItem extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -6884505732644060528L;

    public static String EntryTableName = "alli_battle_cost_item";

    private long id;
    private long userId;
    private List<Reward> cost = Lists.newArrayList();
    private long costTime = Time.nowLong();
    private AlliBattleCostStatus status = AlliBattleCostStatus.cost;
    private String requestName;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.cost = RewardUtil.from(rs.getString("cost"));
        this.costTime = rs.getLong("cost_time");
        this.status = IdEnum.get(AlliBattleCostStatus.class, rs.getInt("status"));
        this.requestName = rs.getString("request_name");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "cost", "cost_time", "status", "request_name" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, RewardUtil.to(this.cost), this.costTime, this.status.id(), this.requestName };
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
    public String[] getIncrementColunmNames() {
        return null;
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

    public long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public List<Reward> getCost() {
        return cost;
    }

    public long getCostTime() {
        return costTime;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setCost(List<Reward> cost) {
        this.cost = cost;
    }

    public void setCostTime(long costTime) {
        this.costTime = costTime;
    }

    public AlliBattleCostStatus getStatus() {
        return status;
    }

    public void setStatus(AlliBattleCostStatus status) {
        this.status = status;
    }

    public List<Integer> getCostItem() {
        return RewardUtil.toList(this.cost);
    }

    public String getRequestName() {
        return requestName;
    }

    public void setRequestName(String requestName) {
        this.requestName = requestName;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

}
