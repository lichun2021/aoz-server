package com.camelgames.doomsdayserver.survivalwar.view;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.view.ArrayView;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewSWAirdrop extends MessageBase implements ArrayView {
    @MessageField(name = "id")
    public Long id;
    @MessageField(name = "gid")
    public Integer gid;
    @MessageField(name = "level")
    public Integer level;
    @MessageField(name = "o_pri")
    public Integer originPrice;
    @MessageField(name = "discount")
    public Integer discount;
    @MessageField(name = "pri")
    public Integer price;
    @MessageField(name = "idx")
    public Integer idx;
    @MessageField(name = "status",comments = "0:未领取 1:已领取")
    public Integer status;
    @MessageField(name = "eff")
    public List<Integer> effect;
    @MessageField(name = "stage")
    public Integer stage;
    @Override
    public Object getUniqueKey() {
        // TODO Auto-generated method stub
        return id;
    }
}
