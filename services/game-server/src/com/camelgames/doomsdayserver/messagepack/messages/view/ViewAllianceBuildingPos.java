package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAllianceBuildingPos extends MessageBase {
    @MessageField(name = "gid", comments = "联盟建筑gid")
    public int gid;

    @MessageField(name = "i_p", comments = "和主殿连接的建筑位置")
    public List<Integer> inPosList;

    @MessageField(name = "o_p", comments = "和主殿没有连接的建筑位置")
    public List<Integer> outPosList;
}
