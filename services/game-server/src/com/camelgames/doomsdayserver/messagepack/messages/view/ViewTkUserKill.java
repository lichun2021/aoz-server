package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewTkUserKill extends MessageBase {

    @MessageField(name = "user",comments = "用户信息")
    public ViewUserSimple userInfo;
    
    @MessageField(name = "c_s",comments = "当前部队数")
    public long currentSolider;


    
    @MessageField(name = "m_s",comments = "最大部队数")
    public long maxSolider;
    
    @MessageField(name = "a_n")
    public boolean attackNode;

}
