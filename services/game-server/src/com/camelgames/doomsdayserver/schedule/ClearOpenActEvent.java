package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;

public class ClearOpenActEvent extends ScheduleEvent {

    private long userId;
    private long activityId;

    public ClearOpenActEvent(long userId, long activityId, long endTime) {
        super(endTime - Time.nowLong());
        this.userId = userId;
        this.activityId = activityId;
    }

    @Override
    public void exec() {
        if (WorldUserManager.getInstance().isLocalUser(userId))
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, activityId);
    }

    @Override
    public String getId() {
        return ClearOpenActEvent.class.getSimpleName() + "_" + userId + "_" + activityId;
    }

}
