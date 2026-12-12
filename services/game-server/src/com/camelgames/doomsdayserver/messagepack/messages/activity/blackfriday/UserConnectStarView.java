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
public class UserConnectStarView extends MessageBase {
    @MessageField(name = "s_n", comments = "星星状态数")
    public int starNum;
    @MessageField(name = "s", comments = "任务状态,0:未完成,1:已完成,2:已经领奖")
    public int status;
}
