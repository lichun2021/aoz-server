package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewDecorateBuildingShare extends MessageBase {
    @MessageField(name = "view_d_b_list")
    public List<ViewDecorateBuilding> viewDecorateBuildingList;
    @MessageField(name = "view_d_b")
    public ViewDecorateBuilding viewDecorateBuilding;
}
