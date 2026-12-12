package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailAllianceLevelUp extends MessageBase {
    @MessageField(name = "lv")
    public Integer level;
    
    @MessageField(name = "m_m_c")
    public Integer memberMaxCount;
}
