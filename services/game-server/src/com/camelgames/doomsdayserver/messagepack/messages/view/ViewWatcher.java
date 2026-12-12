package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewWatcher extends MessageBase implements ArrayView {

    @MessageField(name = "id")
    public long id;

    // 1.会告知向你行军部队所属领主的名称
    // 4.可查看地图上有行军部队所属
    // 16.告知向你行军部队所属领主的确切等级
    @MessageField(name = "fusr")
    public ViewUserSimple fromUser;

    @MessageField(name = "from_x")
    public Integer fromX; // 10.告知向你行军的部队来自什么坐标

    @MessageField(name = "from_y")
    public Integer fromY; // 10.告知向你行军的部队来自什么坐标

    @MessageField(name = "to_x")
    public Integer toX;

    @MessageField(name = "to_y")
    public Integer toY;
    
    @MessageField(name = "from_sw_nid")
    public Long fromSWNodeId;
    
    @MessageField(name = "to_sw_nid")
    public Long toSWNodeId;

    @MessageField(name = "nt")
    public Integer toNodeType;

    @MessageField(name = "mt")
    public Integer marchType; // 6.告知向你行进的这支部队的行军目的

    @MessageField(name = "ts")
    public Integer troopStatus; // 队伍状态

    @MessageField(name = "tleft")
    public Integer timeleft; // 14.告知向你行军部队的行军时间

    @MessageField(name = "t_t")
    public Integer totalTime; // 14.告知向你行军部队的行军时间

    @MessageField(name = "s_c_i")
    public Integer soliderCountInterval; // 18.会告知向你行军部队的大致数量

    @MessageField(name = "s_c")
    public Integer soliderCount; // 21.会告知向你行军部队的总兵力

    @MessageField(name = "slds_i")
    public List<Integer> solidersInterval; // 23.会告知向你行军的部队里包含哪些兵种类型

    @MessageField(name = "slds")
    public List<Integer> soldiers; // 26.会告知向你行军部队里所有兵种和详细数量
    
    @MessageField(name = "titans")
    public List<ViewTitan> titans;

    @MessageField(name = "a_tech")
    public List<Integer> academyTechs; // 29.会告知向你行军部队学院科技和角色科技加成

    @MessageField(name = "u_tech")
    public List<Integer> userTechs;// 29.会告知向你行军部队学院科技和角色科技加成

    @MessageField(name = "e_tech")
    public List<Integer> equipTechs; // 30.装备科技

    @MessageField(name = "t_res")
    public List<Integer> transportRes; // 援助的资源

    @MessageField(name = "l_id")
    public Long leaderTroopId;

    @MessageField(name = "ltmp")
    public Boolean lessThanMinPower = false;

    @MessageField(name = "pn")
    public String petName;

    @MessageField(name = "p")
    public List<Integer> pet;

    @MessageField(name = "ps")
    public List<Integer> petSkills;

    @MessageField(name = "bb")
    public List<Integer> badgeBuffs;
    
    @MessageField(name = "futc")
    public Integer farmUserTechCount;// 30.玩家科技

    @MessageField(name = "butc")
    public Integer battleUserTechCount;// 30.玩家科技

    @Override
    public Object getUniqueKey() {
        return id;
    }

}
