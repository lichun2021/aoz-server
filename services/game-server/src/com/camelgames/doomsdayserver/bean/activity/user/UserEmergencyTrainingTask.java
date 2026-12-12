package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.doomsdayserver.GameEnums.TaskStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEmergencyTrainingTask;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@CacheAnnotation(prefix = "u_e_t_a_task")
public class UserEmergencyTrainingTask extends UserActivityBasic {

    private static final long serialVersionUID = 4294105117242974506L;

    private static final String EntryTableName = "user_et_task";

    // 已使用的次数
    private int freeCountUsed;
    private int buyCountUsed;
    // 购买的次数
    private int buyCount;
    // 每日刷新购买次数
    private long dailyRefreshTime;
    // 刷新的次数
    private int refreshCount;
    // 任务列表的刷新时间
    private long refreshTime;
    // 活动任务数据
    private List<Integer> taskIdList;
    // 任务状态(-1:已过期 0:未领取 1:已领取 2:已完成)
    private List<Integer> stateList;
    // 必出的任务(用于刷新时的区分任务类型)
    private List<Integer> typeList;
    // 任务进度
    private List<Integer> countList;
    // 接受任务的时间
    private List<Long> acceptTimeList;
    // 统计已经完成的任务(用于限制刷新)
    private Map<Integer, Integer> historyTaskIdMap;

    public UserEmergencyTrainingTask() {
        super();
    }

