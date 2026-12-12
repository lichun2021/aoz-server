package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.GameEnums.BuildingStatus;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewBuilding extends MessageBase implements ArrayView {
    @MessageField(name = "id")
    public long id;
    @MessageField(name = "gid")
    public Integer gid;
    @MessageField(name = "lv")
    public Integer level;
    @MessageField(name = "sta")
    public BuildingStatus status;
    @MessageField(name = "prod_l")
    public List<Integer> productions;
    @MessageField(name = "tm_l")
    public Integer timeLeft;
    @MessageField(name = "pos")
    public Integer position;
    @MessageField(name = "c_h")
    public Boolean canRequestHelp;
    @MessageField(name = "b_q")
    public Integer buildQueue;
    @MessageField(name = "uunharvest_list")
    public List<Integer> unharvestList;

    @Override
    public Object getUniqueKey() {
        return id;
    }
}
