package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.AllianceBuff;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuffService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceLockManager;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.tools.Time;

public class FinishAllianceBuffEvent extends ScheduleEvent {

    private long allianceId;
    private int gid;
    public FinishAllianceBuffEvent(long allianceId, int gid, long finishTime) {
        super(finishTime - Time.nowLong());
        this.allianceId = allianceId;
        this.gid = gid;
    }

    @Override
    public void exec() {
        LoggerService.debug("FinishAllianceBuffEvent begin allianceId {} gid {}", allianceId, gid);
        WorldAllianceLockManager.getInstance().lockAlliance(allianceId);
        AllianceBuff buff = AllianceBuffService.instance.findBuff(allianceId, gid);
        if (buff != null) {
            if (buff.getExpireTime() > Time.nowLong()) {
                ScheduleEventManager.instance.submit(new FinishAllianceBuffEvent(allianceId, gid, buff.getExpireTime()));
                return;
            }
            if(GlobalType.isAllianceFlagIconBox(gid)) {
                AllianceBuffService.instance.changeFlagIconBox(allianceId, gid);
            }
            AllianceBuffService.instance.delete(buff);
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceWrite(allianceId);
            if (alliance != null) {
                WorldAllianceManager.getInstance().refreshAlliance(allianceId);
                AllianceService.instance.refreshAllianceMembersEffects(allianceId);
            }
        }
        LoggerService.debug("FinishAllianceBuffEvent end allianceId {} gid {}", allianceId, gid);
    }

    @Override
    public String getId() {
        return FinishAllianceBuffEvent.class.getSimpleName() + "_" + allianceId + "_" + gid;
    }

}
