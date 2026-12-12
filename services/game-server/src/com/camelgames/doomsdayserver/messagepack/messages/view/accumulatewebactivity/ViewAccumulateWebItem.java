package com.camelgames.doomsdayserver.messagepack.messages.view.accumulatewebactivity;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAccumulateWebItem extends MessageBase {
    @MessageField(name = "gid")
    public int gid;
    @MessageField(name = "lv")
    public int level;
    @MessageField(name = "ic")
    public String icon;
    @MessageField(name = "na")
    public String name;
    @MessageField(name = "qua")
    public int quality;
    @MessageField(name = "co")
    public String count;
    @MessageField(name = "ru")
    public int rule;
}
