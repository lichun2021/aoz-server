package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.AllianceBattle;
import com.camelgames.doomsdayserver.world.AllianceBattleManager;

public class ForceRemoveAllianceBattle extends ScheduleEvent {
    private long troopId;
    private long allianceId;

    public ForceRemoveAllianceBattle(long allianceId, long troopId) {
        this.allianceId = allianceId;
        this.troopId = troopId;
        LoggerService.debug("create force delete allianceBattle alliance:{},troop:{}", allianceId, troopId);
    }

    @Override
    public void exec() {
        AllianceBattle allianceBattle = AllianceBattleManager.getInstance().getAllianceBattle(allianceId);
        if (allianceBattle == null) {
            return;
        }
        allianceBattle.getSelfAttackingTroops().remove(troopId);
        allianceBattle.getSelfDefendingTroops().remove(troopId);
        allianceBattle.getEnemyAttackingTroops().remove(troopId);
        allianceBattle.getEnemyDefendingTroops().remove(troopId);
        allianceBattle.update();
        LoggerService.debug("ForceRemoveAllianceBattle force remove!alliance={}, troopId={}", allianceId, troopId);
    }

    @Override
    public String getId() {
        return this.getClass() + "_" + allianceId + "_" + troopId;
    }
}
