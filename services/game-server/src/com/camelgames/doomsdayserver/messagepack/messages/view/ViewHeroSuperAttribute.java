package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewHeroSuperAttribute extends MessageBase {
    @MessageField(name="hid", comments="英雄的gid")
    public int heroGid;
    
    @MessageField(name="attr", comments="超凡属性")
    public List<ViewSuperAttribute> attributes;
}
