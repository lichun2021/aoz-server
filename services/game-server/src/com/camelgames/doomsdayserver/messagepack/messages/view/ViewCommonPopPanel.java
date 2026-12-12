package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewCommonPopPanel extends MessageBase {
    @MessageField(name = "type", comments = "弹板类型")
    public int type;
    @MessageField(name = "item", comments = "弹板中可能有跳转列表")
    public List<ViewCommonPopPanelItem> items;
    @MessageField(name = "p_e_lv", comments = "主城等级弹板-礼包入口等级")
    public Integer packEntranceLevel;
}