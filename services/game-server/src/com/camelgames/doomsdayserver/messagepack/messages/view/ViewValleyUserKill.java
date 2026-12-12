package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewValleyUserKill extends MessageBase {

    @MessageField(name = "user")
    public ViewUserSimple userInfo;
    
    @MessageField(name = "c_s")
    public long currentSolider;
    
    @MessageField(name = "m_s")
    public long maxSolider;
    
    @MessageField(name = "a_n")
    public boolean attackNode;

}
