package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomWarService;

public class KingdomMemberAppointmentCheckEvent extends ScheduleEvent {

    public KingdomMemberAppointmentCheckEvent() {
        super(0);
    }

    @Override
    public void exec() {
        try {
            KingdomService.instance.autoSetKingdomMember();
            KingdomWarService.instance.checkExpeditionWar();
            KingdomService.instance.checkExpeditionWar();
            LoggerService.debug("KingdomMemberAppointmentCheckEvent success");
        } catch (Throwable e) {
            LoggerService.error("KingdomMemberAppointmentCheckEvent error", e);
        }
    }
}
