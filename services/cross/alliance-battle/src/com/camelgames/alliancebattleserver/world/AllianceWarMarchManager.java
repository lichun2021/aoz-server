package com.camelgames.alliancebattleserver.world;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.alliancebattleserver.bean.TroopInfo;
import com.camelgames.alliancebattleserver.schedule.batch.BatchSyncAddMarchEvent;
import com.camelgames.alliancebattleserver.service.ViewService;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.ServerEnums.MarchTimeType;

public class AllianceWarMarchManager extends WorldEntityProcessor<AllianceWarMarch> {
    public static AllianceWarMarchManager instance = new AllianceWarMarchManager();

    ConcurrentHashMap<Long, AllianceWarMarch> marchingTroopMap = new ConcurrentHashMap<Long, AllianceWarMarch>();

    @Override
    protected AllianceWarMarch get(long id) {
        return marchingTroopMap.get(id);
    }

    @Override
    protected void add(AllianceWarMarch troop) {
        marchingTroopMap.put(troop.getId(), troop);
        syncTroopMessage(troop);
    }

    private void syncTroopMessage(AllianceWarMarch march) {
        if (march.isDeleted()) {
            WorldMessageManager.instance.sendUpdateData(ViewService.instance.createRemoveMarchData(march), march.getWarId());
        } else if (march.isCreated()) {
            if (march.getMarchType() != MarchType.goHome) {
                BatchSyncAddMarchEvent.delaySync(march.getWarId(), ViewService.instance.createAddMarchMessage(march));
//                WorldMessageManager.instance.sendUpdateData(ViewService.instance.createAddMarchMessage(march), march.getWarId());
            }
        } else if (march.isUpdated()) {
            if (march.isSpeedUp()) {
                WorldMessageManager.instance.sendUpdateData(ViewService.instance.createSpeedUpMarchMessage(march), march.getWarId());
            } else {
                BatchSyncAddMarchEvent.delaySync(march.getWarId(), ViewService.instance.createUpdateMarchMessage(march));
//                WorldMessageManager.instance.sendUpdateData(ViewService.instance.createUpdateMarchMessage(march), march.getWarId());
            }
        }
    }

    @Override
    protected void update(AllianceWarMarch troop) {
        troop.getSource().copyFrom(troop);
        if (troop.isNeedSync()) {
            syncTroopMessage(troop);
        }
    }

    @Override
    protected void delete(AllianceWarMarch troop) {
        marchingTroopMap.remove(troop.getId());
        syncTroopMessage(troop);
    }

    private AllianceWarMarch getMarchingTroop(long id, boolean readOnly) {
        AllianceWarMarch troop = WorldEntityManager.instance.getEntity(AllianceWarMarch.class, id);
        if (troop == null) {
            return null;
        }
        return troop.begin(readOnly);
    }

    public void refreshTroop(TroopInfo troop) {
        AllianceWarMarch marchingTroop = getMarchingTroop(troop.getUserId(), false);
        marchingTroop.setFrom(troop.getFromNodeId());
        marchingTroop.setTo(troop.getToNodeId());
        List<Integer> formation = troop.createTroopFormation();
        marchingTroop.setFormationData(formation);
        marchingTroop.setMarchTime(troop.getMarchTime());
        marchingTroop.setMarchType(troop.getMarchType());
        marchingTroop.update();

    }

    public AllianceWarMarch getWriteTroop(long id) {
        return getMarchingTroop(id, false);
    }

}
