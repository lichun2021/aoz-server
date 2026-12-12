package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAutomaticKMLog extends MessageBase {

    @MessageField(name = "auto")
    
    public int autoState; 
    
    @MessageField(name = "time")

    public int time;
    
    @MessageField(name = "m_lv")
    
    public int monsterLv;
}
