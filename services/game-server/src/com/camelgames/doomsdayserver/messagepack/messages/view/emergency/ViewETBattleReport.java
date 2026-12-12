package com.camelgames.doomsdayserver.messagepack.messages.view.emergency;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewETBattleReport extends MessageBase {

    @MessageField(name = "w", comments = "玩家是否赢了")
    public boolean isWin;
    @MessageField(name = "s_p", comments = "部队战力")
    public long soldierPower;
    @MessageField(name = "s_n", comments = "部队存活单位")
    public long soldierPop;
    @MessageField(name = "l_p", comments = "损失战力")
    public long losePower;
    @MessageField(name = "k_e", comments = "消灭敌军单位")
    public long killEnemyPop;
    @MessageField(name = "w_n", comments = "受伤单位")
    public long woundedPop;
    @MessageField(name = "v", comments = "录像回放ID")
    public long playBackId;

}
