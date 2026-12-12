package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewEWServerSimple extends MessageBase {

    @MessageField(name = "id")
    public int id;
    @MessageField(name = "kingn")
    public String kingName;
    @MessageField(name = "kn")
    public String kingdomName;
    @MessageField(name = "kf")
    public int kingdomFlag;
    @MessageField(name = "j")
    public int joinUser;
    @MessageField(name = "s")
    public long score;
    @MessageField(name = "bm")
    public Integer betMojo;
    @MessageField(name = "min")
    public int minSvr;
    @MessageField(name = "max")
    public int maxSvr;
    @MessageField(name = "p")
    public long power;
    @MessageField(name = "s2")
    public Long score2;

}
