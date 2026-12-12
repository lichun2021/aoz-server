package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewEWPopup extends MessageBase {

    @MessageField(name = "s_ind")
    public long seasonIndex;
    @MessageField(name = "type")
    public int type;//1: 半决赛 2：决赛,  3 夺冠
    @MessageField(name = "win")
    public Boolean win;// true 进入  false 未进入
    @MessageField(name = "rank")
    public int rank;
}
