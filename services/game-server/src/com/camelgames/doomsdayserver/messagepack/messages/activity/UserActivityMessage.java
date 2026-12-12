package com.camelgames.doomsdayserver.messagepack.messages.activity;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class UserActivityMessage extends MessageBase {
    @MessageField(name = "uid")
    public long userId; // 用户ID
    @MessageField(name = "aid")
    public long activityId; // 活动ID
    @MessageField(name = "t")
    public int activityType; // 活动类型
    @MessageField(name = "data")
    public String data; // 数据
    @MessageField(name = "v1")
    public long value1; // V1~V4, 具体含义根据活动类型定义
    @MessageField(name = "v2")
    public long value2;
    @MessageField(name = "v3")
    public int value3;
    @MessageField(name = "v4")
    public int value4;
    @MessageField(name = "fin")
    public boolean isFinish;
}
