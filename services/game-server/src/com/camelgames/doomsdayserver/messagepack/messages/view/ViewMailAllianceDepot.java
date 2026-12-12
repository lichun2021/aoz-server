package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

/**
 * 盟主发放联盟仓库资源
 */
public class ViewMailAllianceDepot extends MessageBase {

    @MessageField(name = "f_name")
    public String fullName;

    @MessageField(name = "s_name")
    public String shortName;

    @MessageField(name = "g")
    public Integer gid;

    @MessageField(name = "c")
    public Integer count;

}
