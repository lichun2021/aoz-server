package com.camelgames.doomsdayserver.buildActivity.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewBuildActivityShopPage extends MessageBase {
    @MessageField(name = "p")
    public Integer page;
    @MessageField(name = "is")
    public List<ViewBuildActivityShopItem> items;
    @MessageField(name = "i_n", comments = "本页有新道具")
    public Boolean isNew;
}
