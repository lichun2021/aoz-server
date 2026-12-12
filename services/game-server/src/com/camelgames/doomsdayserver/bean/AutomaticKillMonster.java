package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAutomaticKillMonster;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAutomaticKillMonster;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "automatic_kill_monster")
public class AutomaticKillMonster extends EntryObject implements SqlObject {

    public static final String EntryTableName = "automatic_kill_monster";

    private static final long serialVersionUID = -1365494393629896471L;

    private long userId;
    private int minLevel;
    private int maxlevel;
    private int maxQueue;
    private List<Integer> soliders1 = Lists.newArrayList();
    private List<Integer> soliders2 = Lists.newArrayList();
    private List<Integer> soliders3 = Lists.newArrayList();
    private List<Integer> soliders4 = Lists.newArrayList();
    private List<Integer> soliders5 = Lists.newArrayList();
    private List<Long> fighterIds = Lists.newArrayList();
    private int endTime;
    private List<Integer> items = Lists.newArrayList();
    private int autoState;
    private int clickCount;
    private int clickTimes;
    private List<Integer> usedItems = Lists.newArrayList();
    private int totalTime;
    private int timeLimitInMinute;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.minLevel = rs.getInt("min_level");
        this.maxlevel = rs.getInt("max_level");
        this.maxQueue = rs.getInt("max_queue");
        this.soliders1 = GameUtility.convertStringToList(rs.getString("soliders1"), Integer.class);
        this.soliders2 = GameUtility.convertStringToList(rs.getString("soliders2"), Integer.class);
        this.soliders3 = GameUtility.convertStringToList(rs.getString("soliders3"), Integer.class);
        this.soliders4 = GameUtility.convertStringToList(rs.getString("soliders4"), Integer.class);
        this.soliders5 = GameUtility.convertStringToList(rs.getString("soliders5"), Integer.class);
        this.fighterIds = GameUtility.convertStringToList(rs.getString("fighter_ids"), Long.class);
        this.endTime = rs.getInt("end_time");
        this.items = GameUtility.convertStringToList(rs.getString("items"), Integer.class);
        this.autoState = rs.getInt("auto_state");
        this.clickCount = rs.getInt("click_count");
        this.clickTimes = rs.getInt("click_times");
        this.totalTime = rs.getInt("total_time");
        this.usedItems = GameUtility.convertStringToList(rs.getString("used_items"), Integer.class);
        this.timeLimitInMinute = rs.getInt("time_limit_in_minute");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "min_level", "max_level", "max_queue", "soliders1", "soliders2", "soliders3", "soliders4", "soliders5", "fighter_ids", "end_time", "items", "auto_state", "click_count", "click_times",
                "total_time", "used_items", "time_limit_in_minute" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, this.minLevel, this.maxlevel, this.maxQueue, GameUtility.convertListToString(this.soliders1), GameUtility.convertListToString(this.soliders2), GameUtility
                .convertListToString(this.soliders3), GameUtility.convertListToString(this.soliders4), GameUtility.convertListToString(this.soliders5), GameUtility.convertListToString(this.fighterIds), this.endTime, GameUtility.convertListToString(this.items), this.autoState, this.clickCount,
                this.clickTimes, this.totalTime, GameUtility.convertListToString(this.usedItems), this.timeLimitInMinute };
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
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.userId;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getMinLevel() {
        return minLevel;
    }

    public void setMinLevel(int minLevel) {
        this.minLevel = minLevel;
    }

    public int getMaxlevel() {
        return maxlevel;
    }

    public void setMaxlevel(int maxlevel) {
        this.maxlevel = maxlevel;
    }

    public int getMaxQueue() {
        return maxQueue;
    }

    public void setMaxQueue(int maxQueue) {
        this.maxQueue = maxQueue;
    }

    public List<Integer> getSoliders1() {
        return soliders1;
    }

    public void setSoliders1(List<Integer> soliders1) {
        this.soliders1 = soliders1;
    }

    public List<Integer> getSoliders2() {
        return soliders2;
    }

    public void setSoliders2(List<Integer> soliders2) {
        this.soliders2 = soliders2;
    }

    public List<Integer> getSoliders3() {
        return soliders3;
    }

    public void setSoliders3(List<Integer> soliders3) {
        this.soliders3 = soliders3;
    }

    public List<Integer> getSoliders4() {
        return soliders4;
    }

    public void setSoliders4(List<Integer> soliders4) {
        this.soliders4 = soliders4;
    }

    public List<Integer> getSoliders5() {
        return soliders5;
    }

    public void setSoliders5(List<Integer> soliders5) {
        this.soliders5 = soliders5;
    }
    
    public List<Integer> getItems() {
        return items;
    }

    public void setItems(List<Integer> items) {
        this.items = items;
    }

    public int getEndTime() {
        return endTime;
    }

    public void setEndTime(int endTime) {
        this.endTime = endTime;
    }

    public int getClickCount() {
        return clickCount;
    }

    public void setClickCount(int clickCount) {
        this.clickCount = clickCount;
    }

    public List<Integer> getUsedItems() {
        return usedItems;
    }

    public void setUsedItems(List<Integer> usedItems) {
        this.usedItems = usedItems;
    }

    public int getAutoState() {
        return autoState;
    }

    public void setAutoState(int autoState) {
        if (autoState == 1 && this.autoState == 0) {
            this.clickTimes = Time.nowInt();
        }
        if (autoState == 0 && this.autoState == 1) {
            this.totalTime = this.totalTime + (Time.nowInt() - this.clickTimes);
        }
        this.autoState = autoState;
    }

    public int getTotalTime() {
        return totalTime;
    }

    public void setTotalTime(int totalTime) {
        this.totalTime = totalTime;
    }

    public int getClickTimes() {
        return clickTimes;
    }

    public void setClickTimes(int clickTimes) {
        this.clickTimes = clickTimes;
    }

    public void fillDate(RPCAutomaticKillMonster.Request request) {
        this.minLevel = request.minLevel;
        this.maxlevel = request.maxlevel;
        this.maxQueue = request.maxQueue;
        this.soliders1 = request.soliders1;
        this.soliders2 = request.soliders2;
        this.soliders3 = request.soliders3;
        this.soliders4 = request.soliders4;
        this.soliders5 = request.soliders5;
        this.fighterIds = request.fighterIds;
        this.items = request.items;
        if (request.timeLimit != null) {
            this.timeLimitInMinute = request.timeLimit;
        }
    }

    public ViewAutomaticKillMonster creatView() {
        ViewAutomaticKillMonster view = new ViewAutomaticKillMonster();
        view.minLevel = this.minLevel;
        view.maxlevel = this.maxlevel;
        view.maxQueue = this.maxQueue;
        view.soliders1 = this.soliders1;
        view.soliders2 = this.soliders2;
        view.soliders3 = this.soliders3;
        view.soliders4 = this.soliders4;
        view.soliders5 = this.soliders5;
        view.fighterIds = this.fighterIds;
        view.items = this.items;
        view.autoState = this.autoState;
        view.timeLimit = this.timeLimitInMinute;
        return view;
    }

    public int getTimeLimitInMinute() {
        return timeLimitInMinute;
    }

    public void setTimeLimitInMinute(int timeLimitInMinute) {
        this.timeLimitInMinute = timeLimitInMinute;
    }
}

