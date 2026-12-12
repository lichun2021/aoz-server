package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewEquip extends MessageBase implements ArrayView {

    @MessageField(name = "id")
    public Long id;

    @MessageField(name = "gid")
    public Integer gid;

    @MessageField(name = "r")
    public Integer rank;

    @MessageField(name = "c")
    public Integer count;
    
    @MessageField(name = "eg")
    public Integer excellentGid;

    @MessageField(name = "ev")
    public Integer excellentValue;

    @MessageField(name = "sl")
    public Integer strengthLvl;

    @MessageField(name = "neg")
    public Integer newExcellentGid;

    @MessageField(name = "nev")
    public Integer newExcellentValue;
    
    @MessageField(name = "dia")
    public List<Integer> diamonds = Lists.newArrayList();
    // 装置的等级,仅用于排序
    public Integer level;
    // 装置的战力,仅用于排序
    public Integer power;

    @Override
    public Object getUniqueKey() {
        return id;
    }

}
