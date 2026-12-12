package com.camelgames.alliancebattleserver.service.nodeoperator;

import com.camelgames.alliancebattleserver.bean.TroopInfo;
import com.camelgames.alliancebattleserver.world.AllianceWarMapNode;

public class TowerOperator extends NodeOperator {
    public static TowerOperator instance = new TowerOperator();

    @Override
    public void enterNode(AllianceWarMapNode node, TroopInfo troop) {
        normalEnter(node,troop);
    }


}
