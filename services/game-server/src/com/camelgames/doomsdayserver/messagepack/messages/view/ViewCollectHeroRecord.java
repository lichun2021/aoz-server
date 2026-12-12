package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewCollectHeroRecord extends MessageBase {
    @MessageField(name = "id")
    public int id;
    @MessageField(name = "all")
    public List<Integer> allGid;
    @MessageField(name = "h_gid")
    public List<Integer> heroGid;
    @MessageField(name = "r")
    public List<Reward> rewards;
    @MessageField(name = "s")
    public int state;
    @MessageField(name = "txt_t")
    public String title;
    @MessageField(name = "txt_d")
    public String desc;
}
