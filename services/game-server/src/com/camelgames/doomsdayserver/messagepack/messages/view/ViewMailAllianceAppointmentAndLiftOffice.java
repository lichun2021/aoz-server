package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailAllianceAppointmentAndLiftOffice  extends MessageBase{

    @MessageField(name = "og")
    public Integer officerGid;
    
    @MessageField(name = "app")
    public Boolean appointment;
   
}
