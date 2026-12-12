package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewBuildingQueueRecycle extends MessageBase {
    @MessageField(name = "q_t", comments = "回收的建筑队列时间，单位是秒")
    public int recycleQueueTime;
    
    @MessageField(name = "mojo", comments = "黄金数")
    public int mojo;
}
