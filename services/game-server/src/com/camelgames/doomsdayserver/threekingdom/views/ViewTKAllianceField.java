package com.camelgames.doomsdayserver.threekingdom.views;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewTKAllianceField extends MessageBase {
    @MessageField(name = "l")
    public List<ViewTKWarFormation> list = Lists.newArrayList();
    @MessageField(name = "aid")
    public long allianceId;
}
