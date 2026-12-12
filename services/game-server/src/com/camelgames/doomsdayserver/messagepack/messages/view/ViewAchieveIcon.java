package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAchieveIcon extends MessageBase {

    @MessageField(name = "g")
    public int gid;

    @MessageField(name = "s")
    public int star;

    @MessageField(name = "i")
    public int icon;

    @MessageField(name = "u")
    public int unlock;

}
