package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewViceCityWarList extends MessageBase {
    @MessageField(name = "v_c_w_l")
    List<ViewViceCityWar> viewViceCityWarList = Lists.newArrayList();
}
