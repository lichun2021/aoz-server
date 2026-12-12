package com.camelgames.doomsdayserver.messagepack.messages.view.minigame;

import com.camelgames.doomsdayserver.messagepack.messages.view.ArrayView;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewUnrivaledMonthlyActivityItem extends MessageBase implements ArrayView {

    @MessageField(name = "gid")
    public Integer gid;
    @MessageField(name = "level")
    public Integer level;
    @MessageField(name = "count")
    public Integer count;

    @Override
    public Object getUniqueKey() {
        return gid;
    }
}
