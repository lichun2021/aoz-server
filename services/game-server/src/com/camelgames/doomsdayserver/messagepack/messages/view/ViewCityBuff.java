package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewCityBuff extends MessageBase implements ArrayView {

    @MessageField(name = "id")
    public Long id;

    @MessageField(name = "g")
    public Integer gid;

    @MessageField(name = "l")
    public Integer level;

    @MessageField(name = "e")
    public Integer expireTime;
    
    @MessageField(name = "s")
    public Integer defaultSkin;

    @MessageField(name = "p", comments = "取值为1的时候表示是永久效果")
    public Integer permanentSkin;

    @MessageField(name = "f_u_n")
    public String fromUserName;
    
    @MessageField(name = "f_a_n")
    public String fromAllianceName;
    
    @MessageField(name = "e_v")
    public Integer effectValue;

    @Override
    public Object getUniqueKey() {
        return id;
    }
}
