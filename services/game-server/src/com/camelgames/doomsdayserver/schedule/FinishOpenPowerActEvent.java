package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;

public class FinishOpenPowerActEvent extends ScheduleEvent {

    private long activityId;

    public FinishOpenPowerActEvent(long activityId, long finishTime) {
        super(finishTime - Time.nowLong());
        this.activityId = activityId;
    }

    @Override
    public void exec() {
        List<Long> userIds = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : userIds) {
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, activityId);
            CommonResponse.getUpdate(userId).actTips = ActivityTipService.getTips(userId);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + activityId;
    }

}
