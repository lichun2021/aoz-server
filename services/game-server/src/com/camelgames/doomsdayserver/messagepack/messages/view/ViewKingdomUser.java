package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.google.common.collect.Lists;

public class ViewKingdomUser extends MessageBase {

    @MessageField(name = "user")
    public ViewUserSimple user;

    @MessageField(name = "kmg")
    public Integer kingdomMemberGid; // 王国成员GID

    @MessageField(name = "k_t")
    public Integer kingdomMemberLeftTime; // 距离下次设置该职位剩余的时间, 单位：秒

    @MessageField(name = "queen")
    public Boolean kingdomQueen;

    @MessageField(name = "r_n")
    public Integer reqNum;
    
    @MessageField(name = "r")
    public Boolean isReq;

    @MessageField(name = "i")
    public Long i;
    @MessageField(name = "wt")
    public List<ViewUserSimple> waitList = Lists.newArrayList();
}
