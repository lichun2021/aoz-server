package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewTkUserKillList extends MessageBase {

    @MessageField(name = "aid", comments = "联盟Id")
    public Long alliId;

    @MessageField(name = "a_s_n", comments = "联盟简称")
    public String alliShortName;

    @MessageField(name = "a_n",comments = "联盟名称")
    public String alliName;

    @MessageField(name = "a_s_id",comments = "服务区Id")
    public Integer alliSid;

    @MessageField(name = "u_k_l", comments = "排行")
    public List<ViewTkUserKill> tkUserKillList = Lists.newArrayList();
    
    @MessageField(name = "t_a_c",comments = "参与进攻人数")
    public Integer totalAttackCount;

}
