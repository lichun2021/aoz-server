package com.camelgames.doomsdayserver.schedule;

import java.util.Set;

import com.camelgames.doomsdayserver.battlechat.BattleChatService;
import com.camelgames.doomsdayserver.battlechat.BattleChatType;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

public class BattleChatSyncAlliBattleEvent extends ScheduleEvent {

    private long warId;
    private long allianceId;
    private boolean finishWar;

    public BattleChatSyncAlliBattleEvent(long warId, long allianceId, long delayTime, boolean finishWar) {
        super(delayTime);
        this.warId = warId;
        this.allianceId = allianceId;
        this.finishWar = finishWar;
    }

    @Override
    public void exec() {
        Set<Long> members = AllianceService.instance.getAllianceMemberIdList(allianceId);
        if (finishWar) {
            for (long userId : members) {
                Set<Integer> battleChatTypes = Sets.newHashSet(BattleChatService.instance.getBattleChatWarTypes(userId));
                battleChatTypes.remove(BattleChatType.AlliBattle.id());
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
        return this.getClass().getSimpleName() + "_" + this.warId + "_" + allianceId + "_" + (finishWar ? "end" : "start");
    }

    public static void submitEvent(long warId, long allianceId, long time, boolean finishWar) {
        BattleChatSyncAlliBattleEvent event = new BattleChatSyncAlliBattleEvent(warId, allianceId, time, finishWar);
        if (ScheduleEventManager.instance.hasFuture(event.getId()))
            return;
        ScheduleEventManager.instance.submit(event);
    }

}