package com.camelgames.doomsdayserver.messagepack.messages.view.blackfriday;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewBigHitBroadcast extends MessageBase {
    @MessageField(name = "u_n", comments = "用户名")
    public String userName;

    @MessageField(name = "m", comments = "暴击黄金额度")
    public Integer mojoVal;

}
