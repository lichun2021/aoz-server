package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewCommonPopPanelItem extends MessageBase {
    @MessageField(name = "id")
    public Integer id;
    @MessageField(name = "s_id")
    public Integer skinId;
    @MessageField(name = "gid")
    public Integer gid;
    @MessageField(name = "res1")
    public String res1;
    @MessageField(name = "text1")
    public String text1;
    @MessageField(name = "j_type", comments = "跳转类型: 0 不跳转, 1 活动, 2 礼包")
    public Integer jumpType;
    @MessageField(name = "jump")
    public Integer jump;
    @MessageField(name = "s_t")
    public Integer startTime;
    @MessageField(name = "e_t")
    public Integer endTime;
}
