package com.camelgames.expeditionwarserver.service;

import com.camelgames.expeditionwarserver.GameStorageManager;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNode;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.doomsdayserver.GameEnums.BattleFieldPosition;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.NpcConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.service.battle.TroopFormation;

public class ExpeditionNpcService {

    public static ExpeditionNpcService instance;

    protected GameStorageManager storageManager;

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public ExpeditionNpcService() {
        instance = this;
    }

    public BattleTroopData getNpcTroopData(ExpeditionMapNode npcNode, NpcConf conf) {
        TroopFormation formation = new TroopFormation(UserInfo.NPC_USER, conf.getSoldiers());
        BattleTroopData troopData = new BattleTroopData();
        troopData.troopId = 0;
        troopData.userId = UserInfo.NPC_USER;
        troopData.armyId = -1;
        troopData.armySourceId = 0L;
        troopData.arriveTime = 0L;
        troopData.arriveFrame = 0;
        troopData.userView = new ViewUserSimple();
        troopData.userView.id = npcNode.getUserId();
        troopData.userView.name = conf.getGid() + "";
        troopData.userView.armySourceId = 0L;
        troopData.userView.power = WarriorConfManager.getInstance().getWarriorPower(conf.getSoldiers());
        troopData.userView.x = ExpeditionMapNode.idToX(npcNode.getId());
        troopData.userView.y = ExpeditionMapNode.idToY(npcNode.getId());
        formation.buildData(troopData, BattleFieldPosition.top);
        return troopData;
    }

}
