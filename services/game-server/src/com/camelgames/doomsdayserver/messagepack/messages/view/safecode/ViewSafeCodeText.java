package com.camelgames.doomsdayserver.messagepack.messages.view.safecode;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewSafeCodeText extends MessageBase {

    @MessageField(name = "scid")
    public Integer safeCodeId;

    @MessageField(name = "scs")
    public String safeCodeStr;

}
