package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailFarm extends MessageBase {

    @MessageField(name = "f_n_id")
    public long nodeGid;

    @MessageField(name = "f_n_x")
    public int nodeX;

    @MessageField(name = "f_n_y")
    public int nodeY;

    @MessageField(name = "f_n_t")
    public int resGid;

    @MessageField(name = "f_n_l")
    public int nodeLevel;

    @MessageField(name = "f_to")
    public int total;

    @MessageField(name = "farm_res")
    public int farmRes;

    @MessageField(name = "f_tax")
    public List<String> tax;
}
