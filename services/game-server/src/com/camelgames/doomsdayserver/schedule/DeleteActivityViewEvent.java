package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.tools.Time;

public class DeleteActivityViewEvent extends ScheduleEvent {

    private long userId;
    private long activityId;

    public DeleteActivityViewEvent(long userId, long activityId, long finishTime) {
        super(finishTime - Time.nowLong());
        this.userId = userId;
        this.activityId = activityId;
    }

    @Override
    public void exec() {
        CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, activityId);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_user" + userId + "_act" + activityId;
    }

}
