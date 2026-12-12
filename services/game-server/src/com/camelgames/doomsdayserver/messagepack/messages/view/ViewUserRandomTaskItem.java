package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewUserRandomTaskItem extends MessageBase {
    @MessageField(name = "id")
    public long id;
    
    @MessageField(name = "tid")
    public int taskId;
    
    @MessageField(name = "fv")
    public int finishedValue;
    
    @MessageField(name = "s")
    public int status;

}

