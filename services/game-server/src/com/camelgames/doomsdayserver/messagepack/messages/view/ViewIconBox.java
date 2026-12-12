package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewIconBox extends MessageBase {

    @MessageField(name = "g")
    public Integer gid;

    @MessageField(name = "s")
    public Integer star;

    @MessageField(name = "i_b")
    public int iconBox;

    @MessageField(name = "u")
    public int unlock;

    @MessageField(name = "t")
    public int type;

    @MessageField(name = "in_u")
    public Integer use;
    
    @MessageField(name = "e_t")
    public Integer expireTime;

    @MessageField(name = "h_t")
    public Boolean hasTip;
    /*
     * RPCGetIconBox里对应的成就头像字段*/
    @MessageField(name = "c")
    public Long cur;

    @MessageField(name = "m")
    public Long max;

}
