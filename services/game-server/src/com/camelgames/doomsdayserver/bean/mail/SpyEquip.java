package com.camelgames.doomsdayserver.bean.mail;

import java.io.Serializable;
import java.util.List;

import com.alibaba.fastjson.annotation.JSONField;
import com.google.common.collect.Lists;

public class SpyEquip implements Serializable {
    private static final long serialVersionUID = -6046335111944522385L;

    
    @JSONField(name = "gid")
    public Integer gid;

    @JSONField(name = "level")
    public Integer level;
    
    @JSONField(name = "diamonds")
    public List<Integer> diamondList = Lists.newArrayList();
    

}
