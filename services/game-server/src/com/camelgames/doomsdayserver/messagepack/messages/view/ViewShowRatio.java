package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewShowRatio extends MessageBase implements ArrayView {

    @MessageField(name = "id")
    public Integer id;
    @MessageField(name = "t")
    public Integer type;
    @MessageField(name = "item")
    public String item;
    @MessageField(name = "r")
    public Reward reward;
    @MessageField(name = "ratio_l")
    public List<String> ratioList;
    @MessageField(name = "ratio")
    public String ratio;

    @Override
    public Object getUniqueKey() {
        return item;
    }
}
