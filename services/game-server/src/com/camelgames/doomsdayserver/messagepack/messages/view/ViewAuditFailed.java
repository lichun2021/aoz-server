package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAuditFailed extends MessageBase {
    
    @MessageField(name = "ty")
    public Integer type; // 人工审核的类型, 1=个人签名,2=联盟宣言,3=联盟日程
    
    @MessageField(name = "ct")
    public String content; // 具体内容
}