    public UserEmergencyTrainingTask(long userId, long activityId) {
        this.userId = userId;
        this.activityId = activityId;
        this.enterTime = Time.nowLong();
        this.taskIdList = Lists.newArrayList();
        this.stateList = Lists.newArrayList();
        this.typeList = Lists.newArrayList();
        this.countList = Lists.newArrayList();
        this.acceptTimeList = Lists.newArrayList();
        this.historyTaskIdMap = Maps.newHashMap();
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] {
                "free_count_used", "buy_count_used", "buy_count", "daily_refresh_time", "refresh_count", "refresh_time",
                "ids", "states", "types", "counts", "accept", "history"
        };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] {
                freeCountUsed, buyCountUsed, buyCount, dailyRefreshTime, refreshCount, refreshTime,
                GameUtility.convertListToString(taskIdList), GameUtility.convertListToString(stateList),
                GameUtility.convertListToString(typeList), GameUtility.convertListToString(countList),
                GameUtility.convertListToString(acceptTimeList), GameUtility.convertIntMapToStr(historyTaskIdMap)
        };
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.freeCountUsed = rs.getInt("free_count_used");
        this.buyCountUsed = rs.getInt("buy_count_used");
        this.buyCount = rs.getInt("buy_count");
        this.dailyRefreshTime = rs.getLong("daily_refresh_time");
        this.refreshCount = rs.getInt("refresh_count");
        this.refreshTime = rs.getLong("refresh_time");
        this.taskIdList = GameUtility.convertStringToList(rs.getString("ids"), Integer.TYPE);
        this.stateList = GameUtility.convertStringToList(rs.getString("states"), Integer.TYPE);
        this.typeList = GameUtility.convertStringToList(rs.getString("types"), Integer.TYPE);
        this.countList = GameUtility.convertStringToList(rs.getString("counts"), Integer.TYPE);
        this.acceptTimeList = GameUtility.convertStringToList(rs.getString("accept"), Long.TYPE);
        this.historyTaskIdMap = GameUtility.convertListStringToMap(rs.getString("history"));
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public void clear() {
        getTaskIdList().clear();
        getTypeList().clear();
        getStateList().clear();
        getCountList().clear();
        getAcceptTimeList().clear();
    }

    public void reset(long now) {
        clear();
        if (now > 0L) {
            this.refreshTime = now;
        }
        this.refreshCount += 1;
    }

    public void add(ViewEmergencyTrainingTask viewTask) {
        this.taskIdList.add(viewTask.id.intValue());
        this.stateList.add(viewTask.state.intValue());
        this.typeList.add(viewTask.mustTaskId.intValue());
        this.acceptTimeList.add(viewTask.acceptTime);
        this.countList.add(viewTask.count.intValue());
    }

    public void update(int index, ViewEmergencyTrainingTask viewTask) {
        if (index < 0) {
            LoggerService.error("user {} update et task error, taskIndex={}, task conf={}", userId, index, viewTask.toString());
        }
        this.taskIdList.set(index, viewTask.id);
        this.stateList.set(index, viewTask.isOld ? viewTask.state : TaskStatus.unActive.id());
        this.typeList.set(index, viewTask.mustTaskId);
        this.acceptTimeList.set(index, 0L);
        this.countList.set(index, viewTask.isOld ? viewTask.count : 0);
    }

    public void changeState(int taskId, TaskStatus state) {
        if (!state.equals(getState(taskId))) {
            int index = getTaskIdList().indexOf(taskId);
            getStateList().set(index, state.id());
            if (TaskStatus.active.equals(state)) {
                getAcceptTimeList().set(index, Time.nowLong());
            }
        }
    }

    public TaskStatus getState(int taskId) {
        int index = getTaskIdList().indexOf(taskId);
        if (index > -1 && index < getStateList().size()) {
            return TaskStatus.get(getStateList().get(index));
        }
        return TaskStatus.unknown;
    }

    public boolean isState(int taskId, TaskStatus state) {
        return state.equals(getState(taskId));
    }

    public Integer getActiveTask() {
        return hasState(TaskStatus.active);
    }

    public Integer hasState(TaskStatus status) {
        int index = getStateList().indexOf(status.id());
        return index >= 0 ? getTaskIdList().get(index) : index;
    }

    public boolean isMust(int taskId) {
        return getType(taskId) > 0;
    }

    public Integer getType(int taskId) {
        int index = getTaskIdList().indexOf(taskId);
        if (index > -1 && index < getTypeList().size()) {
            return getTypeList().get(index);
        }
        return 0;
    }

    public Integer getCount(int taskId) {
        int index = getTaskIdList().indexOf(taskId);
        if (index > -1 && index < getCountList().size()) {
            return getCountList().get(index);
        }
        return 0;
    }

    public Long getRemainingTime(int taskId, int timeLimit) {
        if (timeLimit <= 0) {
            // 不限时
            return -1L;
        }
        int index = getTaskIdList().indexOf(taskId);
        if (index > -1 && index < getAcceptTimeList().size() && isState(taskId, TaskStatus.active)) {
            return (getAcceptTimeList().get(index) + timeLimit * Time.Second - Time.nowLong()) / Time.Second;
        }
        return 0L;
    }

    public Long getAcceptTime(int taskId) {
        int index = getTaskIdList().indexOf(taskId);
        if (index > -1 && index < getAcceptTimeList().size()) {
            return getAcceptTimeList().get(index);
        }
        return 0L;
    }

    public void setAcceptTime(int taskId, long time) {
        int index = getTaskIdList().indexOf(taskId);
        if (index >= 0) {
            getAcceptTimeList().set(index, time);
        }
    }

    public void addCount(int taskId, int addCount) {
        int index = getTaskIdList().indexOf(taskId);
        Integer oldCount = getCount(taskId);
        getCountList().set(index, oldCount + addCount);
    }

    public boolean isExpired(int delay) {
        return getExpire(delay) <= 0 || getTaskIdList().isEmpty();
    }

    public int getFreeCountUsed() {
        return freeCountUsed;
    }

    public void setFreeCountUsed(int freeCountUsed) {
        this.freeCountUsed = freeCountUsed;
    }

    public int getBuyCountUsed() {
        return buyCountUsed;
    }

    public void setBuyCountUsed(int buyCountUsed) {
        this.buyCountUsed = buyCountUsed;
    }

    public int getBuyCount() {
        return buyCount;
    }

    public void setBuyCount(int buyCount) {
        this.buyCount = buyCount;
    }

    public long getDailyRefreshTime() {
        return dailyRefreshTime;
    }

    public void setDailyRefreshTime(long dailyRefreshTime) {
        this.dailyRefreshTime = dailyRefreshTime;
    }

    public int getRefreshCount() {
        return refreshCount;
    }

    public void setRefreshCount(int refreshCount) {
        this.refreshCount = refreshCount;
    }

    public int getExpire(int delay) {
        return Math.max(0, (int) ((refreshTime + delay * Time.Second - Time.nowLong()) / Time.Second));
    }

    public long getRefreshTime() {
        return refreshTime;
    }

    public void setRefreshTime(long refreshTime) {
        this.refreshTime = refreshTime;
    }

    public List<Integer> getTaskIdList() {
        return taskIdList;
    }

    public void setTaskIdList(List<Integer> taskIdList) {
        this.taskIdList = taskIdList;
    }

    public List<Integer> getStateList() {
        return stateList;
    }

    public void setStateList(List<Integer> stateList) {
        this.stateList = stateList;
    }

    public List<Integer> getTypeList() {
        return typeList;
    }

    public void setTypeList(List<Integer> typeList) {
        this.typeList = typeList;
    }

    public List<Integer> getCountList() {
        return countList;
    }

    public void setCountList(List<Integer> countList) {
        this.countList = countList;
    }

    public List<Long> getAcceptTimeList() {
        return acceptTimeList;
    }

    public void setAcceptTimeList(List<Long> acceptTimeList) {
        this.acceptTimeList = acceptTimeList;
    }

    public int getTaskFinishCount(int taskId) {
        return historyTaskIdMap.getOrDefault(taskId, 0);
    }

    public Map<Integer, Integer> getHistoryTaskIdMap() {
        return historyTaskIdMap;
    }

    public void setHistoryTaskIdMap(Map<Integer, Integer> historyTaskIdMap) {
        this.historyTaskIdMap = historyTaskIdMap;
    }

    public void addHistory(int taskId) {
        Integer count = this.historyTaskIdMap.getOrDefault(taskId, 0) + 1;
        this.historyTaskIdMap.put(taskId, count);
    }
}
