package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailAlliancePackagePayment extends MessageBase {

    @MessageField(name = "s_name")
    public String allianceShortName;

    @MessageField(name = "f_name")
    public String allianceFullName;

    @MessageField(name = "p_name")
    public String packageName;
}
