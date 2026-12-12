package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewHeroSkill extends MessageBase implements ArrayView {
    
    @MessageField(name = "gid")
    public Integer gid;

    @MessageField(name = "c")
    public Integer count;

    @Override
    public Object getUniqueKey() {
        return gid;
    }

}
