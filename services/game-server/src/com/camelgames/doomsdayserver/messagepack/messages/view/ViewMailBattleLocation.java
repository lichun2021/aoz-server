package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailBattleLocation extends MessageBase {

    @MessageField(name = "sid")
    public Integer serverId;

    @MessageField(name = "l_x")
    public Integer x;

    @MessageField(name = "l_y")
    public Integer y;

    @MessageField(name = "l_uid")
    public Long belongUser;

    @MessageField(name = "l_gid")
    public Integer gid;

    @MessageField(name = "l_lvl")
    public Integer level;

    @MessageField(name = "c_hp")
    public Integer curHp;

    @MessageField(name = "m_hp")
    public Integer maxHp;

    @MessageField(name = "b_t")
    public Integer burnTime;

    @MessageField(name = "a_id")
    public Long allianceId;

    @MessageField(name = "a_flag")
    public String allianceFlag;

    @MessageField(name = "s_name")
    public String allianceShortName;

    @MessageField(name = "res")
    public String res;

    @MessageField(name = "r_c")
    public Integer refugeeLoss;

    @MessageField(name = "r_l")
    public boolean refugeeLossLimit;

    @MessageField(name = "r_max")
    public int refugeeCapacity;

    @MessageField(name = "r_r")
    public int refugeeRemain;

}
