package com.camelgames.survialwarserver.service;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.view.ViewReinforceTroop;
import com.camelgames.survialwarserver.GameStorageManager;
import com.camelgames.survialwarserver.bean.SurvivalWarNodeBase;
import com.camelgames.survialwarserver.bean.SurvivalWarTroop;
import com.camelgames.survialwarserver.service.battle.SurvivalBattleResult;
import com.camelgames.survialwarserver.world.SurvivalMapNode;

public class SurvivalNodeService {

    public static SurvivalNodeService instance;

    protected GameStorageManager storageManager;

    public SurvivalNodeService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createBaseNode(SurvivalWarNodeBase node) {
        this.storageManager.create(node);
    }

    public void updateBaseNode(SurvivalWarNodeBase node) {
        this.storageManager.update(node);
    }

    public List<SurvivalWarNodeBase> findBaseNodes(long warId) {
        return this.storageManager.query(SurvivalWarNodeBase.class, warId);
    }

    public SurvivalWarNodeBase findBaseNode(long warId, long nodeId) {
        List<SurvivalWarNodeBase> list = this.findBaseNodes(warId);
        for (SurvivalWarNodeBase l : list) {
            if (l.getNodeId() == nodeId) {
                return l;
            }
        }
        return null;
    }
    
    public void updateSurvialNode(SurvivalMapNode node, SurvivalBattleResult battleResult) {
    	SurvivalWarNodeBase info = this.findBaseNode(node.getWarId(), node.getId());
    	info.setAllianceId(node.getAllianceId());
    	this.updateBaseNode(info);
    	if(battleResult != null) {
    		SurvivalWarFlagService.instance.updateFirstScore(battleResult, info);
    	}
        node.needSync();
        node.update();
    }


    public List<ViewReinforceTroop> getReinforceTroops(long userId) {
        List<SurvivalWarTroop> reinforceTroops = SurvivalTroopService.instance.getReinforceTroops(userId);
        return SurvivalViewService.instance.createAllReinforceToopMessage(reinforceTroops);
    }
}
