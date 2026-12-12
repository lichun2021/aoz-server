package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.activity.common.FeedBoxActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserFeedBoxActivity;
import com.camelgames.doomsdayserver.service.activity.common.FeedBoxActivityManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class FinishFeedBoxActivityEvent extends ScheduleEvent {
    long activityId;
    FeedBoxActivityConf conf;


    public FinishFeedBoxActivityEvent(long activityId,  long delay, FeedBoxActivityConf conf) {
        super(delay);
        this.activityId = activityId;
        this.conf = conf;
    }

    @Override
    public String getId() {
        return String.format("%s_%d", this.getClass().getName(), activityId);
    }

    @SuppressWarnings("unchecked")
    @Override
    public void exec() {
        GameStorageManager storage = GameStorageManager.getInstance();
        List<Long> userIds = Lists.newArrayList();
        if(Time.nowInt() - conf.getBase().getEndTime() > Time.Week/1000)
        	return;
        userIds = storage.getDbTool().getJdbcTemplate().queryForList("select user_id from " + UserFeedBoxActivity.EntryTableName + " where activity_id=?",
                new Object[] { activityId }, Long.class);
        for(Long userId : userIds){
        	FeedBoxActivityManager.instance.finishActivity(activityId, userId, conf);
        }
        
    }
}
