package com.camelgames.doomsdayserver.threekingdom.views;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMail;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewTKBattleHistory extends MessageBase {

    @MessageField(name = "b_t")
    public long battleTime;

    @MessageField(name = "a_u_n")
    public String attUserName;

    @MessageField(name = "a_a_sn")
    public String attAlliShortName;
    
    @MessageField(name = "atk_a_id")
    public Long atkAllianceId;

    @MessageField(name = "a_s")
    public int attServerId;

    @MessageField(name = "d_u_n")
    public String defUserName;

    @MessageField(name = "d_a_sn")
    public String defAlliShortName;
    
    @MessageField(name = "d_a_id")
    public Long defendAllianceId;

    @MessageField(name = "d_s")
    public int defServerId;

    @MessageField(name = "k_c")
    public int killCount;

    @MessageField(name = "n_i")
    public int nodeId;

    @MessageField(name = "a_w")
    public Boolean isAttackerWin;

    @MessageField(name = "d_k_c")
    public int defkillCount;

    @MessageField(name = "i_b_s")
    public List<Integer> itemBuffs = Lists.newArrayList();

    @MessageField(name = "at_lo_power")
    public int attackerLostPower;
    @MessageField(name = "de_lo_power")
    public int defenderLostPower;
    
    @MessageField(name = "att_old_power")
    public int attackerOldPower;
    
    @MessageField(name = "att_sys_icon")
    public long attackerSystemIcon;
    @MessageField(name = "att_cus_icon")
    public long attackerCustomIcon;
    @MessageField(name = "def_sys_icon")
    public long defenderSystemIcon;
    @MessageField(name = "def_cus_icon")
    public long defenderCustomIcon;
    
    @MessageField(name = "att_uid")
    public long attUserId;
    @MessageField(name = "def_uid")
    public long defUserId;
    
    @MessageField(name = "att_ib")
    public int attkIconBox;
    @MessageField(name = "def_ib")
    public int defIconBox;
    
    @MessageField(name = "att_die")
    public Boolean attackerDie;
    
    @MessageField(name = "win_count")
    public int winCount;
    
    @MessageField(name = "vm")
    public ViewMail vm;
}
