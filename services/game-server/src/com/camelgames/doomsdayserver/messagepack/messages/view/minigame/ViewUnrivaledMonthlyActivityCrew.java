package com.camelgames.doomsdayserver.messagepack.messages.view.minigame;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewUnrivaledMonthlyActivityCrew extends MessageBase {

    @MessageField(name = "h2_u")
    public Boolean hero2Unlock;

    @MessageField(name = "h1_g")
    public int hero1Gid;

    @MessageField(name = "h1_sg")
    public int hero1SkinGid;

    @MessageField(name = "h2_g")
    public int hero2Gid;

    @MessageField(name = "h2_sg")
    public int hero2SkinGid;

    @MessageField(name = "h3_g")
    public int hero3Gid;

    @MessageField(name = "h3_sg")
    public int hero3SkinGid;

    @MessageField(name = "h4_g")
    public int hero4Gid;

    @MessageField(name = "h4_sg")
    public int hero4SkinGid;
}
