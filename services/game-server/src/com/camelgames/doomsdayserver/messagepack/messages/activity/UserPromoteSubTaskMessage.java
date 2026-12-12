package com.camelgames.doomsdayserver.messagepack.messages.activity;

import com.camelgames.doomsdayserver.messagepack.messages.view.ArrayView;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class UserPromoteSubTaskMessage  extends MessageBase  implements ArrayView {
    @MessageField(name = "id")
    public long id; // 活动ID

    
    @MessageField(name = "i")
    public String icon; // 活动图标

    @MessageField(name = "title")
    public String title;

    @MessageField(name = "desc")
    public String desc;
    
    @MessageField(name = "ms")
    public int maxScore;
    
    @MessageField(name = "s")
    public int score;

    @Override
    public Object getUniqueKey() {
        return id;
    }
}
