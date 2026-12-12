package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewSingleChat extends MessageBase {
    
    @MessageField(name = "b_n")
    public Boolean isNew;
    
    @MessageField(name = "rec")
    public ViewUserSimple reciever;
    
    @MessageField(name = "emoji")
    public Integer emoji;
}
