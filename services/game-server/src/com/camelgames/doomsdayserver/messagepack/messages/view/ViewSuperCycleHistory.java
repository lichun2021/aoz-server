package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewSuperCycleHistory extends MessageBase {

    @MessageField(name = "s_c", comments = "0:最强领主 1:最强时空领主 2:最强激战领主")
    public Integer superCycle;

    @MessageField(name = "wid")
    public Long warId;

    @MessageField(name = "wt")
    public Integer warTime;

    @MessageField(name = "s_d", comments = "自己王国数据")
    public ViewSuperCycleRealm selfData;

    @MessageField(name = "o_d", comments = "对方王国数据")
    public ViewSuperCycleRealm otherData;
    
    @MessageField(name = "w")
    public Boolean win;

}
