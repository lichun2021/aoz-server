package com.camelgames.doomsdayserver.survivalwar.view;

import com.camelgames.doomsdayserver.messagepack.messages.view.ArrayView;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewSWItem extends MessageBase implements ArrayView {
    @MessageField(name = "id")
    public Long id;
    @MessageField(name = "gid")
    public Integer gid;
    @MessageField(name = "level")
    public Integer level;
    @MessageField(name = "count")
    public Integer count;
    @MessageField(name = "buy_count")
    public Integer buyCount;
    @MessageField(name = "use_count")
    public Integer useCount;

    @Override
    public Object getUniqueKey() {
        return id;
    }
}
