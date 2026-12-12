package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailActivityBoss extends MessageBase {
    @MessageField(name = "pbid")
    public long playBackId;
    
    @MessageField(name = "atkv")
    public Boolean atkVictory;
    
    @MessageField(name = "loc")
    public ViewMailBattleLocation location;
    
    @MessageField(name = "n_alp")
    public int attLosePower; // 损失战斗力

    @MessageField(name = "n_alo")
    public int attDeathSolider; // 损失

    @MessageField(name = "n_ai")
    public int attWoundedSolider;// 受伤

    @MessageField(name = "n_ki")
    public int attKillSolider;// 复活

    @MessageField(name = "n_als")
    public int attSurvivalSolider; // 剩余士兵

    @MessageField(name = "n_atp")
    public int attTotalPower; // 战斗力
    
    @MessageField(name = "gid")
    public int gid;
    
    @MessageField(name = "m_lvl")
    public int monsterLevel;

    @MessageField(name="l_hp")
    public int leftHp;
    
    @MessageField(name="t_hp")
    public int totalHp;
    
    @MessageField(name="dps")
    public int dps;
    

}
