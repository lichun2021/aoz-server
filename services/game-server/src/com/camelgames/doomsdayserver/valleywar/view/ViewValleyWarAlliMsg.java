package com.camelgames.doomsdayserver.valleywar.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewValleyWarAlliMsg extends MessageBase {
    
    @MessageField(name = "id")
    public Long id;
    
    @MessageField(name = "s_name")
    public String shortName;
    
    @MessageField(name = "name")
    public String name;
    
    @MessageField(name = "flag")
    public String flag;
    
    @MessageField(name = "customFlag")
    public Long customFlag;
    
    @MessageField(name = "c_f_e")
    public int customFlagEffect;

    @MessageField(name = "server_id")
    public Integer serverId;
    
    @MessageField(name = "power")
    public Long power;

    @MessageField(name = "mc")
    public Integer memberCount;

    @MessageField(name = "a_score")
    public Integer attScore;
    
    @MessageField(name = "d_score")
    public Integer defScore;
    
    @MessageField(name = "t_score")
    public Integer totalScore;

    @MessageField(name = "war_id")
    public Long warId;

    @MessageField(name = "mn")
    public Integer memberNumeber;
    
    @MessageField(name = "a_m_c")
    public Integer attMemberCount;
    
    @MessageField(name = "a_l_c")
    public Integer attLostCount;
  
}
