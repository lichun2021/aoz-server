package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailActivityTask extends MessageBase {

    @MessageField(name = "a_i")
    public Long activityId;

    @MessageField(name = "a_t")
    public Integer activityType;

    @MessageField(name = "v1")
    public Integer value1;

    @MessageField(name = "v2")
    public Integer value2;

    @MessageField(name = "v3")
    public Integer value3;

    @MessageField(name = "v4")
    public Integer value4;

}
