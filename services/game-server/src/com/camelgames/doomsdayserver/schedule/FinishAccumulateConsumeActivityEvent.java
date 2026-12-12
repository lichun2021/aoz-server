package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.activity.ActivityAccumulateConsumeState;
import com.camelgames.doomsdayserver.bean.activity.user.UserAccumulateConsumeActivity;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.AccumulateConsumeActivityManager;
import com.camelgames.tools.Time;

public class FinishAccumulateConsumeActivityEvent extends ScheduleEvent {
    long activityId;
    List<Long> userIds;

    private static final int PROCESS_COUNT = 10;

    public FinishAccumulateConsumeActivityEvent(long activityId, List<Long> userIds, long delay) {
        super(delay);
        this.activityId = activityId;
        this.userIds = userIds;
    }

    @Override
    public String getId() {
        return String.format("%s_%d", this.getClass().getName(), activityId);
    }

    @SuppressWarnings("unchecked")
    @Override
    public void exec() {
        GameStorageManager storage = GameStorageManager.getInstance();
        if (userIds == null) {
            ActivityAccumulateConsumeState state = storage.get(ActivityAccumulateConsumeState.class, activityId);
            if (state != null) {
                LoggerService.error("finish accumulate consume activity event, already has state!activity={}, startSendTime={}, finishSendTime={}",
                        state.getActivityId(), state.getStartSendMailTime(), state.getFinishSendMailTime());
                return;
            }
            state = new ActivityAccumulateConsumeState();
            state.setActivityId(activityId);
            state.setStartSendMailTime(Time.nowInt());
            state.setFinishSendMailTime(0);
            storage.create(state);
            
            String tableName = new UserAccumulateConsumeActivity().getEntryTableName();
            userIds = storage.getDbTool().getJdbcTemplate().queryForList("select user_id from " + tableName + " where activity_id=?",
                    new Object[] { activityId }, Long.class);
            LoggerService.debug("init finish accumulate consume activity event! activity id={} user count={}", activityId, userIds.size());
        }

        boolean finish = true;
        if (userIds.size() > 0) {
            int count = Math.min(PROCESS_COUNT, userIds.size());
            for (int i = 0; i < count; i++) {
                long userId = userIds.get(i);
                AccumulateConsumeActivityManager.instance.finishActivity(activityId, userId);
            }

            LoggerService.debug("batch finish accumulate consume activity event! activity id={}, count={}, finish={}", activityId, count,
                    count >= userIds.size());
            if (count < userIds.size()) {
                ScheduleEventManager.instance
                        .submit(new FinishAccumulateConsumeActivityEvent(activityId, userIds.subList(count, userIds.size()), 5 * Time.Second));
                finish = false;
            }
        }
        if (finish) {
            ActivityAccumulateConsumeState state = storage.get(ActivityAccumulateConsumeState.class, activityId);
            if (state == null) {
                LoggerService.error("finish accumulate consume activity event, can not find state!activity={}", activityId);
            } else {
                state.setFinishSendMailTime(Time.nowInt());
                storage.update(state);
            }
        }
    }
}
