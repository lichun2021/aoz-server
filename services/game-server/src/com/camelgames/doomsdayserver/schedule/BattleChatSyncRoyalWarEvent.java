package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.battlechat.BattleChatService;
import com.camelgames.doomsdayserver.battlechat.BattleChatType;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

import java.util.List;
import java.util.Set;

public class BattleChatSyncRoyalWarEvent extends ScheduleEvent {

    private long warId;
    private boolean finishWar;

    public BattleChatSyncRoyalWarEvent(long delay, long warId, boolean finishWar) {
        super(delay);
        this.warId = warId;
        this.finishWar = finishWar;
    }

    @Override
    public void exec() {
        List<Long> members = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        if (finishWar) {
            for (long userId : members) {
                Set<Integer> battleChatTypes = Sets.newHashSet(BattleChatService.instance.getBattleChatWarTypes(userId));
                battleChatTypes.remove(BattleChatType.RoyalWar.id());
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
        return this.getClass().getSimpleName() + "_" + this.warId + "_" + (finishWar ? "end" : "start");
    }

    public static void submitEvent(long time, long warId, boolean finishWar) {
        BattleChatSyncRoyalWarEvent event = new BattleChatSyncRoyalWarEvent(time, warId, finishWar);
        if (ScheduleEventManager.instance.hasFuture(event.getId()))
            return;
        ScheduleEventManager.instance.submit(event);
    }
}
