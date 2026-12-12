package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewKingdomWarRankItem extends MessageBase {
    @MessageField(name = "ali")
    public ViewAlliance alliance;
    @MessageField(name = "r")
    public int rank;
    @MessageField(name = "sc")
    public int score;
    @MessageField(name = "a_c_p_x")
    public long allianceCityPosX;
    @MessageField(name = "a_c_p_y")
    public long allianceCityPosY;
}
