package com.camelgames.doomsdayserver.battlefield;

import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.BattleType;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.battlefield.bean.BattleUnit;
import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMapNode;
import com.camelgames.doomsdayserver.battlefield.world.BattlefieldNodeBattle;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;

public interface BattleLogicInterface {
    public BattleUnit startMarch(BattleUnit troopUnit, long fromNodeId, long targetNodeId, MarchType marchType);

    public void arriveNode(BattleUnit troopUnit);

    public BattlefieldNodeBattle startBattle(BattleFieldMapNode node, BattleType battleType);

    public void joinBattle(BattleFieldMapNode node, BattleUnit troopUnit);

    public void withdraw(BattleUnit troopUnit);

    public void speedUpTroop(BattleUnit troopUnit, long timeLeft, long marchTime);

    public List<BattleTroopData> getArmyDataList(BattleFieldMapNode mapNode);

    void joinBattle(BattleFieldMapNode node, List<? extends BattleUnit> troopList);

    void goHome(long userId, long battleUnitId);

}
