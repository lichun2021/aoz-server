package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailAllianceBossCommon extends MessageBase {
    @MessageField(name = "r")
    public Integer rank;
    
    //开启邮件类型
    //0:开启邮件,1:未开启邮件
    @MessageField(name = "t")
    public Integer type;
    
    @MessageField(name = "op_un")
    public String openUserName;
}
