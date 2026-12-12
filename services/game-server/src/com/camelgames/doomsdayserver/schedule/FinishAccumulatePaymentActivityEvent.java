package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.activity.ActivityAccumulatePaymentState;
import com.camelgames.doomsdayserver.bean.activity.user.UserAccumulatePaymentActivity;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.AccumulatePaymentActivityManager;
import com.camelgames.tools.Time;

public class FinishAccumulatePaymentActivityEvent extends ScheduleEvent {
    long activityId;
    List<Long> userIds;
    
    private static final int PROCESS_COUNT = 10;

    public FinishAccumulatePaymentActivityEvent(long activityId, List<Long> userIds, long delay) {
        super(delay);
        this.activityId = activityId;
        this.userIds = userIds;
    }

    @Override
    public String getId() {
        return String.format("%s%d", this.getClass().getName(), activityId);
    }

    @Override
    public void exec() {
    	GameStorageManager storage = GameStorageManager.getInstance();
        if (userIds == null) {
            ActivityAccumulatePaymentState state = storage.get(ActivityAccumulatePaymentState.class, activityId);
            if (state != null) {
                LoggerService.error("finish accumulate payment activity event, already has state!activity={}, startSendTime={}, finishSendTime={}",
                        state.getActivityId(), state.getStartSendMailTime(), state.getFinishSendMailTime());
                return;
            }
            state = new ActivityAccumulatePaymentState();
            state.setActivityId(activityId);
            state.setStartSendMailTime(Time.nowInt());
            state.setFinishSendMailTime(0);
            storage.create(state);
            
            String tableName = new UserAccumulatePaymentActivity().getEntryTableName();
            userIds = storage.getDbTool().getJdbcTemplate().queryForList("select user_id from " + tableName + " where activity_id=?",
                    new Object[] { activityId }, Long.class);
            LoggerService.debug("init finish accumulate payment activity event! activity id={} user count={}", activityId, userIds.size());
        }

        boolean finish = true;
        if (userIds.size() > 0) {
            int count = Math.min(PROCESS_COUNT, userIds.size());
            for (int i = 0; i < count; i++) {
                long userId = userIds.get(i);
                AccumulatePaymentActivityManager.instance.finishActivity(activityId, userId);
            }

            LoggerService.debug("batch finish accumulate payment activity event! activity id={}, count={}, finish={}", activityId, count,
                    count >= userIds.size());
            if (count < userIds.size()) {
                ScheduleEventManager.instance
                        .submit(new FinishAccumulatePaymentActivityEvent(activityId, userIds.subList(count, userIds.size()), 5 * Time.Second));
                finish = false;
            }
        }
        if (finish) {
        	ActivityAccumulatePaymentState state = storage.get(ActivityAccumulatePaymentState.class, activityId);
            if (state == null) {
                LoggerService.error("finish accumulate payment activity event, can not find state!activity={}", activityId);
            } else {
                state.setFinishSendMailTime(Time.nowInt());
                storage.update(state);
            }
        }
    }
}
