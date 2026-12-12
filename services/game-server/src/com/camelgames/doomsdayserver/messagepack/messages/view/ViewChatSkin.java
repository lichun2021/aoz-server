package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewChatSkin extends MessageBase {

    @MessageField(name = "g")
    public int gid;

    @MessageField(name = "ul")
    public int unlock;

    @MessageField(name = "u")
    public int use;
    
    @MessageField(name = "e")
    public int expireTime;

    @MessageField(name = "h_t")
    public Boolean hasTip;

}
