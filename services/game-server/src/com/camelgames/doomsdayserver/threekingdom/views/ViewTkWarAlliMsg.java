package com.camelgames.doomsdayserver.threekingdom.views;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewTkWarAlliMsg extends MessageBase {
    
    @MessageField(name = "id")
    public Long id;
    
    @MessageField(name = "s_name")
    public String shortName;
    
    @MessageField(name = "name")
    public String name;
    
    @MessageField(name = "flag")
    public String flag;

    @MessageField(name = "server_id")
    public Integer serverId;
    
    @MessageField(name = "power")
    public Long power;


    @MessageField(name = "a_score")
    public Integer attScore;
    
    @MessageField(name = "d_score")
    public Integer defScore;

    @MessageField(name = "a_m_c", comments = "成员个数")
    public Integer attMemberCount;
    
    @MessageField(name = "a_l_c")
    public Integer attLostCount;

    @MessageField(name = "r_i", comments = "联盟的index")
    public Integer alliIndex;

    @MessageField(name = "r", comments = "分值排名, 0,1,2")
    public Integer rankIndex;
  
}
