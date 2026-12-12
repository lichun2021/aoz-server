package com.camelgames.doomsdayserver.royalwar.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.google.common.collect.Lists;

import java.util.List;

public class ViewRWRank extends MessageBase {
    @MessageField(name = "r")
    public List<ViewUserSimple> ranks = Lists.newArrayList();
    @MessageField(name = "m_r")
    public ViewUserSimple myRank;
}
