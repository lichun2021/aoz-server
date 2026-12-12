package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewHeroLotteryItem extends MessageBase implements ArrayView {

    @MessageField(name = "id")
    public int id;
    @MessageField(name = "p")
    public int place;
    @MessageField(name = "q")
    public int quality;
    @MessageField(name = "icon")
    public String icon;
    @MessageField(name = "r")
    public Reward reward;

    @Override
    public Object getUniqueKey() {
        return id;
    }
}
