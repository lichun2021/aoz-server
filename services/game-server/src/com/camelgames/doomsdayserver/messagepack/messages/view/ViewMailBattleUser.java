package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewMailBattleUser extends MessageBase {

    @MessageField(name = "user")
    public ViewUserSimple user;

    @MessageField(name = "power")
    public Integer powerLose; // 战斗力损失

    @MessageField(name = "res")
    public List<Integer> resource;

    @MessageField(name = "soliders")
    public List<ViewMailSolider> soliders; // 所有士兵详细数据

    @MessageField(name = "effs")
    public List<Integer> effs; // 科技道具加成, List<科技ID,加成值>
    
    @MessageField(name = "plv")
    public int petLevel;
    
    @MessageField(name = "t_s_c")
    public List<Integer> titanStaminaCost;//泰坦体力消耗 type,cost

}
