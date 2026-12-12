package com.camelgames.doomsdayserver.raid.battlelogic;

import java.util.List;

import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMapNode;
import com.camelgames.doomsdayserver.battlefield.world.BattlefieldNodeBattle;
import com.camelgames.doomsdayserver.battlefield.world.BattlefieldNodeBattleManager;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.raid.BattleFieldViewService;
import com.camelgames.doomsdayserver.world.WorldAlliPveWatcherManager;
import com.camelgames.doomsdayserver.world.WorldEntityManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;

public class AlliPveNodeBattleManager extends BattlefieldNodeBattleManager<BattlefieldNodeBattle> {

    public AlliPveNodeBattleManager(WorldEntityManager worldEntityManager) {
        super(worldEntityManager);
        // TODO Auto-generated constructor stub
    }

    @Override
    protected void onAdd(BattlefieldNodeBattle battle) {
        if(battle.isQuickFight()) {
            return;
        }
        long warId = BattleFieldMapNode.toWarId(battle.getNodeId());
        List<Long> allPlayers = WorldAlliPveWatcherManager.getInstance().getWatchersInWar(warId);
        List<Long> joinedUsers = battle.getCurrentJoinedUserIds();
        for (Long uid : allPlayers) {
            if (UserInfo.NPC_USER == uid) {
                continue;
            }
            WorldMessageManager.instance.send(uid, BattleFieldViewService.instance.createAlliBattleData(battle, joinedUsers.contains(uid)));
        }

    }

}
