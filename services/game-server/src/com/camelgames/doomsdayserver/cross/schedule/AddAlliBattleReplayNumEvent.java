package com.camelgames.doomsdayserver.cross.schedule;

import com.camelgames.doomsdayserver.cross.AlliBattleDBToolManager;
import com.camelgames.doomsdayserver.cross.AlliBattleLiveManager;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;

public class AddAlliBattleReplayNumEvent extends ScheduleEvent {

    private long userId;
    private long warId;

    public AddAlliBattleReplayNumEvent(long userId, long warId) {
        super(0);
        this.warId = warId;
    }

    @Override
    public void exec() {
        AlliBattle war = AlliBattleDBToolManager.instance.findAlliBattle(warId);
        if (war == null)
            return;
        war.addReplayNum();
        AlliBattleDBToolManager.instance.updateAlliBattle(war);
        AlliBattleLiveManager.instance.updateReplayNum(war.getId(), war.getReplayNum());
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + userId;
    }

}
