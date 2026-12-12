package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewSurvivalWarFightTime extends MessageBase {
    @MessageField(name = "id", comments = "索引")
    public int id;
    @MessageField(name = "s_t", comments = "开始时间")
    public int startTime;
    @MessageField(name = "serv_t", comments = "服务器时间")
    public int serverTime;
    @MessageField(name = "s", comments = "是否选择")
    public boolean selected;
}
