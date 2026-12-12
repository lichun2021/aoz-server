package com.camelgames.doomsdayserver.bean.mail;

import java.io.Serializable;

import com.alibaba.fastjson.annotation.JSONField;

public class SpyTitan implements Serializable {
    private static final long serialVersionUID = -6046335111941122785L;

    
    @JSONField(name = "gid")
    public Integer gid;

    @JSONField(name = "adlv")
    public Integer advanceLv;

    @JSONField(name = "type")
    public Integer type;
    
}
