package com.camelgames.doomsdayserver.giveflower.schedule;

import com.camelgames.doomsdayserver.battlechat.BattleChatService;
import com.camelgames.doomsdayserver.battlechat.BattleChatType;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

import java.util.List;
import java.util.Set;

public class GiveFlowerSyncChatEvent extends ScheduleEvent {

    private long activityId;
    private int groupId;
    private boolean finished;

    public GiveFlowerSyncChatEvent(long activityId, int groupId, long delayTime, boolean finished) {
        super(delayTime);
        this.activityId = activityId;
        this.groupId = groupId;
        this.finished = finished;
    }

    @Override
    public void exec() {
        List<Long> members = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        if (finished) {
            for (long userId : members) {
                Set<Integer> battleChatTypes = Sets.newHashSet(BattleChatService.instance.getBattleChatWarTypes(userId));
                battleChatTypes.remove(BattleChatType.GiveFlower.id());
                CommonResponse.getUpdate(userId).battleChatTypes = Lists.newArrayList(battleChatTypes);
            }
        } else {
            for (long userId : members) {
                CommonResponse.getUpdate(userId).battleChatTypes = BattleChatService.instance.getBattleChatWarTypes(userId);
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.activityId + "_" + this.groupId + "_" + (finished ? "end" : "start");
    }

    public static void submitEvent(long activityId, int groupId, long time, boolean finished) {
        GiveFlowerSyncChatEvent event = new GiveFlowerSyncChatEvent(activityId, groupId, time, finished);
        if (ScheduleEventManager.instance.hasFuture(event.getId()))
            return;
        ScheduleEventManager.instance.submit(event);
    }
}
