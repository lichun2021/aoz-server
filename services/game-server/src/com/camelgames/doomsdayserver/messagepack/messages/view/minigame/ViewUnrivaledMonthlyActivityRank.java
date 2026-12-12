package com.camelgames.doomsdayserver.messagepack.messages.view.minigame;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewUnrivaledMonthlyActivityRank extends MessageBase {

    @MessageField(name = "user")
    public ViewUserSimple user;

    @MessageField(name = "crew")
    public ViewUnrivaledMonthlyActivityCrew crew;
}
