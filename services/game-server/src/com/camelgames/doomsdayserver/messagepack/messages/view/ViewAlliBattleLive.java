package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAlliBattleLive extends MessageBase {

    @MessageField(name = "wid")
    public Long warId;

    @MessageField(name = "atk")
    public ViewAlliance atk;

    @MessageField(name = "def")
    public ViewAlliance def;

    @MessageField(name = "inb")
    public Boolean inBattle;

    @MessageField(name = "tl")
    public Integer timeLeft;

    @MessageField(name = "wn")
    public Integer watchNum;

    @MessageField(name = "win")
    public Boolean win;

    @MessageField(name = "a")
    public Boolean appointmented;

    @MessageField(name = "li")
    public Boolean live;

    @MessageField(name = "m_ind")
    public Integer mapIndex;

}
