package com.camelgames.doomsdayserver.valleywar.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewValleyWarFormationHistory extends MessageBase {

    @MessageField(name = "t")
    public int time;

    @MessageField(name = "name")
    public String name;

    @MessageField(name = "type")
    public int type;

    @MessageField(name = "n_i")
    public int nodeId;

    @MessageField(name = "n_n_i")
    public int newNodeId;

    @MessageField(name = "i_b_s")
    public List<Integer> itemBuffs;
    
    @MessageField(name = "f_uid")
    public long formationUserId;
    
    @MessageField(name = "f_uname")
    public String formationUserName;
    
    @MessageField(name = "op_u")
    public ViewUserSimple opperateUser;
    
    @MessageField(name = "n_s1")
    public Integer nodeScore1;
    @MessageField(name = "n_s2")
    public Integer nodeScore2;
    
    @MessageField(name = "m_na1")
    public String memberName1;
    @MessageField(name = "m_na2")
    public String memberName2;

}
