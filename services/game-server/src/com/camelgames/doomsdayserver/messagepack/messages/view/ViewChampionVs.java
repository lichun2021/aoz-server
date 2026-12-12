package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewChampionVs extends MessageBase {

    @MessageField(name = "list")
    public List<ViewAlliance> list;

    @MessageField(name = "v1")
    public ViewChampionVsResult v1;

    @MessageField(name = "v2")
    public ViewChampionVsResult v2;

    @MessageField(name = "v3")
    public ViewChampionVsResult v3;

    @MessageField(name = "v4")
    public ViewChampionVsResult v4;

    @MessageField(name = "v5")
    public ViewChampionVsResult v5;

    @MessageField(name = "v6")
    public ViewChampionVsResult v6;

    @MessageField(name = "v7")
    public ViewChampionVsResult v7;

}
