package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailDungeonUnusedItem extends MessageBase {

    @MessageField(name = "n", comments = "剩余物品总个数,int")
    public Integer itemNum;
}
