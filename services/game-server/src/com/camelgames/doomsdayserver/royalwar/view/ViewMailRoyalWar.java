package com.camelgames.doomsdayserver.royalwar.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailRoyalWar extends MessageBase {
    @MessageField(name = "c")
    public Integer category;

    @MessageField(name = "s")
    public Integer status;

    @MessageField(name = "score")
    public Long userScore;

    @MessageField(name = "rank")
    public Integer rank;

    @MessageField(name = "ul")
    public Integer upLimit;

    @MessageField(name = "us")
    public Long upScore;

    @MessageField(name = "state")
    public Integer upState;

    @MessageField(name = "v1", comments = "参战王国列表")
    public String v1;

    @MessageField(name = "v2", comments = "联盟前十列表")
    public String v2;

    @MessageField(name = "v3", comments = "个人前十列表")
    public String v3;
}
