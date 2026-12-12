package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomWar;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomWarService;
import com.camelgames.doomsdayserver.world.WorldStage;
import com.camelgames.doomsdayserver.world.WorldStageManager;

public class CreateFirstKingdomWarEvent extends ScheduleEvent {

    @Override
    public void exec() {
        try {
            KingdomWar war = KingdomWarService.instance.getWar();
            WorldStage worldStage = WorldStageManager.getInstance().getStageRead();
            if (war == null && worldStage.getStageLevel() == 3) {
                KingdomWarService.instance.createFirstKingdomWar();
            }
        } catch (Throwable e) {
            LoggerService.error(this.getId() + " error", e);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
