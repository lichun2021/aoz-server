package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailHospitalFull extends MessageBase {
    @MessageField(name = "wd")
    public Integer woundedToDeath;
    @MessageField(name = "md")
    public Integer massacreToDeath;
    @MessageField(name = "mg")
    public Integer massacreGid;

}