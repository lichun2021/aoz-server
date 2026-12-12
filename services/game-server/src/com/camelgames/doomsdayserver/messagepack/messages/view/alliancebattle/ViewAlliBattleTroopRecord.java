package com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAlliBattleTroopRecord extends MessageBase {
    @MessageField(name = "id")
    public long id;
    @MessageField(name = "user")
    public long user;

}
