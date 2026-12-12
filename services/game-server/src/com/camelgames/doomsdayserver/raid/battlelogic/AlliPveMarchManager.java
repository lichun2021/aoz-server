package com.camelgames.doomsdayserver.raid.battlelogic;

import java.util.List;

import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMarch;
import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMarchManager;
import com.camelgames.doomsdayserver.raid.BattleFieldViewService;
import com.camelgames.doomsdayserver.world.WorldAlliPveWatcherManager;
import com.camelgames.doomsdayserver.world.WorldEntityManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;

public class AlliPveMarchManager extends BattleFieldMarchManager<BattleFieldMarch> {

    public AlliPveMarchManager(WorldEntityManager worldEntityManager) {
        super(worldEntityManager);
        // TODO Auto-generated constructor stub
    }

    @Override
    protected void onUpdate(BattleFieldMarch march) {
        List<Long> allPlayers = WorldAlliPveWatcherManager.getInstance().getWatchersInWar(march.getWarId());
        WorldMessageManager.instance.send(allPlayers, BattleFieldViewService.instance.createUpdateMarchMessage(march));
    }

    @Override
    protected void onAdd(BattleFieldMarch march) {
        List<Long> allPlayers = WorldAlliPveWatcherManager.getInstance().getWatchersInWar(march.getWarId());
        WorldMessageManager.instance.send(allPlayers, BattleFieldViewService.instance.createAddMarchMessage(march));
    }

    @Override
    protected void onDelete(BattleFieldMarch march) {
        List<Long> allPlayers = WorldAlliPveWatcherManager.getInstance().getWatchersInWar(march.getWarId());
        WorldMessageManager.instance.send(allPlayers, BattleFieldViewService.instance.createRemoveMarchData(march));
    }
}
