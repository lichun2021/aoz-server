package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewReparationNode extends MessageBase {
    @MessageField(name = "to_x")
    public Integer toX;
    @MessageField(name = "to_y")
    public Integer toY;
    @MessageField(name = "u_id")
    public Long userId;
    @MessageField(name = "ct_lvl")
    public Integer cityLevel;
    @MessageField(name = "s_icon")
    public Long systemIcon;
    @MessageField(name = "c_icon")
    public Long customIcon;
    @MessageField(name = "i_box")
    public Integer iconBox;
    @MessageField(name = "nick")
    public String name;
}
