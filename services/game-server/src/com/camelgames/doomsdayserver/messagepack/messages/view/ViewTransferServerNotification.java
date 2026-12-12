package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewTransferServerNotification extends MessageBase {
    @MessageField(name = "m_server")
    public int myServerId;
    @MessageField(name = "i_name")
    public String invitorName;
    @MessageField(name = "i_server")
    public int invitorServerId;
    @MessageField(name = "is_pay")
    public boolean isPay;

    @MessageField(name = "in_x")
    public int invitorX;
    @MessageField(name = "in_y")
    public int invitorY;
}
