package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAllianceRelationRequest extends MessageBase {

    @MessageField(name = "id")
    public Long id;

    @MessageField(name = "send")
    public ViewAlliance sender;

    @MessageField(name = "recv")
    public ViewAlliance receiver;

    @MessageField(name = "atime")
    public Integer applyTime;

    @MessageField(name = "relation")
    public Integer relation;

}
