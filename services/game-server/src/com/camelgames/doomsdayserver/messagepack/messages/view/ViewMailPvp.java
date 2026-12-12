package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailPvp extends MessageBase {

    @MessageField(name = "pbid")
    public Long playBackId;

    @MessageField(name = "loc")
    public ViewMailBattleLocation location;

    @MessageField(name = "atkv")
    public Boolean atkVictory;

    @MessageField(name = "tres")
    public List<Integer> totalRes;

    @MessageField(name = "atks")
    public List<ViewMailBattleUser> attackers;

    @MessageField(name = "defs")
    public List<ViewMailBattleUser> defenders;

    @MessageField(name = "qf")
    public Boolean quickFight;

    @MessageField(name = "anid")
    public Integer alliBattleNodeId;

    @MessageField(name = "gxp")
    public Integer guardianXp;

    @MessageField(name = "gt")
    public Integer guardianType;

    @MessageField(name = "sos")
    public Boolean sos;
    
    @MessageField(name = "pxp")
    public Integer petXp;

    @MessageField(name = "m")
    public Boolean massacre;
    
    @MessageField(name = "h_w_to_d")
    public Boolean heroWoundToDeath;

    @MessageField(name = "mc")
    public Integer massacreCount;

    @MessageField(name = "sc_id") //激战狂欢日的活动id
    public Long slaughterCarnivalId;
    
    @MessageField(name = "v1")
    public Integer v1;

    @MessageField(name = "v2")
    public Integer v2;

    @MessageField(name = "v3")
    public Integer v3;

    @MessageField(name = "v4")
    public Integer v4;

    @MessageField(name = "v5")
    public Integer v5;

    
    @MessageField(name = "v6")
    public Boolean v6;
    
//    @MessageField(name = "h_w_t_s_c")
//    public Integer heroWoundToSurvivedCount;
    
//    @MessageField(name = "h_d_t_w_c")
//    public Integer heroDeadToWoundCount;
    
    @MessageField(name = "h_w_t_d_c")
    public Integer heroWoundToDeathCount;
    
    @MessageField(name = "h_w_dtw_u")
    public List<Long> heroDeadToWoundUsers;
    
    @MessageField(name = "h_w_wts_u")
    public List<Long> heroWoundToSurvivedUsers;
    
    @MessageField(name = "zom_h_u")
    public List<Long> zombieHospitalUsers;
    
    @MessageField(name = "legend_warid")
    public Long legendWarId;
    
    @MessageField(name = "valley_wid")
    public Long valleyWarId;

    @MessageField(name = "tk_wid")
    public Long tkWarId;
    
    @MessageField(name = "r_w_id")
    public long royalWarId;
    @MessageField(name = "item_gid")
    public int itemGid;
    
    @MessageField(name = "s_w_id")
    public long survivalWarId;
    @MessageField(name = "s_n_id")
    public long survivalNodeId;
}