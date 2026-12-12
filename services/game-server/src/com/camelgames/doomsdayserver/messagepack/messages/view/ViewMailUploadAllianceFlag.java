package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailUploadAllianceFlag extends MessageBase {

    @MessageField(name = "c_n")
    public String chiefName;

    @MessageField(name = "s")
    public Integer status;

}
