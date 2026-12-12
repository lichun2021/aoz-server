package com.camelgames.doomsdayserver.messagepack.messages.view.monopoly;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

import java.util.List;

public class ViewMonopolyMap extends MessageBase {
    @MessageField(name = "nodes")
    public List<ViewMonopolyNode> nodes = Lists.newArrayList();
    @MessageField(name = "hits")
    public List<Integer> hits;
}
