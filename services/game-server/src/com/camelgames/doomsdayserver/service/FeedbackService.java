package com.camelgames.doomsdayserver.service;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.tools.Time;

public class FeedbackService {

    public static FeedbackService instance;

    int failCount = 0;
    long lastInvalidTime = 0;
    ScheduledExecutorService scheduleExecutor = Executors.newScheduledThreadPool(4);

    public FeedbackService() {
        instance = this;
    }

    public void processLogin(final UserInfo userInfo) {
        scheduleExecutor.submit(new ScheduleEvent() {
            @Override
            public void exec() {
                int count = FeedbackService.instance.getNewFeedbackCount(userInfo.getId());
                if (count > 0) {
                    CommonResponse.getUpdate(userInfo.getId()).feedbackCount = count;
                }
            }
        });

    }

    public int getNewFeedbackCount(long userId) {
        if (GameStorageManager.getInstance().getFeedbackDBTool() == null) {
            return 0;
        }
        if (Time.nowLong() - lastInvalidTime > 3600 * 1000) {
            lastInvalidTime = Time.nowLong();
            failCount = 0;
        }
        if (failCount < 10) {
            try {
                UserInfoExt userInfoExt = AccountExtService.instance.findById(UserInfoExt.class, userId);
                int hasNewFeedback = GameStorageManager.getInstance().getFeedbackDBTool().getJdbcTemplate().queryForInt(
                        "select count(1) from  mantis_custom_field_string_table a, mantis_bug_table b, mantis_bugnote_table c "
                                + "where field_id = 9 and value = ? and a.bug_id= b.id and b.project_id=7 and c.bug_id= b.id and c.reporter_id<>4 and c.last_modified> ? ",
                        new Object[] { userId, userInfoExt.getLastFeedbackUpdateTime() });
                if (hasNewFeedback > 0) {
                    userInfoExt.setLastFeedbackUpdateTime(Time.nowInt());
                    AccountExtService.instance.update(userInfoExt);
                }
                return hasNewFeedback;
            } catch (Exception e) {
                LoggerService.error("get feedback failed " + e.getMessage());
                failCount++;
                return 0;
            }
        } else {
            return 0;
        }
    }
}
