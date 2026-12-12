package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailReportBad extends MessageBase {

    @MessageField(name = "r_t")
    public Integer report_type;// 1.头像被举报 2.联盟旗帜被举报 3.世界聊天永久被禁言 4.姓名被举报 5.签名被举报

}
