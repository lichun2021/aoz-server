package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailAllianceRelation extends MessageBase {

    @MessageField(name = "asn")
    public String allianceShortName;

    @MessageField(name = "afn")
    public String allianceFullName;

    @MessageField(name = "relation")
    public Integer relation;

    @MessageField(name = "cate")
    public Integer category; // 1.家族联盟变更 2.友好关系设定 3.联盟敌对关系 4.联盟敌对关系
    // 5.同盟关系解除方收到的邮件 6.同盟关系解除对方收到的邮件, 7主动解除友好关系 8主动接触敌对怪侠，9被动接触敌对关系

}
