package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailPve extends MessageBase {

    @MessageField(name = "pbid")
    public long playBackId;

    @MessageField(name = "atkv")
    public Boolean atkVictory;

    @MessageField(name = "loc")
    public ViewMailBattleLocation location;

    // ----攻击方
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

    // ----防守方
    @MessageField(name = "n_dl")
    public int defLoss; // 损失

    @MessageField(name = "n_dls")
    public int defLeftSolider; // 剩余士兵

    @MessageField(name = "f_r")
    public List<Reward> firstKillReward;

    @MessageField(name = "e_r")
    public List<Reward> extReward;

    @MessageField(name = "v_s")
    public Boolean visitSuccess;

    @MessageField(name = "m_lvl")
    public Integer monsterLevel;

    @MessageField(name = "xp")
    public Integer xp;

    @MessageField(name = "pxp")
    public Integer petXp;
    
    @MessageField(name = "pcg")
    public Integer pveChapterGid;

    @MessageField(name = "d")
    public Long damage;

}
