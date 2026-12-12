package com.camelgames.doomsdayserver.messagepack.messages.activity.blackfriday;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

/**
 * @ClassName UserConnectView
 * @BelongPackage com.camelgames.doomsdayserver.messagepack.messages.activity.blackfriday
 * @Description: 用户任务面板
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2021/10/12
 * @Version V1.1.0
 */
public class UserConnectTaskView extends MessageBase {
    @MessageField(name = "t_id", comments = "任务Id")
    public int taskId;
    @MessageField(name = "s", comments = "任务状态,0:未完成,1:已完成")
    public int status;
    @MessageField(name = "c", comments = "当前任务记录数目")
    public int curNum;
}
