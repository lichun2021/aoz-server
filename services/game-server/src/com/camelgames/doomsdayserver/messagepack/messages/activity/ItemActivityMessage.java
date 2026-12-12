package com.camelgames.doomsdayserver.messagepack.messages.activity;

import com.camelgames.doomsdayserver.messagepack.messages.view.ArrayView;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ItemActivityMessage   extends MessageBase implements ArrayView {
    @MessageField(name = "id")
    public long id; // 活动ID

    @MessageField(name = "t")
    public int type; // 活动类型

    @MessageField(name = "st")
    public long startTime; // 活动开始时间

    @MessageField(name = "et")
    public long endTime; // 活动结束时间

    @MessageField(name = "i")
    public String icon; // 活动图标

    @MessageField(name = "title")
    public String title;

    @MessageField(name = "desc")
    public String desc;

    @MessageField(name = "w")
    public Integer weight; // 活动权重

    @MessageField(name = "bg")
    public String background; // 背景图

    @Override
    public Object getUniqueKey() {
         return id;
    }
}
