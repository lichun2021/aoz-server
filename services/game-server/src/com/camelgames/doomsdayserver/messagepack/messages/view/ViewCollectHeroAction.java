package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewCollectHeroAction extends MessageBase {
    @MessageField(name = "id")
    public int id;
    @MessageField(name = "gid_conf")
    public List<Integer> heroGidConf;
    @MessageField(name = "hero_gid_l")
    public List<Integer> heroGidList;
    @MessageField(name = "r")
    public List<ViewCollectHeroActionReward> rewards;
    @MessageField(name = "s")
    public int state;
    @MessageField(name = "s_conf")
    public int starConf;
    @MessageField(name = "txt_t")
    public String title;
    @MessageField(name = "txt_d")
    public String desc;
}
