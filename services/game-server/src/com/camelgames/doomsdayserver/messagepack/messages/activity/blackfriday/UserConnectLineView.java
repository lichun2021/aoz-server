package com.camelgames.doomsdayserver.messagepack.messages.activity.blackfriday;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

/**
 * @Title: UserConnectLineView
 * @ClassName: com.camelgames.doomsdayserver.messagepack.messages.activity.blackfriday.UserConnectLineView.java
 * @Description: line数据
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-10-12
 */
public class UserConnectLineView extends MessageBase {
    @MessageField(name = "l_id", comments = "线Id")
    public int lineId;
    @MessageField(name = "s", comments = "任务状态,0:未完成,1:已完成")
    public int status;

}
