package com.camelgames.doomsdayserver.messagepack.messages.view.crossmine;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewCrossMineNode extends MessageBase {
    @MessageField(name = "id")
    public long id;

    @MessageField(name = "lv")
    public int level;

    @MessageField(name = "ri", comments = "对应的region id")
    public Integer regionId;

    //已经采集的矿数量
    @MessageField(name = "m_c")
    public int miningCount;

    //已经采集的时间，单位是秒
    @MessageField(name = "m_t")
    public int miningTime;

    //矿的保护时间，单位是秒
    @MessageField(name = "p_t")
    public int protectTime;

    //每小时产量
    @MessageField(name = "o")
    public Integer output;

    @MessageField(name = "user")
    public ViewUserSimple user;

    //部队的战斗力，只有在user不为空的时候才有效
    @MessageField(name = "p")
    public Long power;

    //部队的人口，只有在user不为空的时候才有效
    @MessageField(name = "t_p")
    public Integer troopPop;

    //部队的士兵列表，只有在单独查看本人节点的时候才会填
    @MessageField(name = "slds")
    public List<Integer> soldiers;

    //部队携带的战机id
    @MessageField(name = "f_id")
    public Long fighterId;

    //这个节点是否是本区域最大的节点，当maxNode有值并且为true的时候才是最大节点，没有值或者为false的时候不是最大节点
    @MessageField(name = "m_n")
    public Boolean maxNode;

}
