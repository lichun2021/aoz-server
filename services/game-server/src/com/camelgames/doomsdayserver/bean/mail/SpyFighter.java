package com.camelgames.doomsdayserver.bean.mail;

import com.camelgames.messages.MessageField;

import java.io.Serializable;

public class SpyFighter implements Serializable {

    private static final long serialVersionUID = -8802332245288298805L;

    @MessageField(name = "gid")
    public int gid;

    @MessageField(name = "lv")
    public int level;

    @MessageField(name = "adv")
    public int advance;

    @MessageField(name = "s_g")
    public int skinGid;
}
