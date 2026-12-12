package com.camelgames.doomsdayserver.valleywar.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewValleyWarDonateItem extends MessageBase {

    @MessageField(name = "gid")
    public Integer gid;

    @MessageField(name = "c", comments = "已捐献次数")
    public Integer count;

    @MessageField(name = "l", comments = "捐献上线")
    public Integer limit;

    @MessageField(name = "p", comments = "积分")
    public Integer point;

    @MessageField(name = "dc", comments = "单次捐献需要数量")
    public Integer donateCount;
    
    @MessageField(name = "s")
    public Integer sort;
}
