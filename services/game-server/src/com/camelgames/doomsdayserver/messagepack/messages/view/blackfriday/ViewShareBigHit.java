package com.camelgames.doomsdayserver.messagepack.messages.view.blackfriday;

import com.camelgames.doomsdayserver.messagepack.messages.view.ArrayView;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewShareBigHit extends MessageBase implements ArrayView {
    @MessageField(name = "m", comments = "暴击的黄金数")
    public Integer hitMojo;


    @MessageField(name = "u", comments = "用户Id")
    public Long userId;


    @Override
    public Object getUniqueKey() {
        return userId;
    }
}
