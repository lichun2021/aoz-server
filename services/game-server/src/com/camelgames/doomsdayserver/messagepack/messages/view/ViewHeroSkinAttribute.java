package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewHeroSkinAttribute extends MessageBase {

    @MessageField(name = "e_gid")
    public int effectGid;

    @MessageField(name = "e_v")
    public int effectValue;
}
